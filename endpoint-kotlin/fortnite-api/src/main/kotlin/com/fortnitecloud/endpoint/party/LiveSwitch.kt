package com.fortnitecloud.endpoint.party

import com.fortnitecloud.endpoint.MatchmakingMeta
import com.fortnitecloud.endpoint.http.EpicApiException
import com.fortnitecloud.endpoint.http.EpicLog
import com.fortnitecloud.endpoint.http.LiveSwitchRefusedException
import com.fortnitecloud.endpoint.http.LiveSwitchTimeoutException
import com.fortnitecloud.endpoint.http.PartyNotFoundException
import com.fortnitecloud.endpoint.http.stringOrNull
import java.security.SecureRandom
import java.time.Clock
import java.time.Duration
import java.time.Instant

/**
 * The outcome of [LiveSwitch.switchTo].
 *
 * [survived] is the answer to the question that matters: after the party came
 * back, did the member still carry the island link that was written?
 */
class LiveSwitchResult internal constructor(
    /** The party the account was in before the switch. */
    val partyId: String,
    /** The link code that was written. */
    val linkCode: String,
    /** The matchmaking id of this selection. */
    val matchmakingId: String,
    /** The link the member carries after the party came back, or null. */
    val memberLinkId: String?,
    /** How many reads of the party were needed before it came back. */
    val checks: Int,
) {
    /** True when the member link after the party came back is [linkCode]. */
    val survived: Boolean get() = memberLinkId != null && memberLinkId == linkCode

    override fun toString(): String =
        "LiveSwitchResult(partyId=$partyId, survived=$survived, checks=$checks)"
}

/**
 * Switches a solo party to another Creative island for the next match.
 *
 * The route, proven with the Python test kit:
 * 1. Write `Default:MatchmakingInfo_j` to your own member record. The value holds
 *    `islandSelection.island.LinkId`, a fresh 32 hex upper `matchmakingId` and
 *    `timestamp` now.
 * 2. Write `Default:PartyMatchmakingInfo_j` and the party `config` in one PATCH.
 * 3. Leave the party once with `DELETE
 *    /party/api/v1/Fortnite/parties/{partyId}/members/{accountId}`. The client
 *    joins a new party and reads the member meta back.
 * 4. Poll the party list until the party returns, then check the member link.
 *
 * The tool refuses, and writes nothing, when the party has more than one member
 * (a live switch would change the island for everyone), and when the account is
 * in a match or in matchmaking. It never deletes a party: the only delete is the
 * member leave, called once.
 *
 * Every call blocks. On Android, call from a worker thread.
 */
class LiveSwitch(
    private val parties: PartyClient,
    private val clock: Clock = Clock.systemUTC(),
    private val random: SecureRandom = SecureRandom(),
    private val pollInterval: Duration = Duration.ofMillis(500),
    private val pollTimeout: Duration = Duration.ofSeconds(20),
) {

    /**
     * Switches the solo party of [accountId] to the island [linkCode].
     *
     * @throws LiveSwitchRefusedException when the party is not solo, or the account
     * is in a match or in matchmaking. Nothing was written.
     * @throws LiveSwitchTimeoutException when the party did not come back in
     * [pollTimeout].
     */
    fun switchTo(accountId: String, linkCode: String): LiveSwitchResult {
        val code = linkCode.trim()
        require(code.isNotEmpty()) { "The link code is empty." }

        val party = parties.requireCurrentParty(accountId)
        requireSolo(party)
        val member = party.member(accountId)
            ?: throw PartyNotFoundException("The account is not a member of this party.")
        requireInLobby(party, member)

        val matchmakingId = MatchmakingMeta.newMatchmakingId(random)
        val timestamp = MatchmakingMeta.timestamp(Instant.now(clock))

        writeMember(
            accountId = accountId,
            party = party,
            updates = mapOf(
                MatchmakingMeta.MEMBER_KEY to MatchmakingMeta.memberInfo(code, matchmakingId, timestamp),
            ),
        )
        writeParty(
            accountId = accountId,
            party = party,
            updates = mapOf(MatchmakingMeta.PARTY_KEY to MatchmakingMeta.partyInfo(code)),
        )

        EpicLog.info("Leaving party ${party.id} once so the client reads the new member meta.")
        parties.leaveParty(party.id, member.accountId)

        val (returned, checks) = awaitParty(accountId)
            ?: throw LiveSwitchTimeoutException(
                "The party did not come back within ${pollTimeout.seconds} seconds. " +
                    "Fortnite may be offline. The member meta write is saved.",
            )

        val survivor = returned.member(accountId)
        val survivedLink = MatchmakingMeta.linkIdOf(survivor?.meta?.stringOrNull(MatchmakingMeta.MEMBER_KEY))
        EpicLog.info(
            "The party came back as ${returned.id} after $checks checks. " +
                "The member link is ${survivedLink ?: "not set"}.",
        )

        return LiveSwitchResult(
            partyId = party.id,
            linkCode = code,
            matchmakingId = matchmakingId,
            memberLinkId = survivedLink,
            checks = checks,
        )
    }

    /** Refuses a party of more than one member, because the island would change for all. */
    private fun requireSolo(party: Party) {
        if (party.members.size != 1) {
            throw LiveSwitchRefusedException(
                "The party has ${party.members.size} members. The live switch works only in a " +
                    "party of one. Play solo, then try again. Nothing was changed.",
            )
        }
    }

    /** Refuses a match, matchmaking and every state that is not the lobby. */
    private fun requireInLobby(party: Party, member: PartyMember) {
        val state = party.meta.stringOrNull(PARTY_STATE_KEY)
        if (!state.isNullOrBlank() && !state.equals(LOBBY_STATE, ignoreCase = true)) {
            throw LiveSwitchRefusedException(
                "The party state is $state. Wait until you are back in the lobby. " +
                    "Nothing was changed.",
            )
        }

        val joinedInProgress = party.meta.stringOrNull(JOINED_IN_PROGRESS_KEY)
        if (joinedInProgress.equals("true", ignoreCase = true)) {
            throw LiveSwitchRefusedException(
                "A match is joined in progress. Wait until the match ends. Nothing was changed.",
            )
        }

        val sessionId = MatchmakingMeta.sessionIdOf(
            member.meta.stringOrNull(MatchmakingMeta.MEMBER_KEY),
        )
        if (!sessionId.isNullOrBlank()) {
            throw LiveSwitchRefusedException(
                "You are in a match or in matchmaking. Wait until you are back in the lobby. " +
                    "Nothing was changed.",
            )
        }
    }

    /** Writes the member meta with the member revision, and retries one time on a stale one. */
    private fun writeMember(accountId: String, party: Party, updates: Map<String, String>) {
        val member = party.member(accountId)
            ?: throw PartyNotFoundException("The account is not a member of this party.")
        try {
            parties.patchMemberMeta(party.id, member.accountId, member.revision, updates)
        } catch (error: EpicApiException) {
            if (!error.isStaleRevision) throw error
            EpicLog.warn("The member revision was stale. Retrying once with the fresh revision.")
            val fresh = parties.requireCurrentParty(accountId)
            val freshMember = fresh.member(accountId)
                ?: throw PartyNotFoundException("The account is not a member of this party.")
            parties.patchMemberMeta(fresh.id, freshMember.accountId, freshMember.revision, updates)
        }
    }

    /** Writes the party meta and the config in one PATCH, and retries one time on a stale revision. */
    private fun writeParty(accountId: String, party: Party, updates: Map<String, String>) {
        try {
            parties.patchPartyConfig(party.id, party.revision, party.config, updates)
        } catch (error: EpicApiException) {
            if (!error.isStaleRevision) throw error
            EpicLog.warn("The party revision was stale. Retrying once with the fresh revision.")
            val fresh = parties.requireCurrentParty(accountId)
            parties.patchPartyConfig(fresh.id, fresh.revision, fresh.config, updates)
        }
    }

    /** Polls the party list until a party returns, or the timeout passes. */
    private fun awaitParty(accountId: String): Pair<Party, Int>? {
        val deadline = System.nanoTime() + pollTimeout.toNanos()
        var checks = 0
        while (true) {
            Thread.sleep(pollInterval.toMillis().coerceAtLeast(1L))
            checks += 1
            val party = parties.currentParty(accountId)
            if (party != null) return party to checks
            if (System.nanoTime() >= deadline) return null
        }
    }

    private companion object {
        const val PARTY_STATE_KEY = "Default:PartyState_s"
        const val JOINED_IN_PROGRESS_KEY = "Default:PartyIsJoinedInProgress_b"
        const val LOBBY_STATE = "BattleRoyaleView"
    }
}
