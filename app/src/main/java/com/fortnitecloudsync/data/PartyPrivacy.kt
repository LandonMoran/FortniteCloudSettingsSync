package com.fortnitecloudsync.data

/**
 * Party privacy, for the player who leads the party.
 *
 * Two settings, both written in one party PATCH:
 *
 * * joinability, in the party `config`: `OPEN`, `INVITE_ONLY` or `CLOSED`;
 * * invite permission, in the party meta key `urn:epic:cfg:invite-perm_s`.
 *
 * PROVEN LIVE (2026-12-11, his own account as leader): a config PATCH with
 * `joinability` `OPEN` -> `INVITE_ONLY` was accepted (HTTP 204) and the next read
 * showed `INVITE_ONLY`; the same write put it back to `OPEN`. See `test/README.md`.
 *
 * NOT PROVEN LIVE: `CLOSED`, and the invite permission keys. The code writes them
 * and reads them back, and reports exactly what the party service kept. Do not
 * say a privacy mode works until it has been read back on his account.
 *
 * The client owns its own party meta. It may rewrite keys it manages, so the
 * read-back is the only claim this class makes.
 */
enum class Joinability(val wire: String, val spoken: String) {
    OPEN("OPEN", "Open. Anyone can join your party."),
    INVITE_ONLY("INVITE_ONLY", "Invite only. Only people you invite can join."),
    CLOSED("CLOSED", "Closed. Nobody can join.");

    companion object {
        fun byWire(value: String?): Joinability? = values().firstOrNull { it.wire == value }
    }
}

enum class InvitePermission(val wire: String, val spoken: String) {
    ANYONE("Anyone", "Anyone can invite to the party."),
    ANY_MEMBER("AnyMember", "Any member can invite to the party."),
    LEADER("Leader", "Only the leader can invite.");

    companion object {
        fun byWire(value: String?): InvitePermission? = values().firstOrNull { it.wire == value }
    }
}

/** What the party service says about the party right now. */
data class PartyPrivacyState(
    val partyId: String,
    val revision: Int,
    val memberCount: Int,
    val isCaptain: Boolean,
    val joinability: Joinability?,
    val invitePermission: InvitePermission?
) {
    /** What TalkBack reads for the current state. */
    val spoken: String
        get() {
            val join = joinability?.let { "Joinability: ${it.spoken}" } ?: "Joinability: unknown."
            val invite = invitePermission?.let { "Invites: ${it.spoken}" }
                ?: "Invites: unknown."
            val leader = if (isCaptain) "You are the party leader." else "You are not the party leader."
            return "$join $invite $leader"
        }
}

/** What one privacy write did, and what the read-back showed. */
data class PrivacyReport(
    val ok: Boolean,
    val spoken: String,
    val detail: String
)

class PartyPrivacy(
    private val tokenProvider: () -> String?,
    private val accountIdProvider: () -> String?,
    private val transport: EpicTransport = HttpUrlConnectionTransport()
) {

    companion object {
        const val PARTY_HOST = "https://party-service-prod.ol.epicgames.com"
        const val USER_AGENT = "python-requests/2.34.2"
        const val INVITE_KEY = "urn:epic:cfg:invite-perm_s"

        fun userPartyRequest(accountId: String, token: String): EpicRequest = EpicRequest(
            method = "GET",
            url = PARTY_HOST + "/party/api/v1/Fortnite/user/" + accountId,
            headers = listOf(
                "Authorization" to "bearer $token",
                "Accept" to "application/json",
                "User-Agent" to USER_AGENT
            ),
            body = null
        )

        fun partyRequest(partyId: String, token: String): EpicRequest = EpicRequest(
            method = "GET",
            url = PARTY_HOST + "/party/api/v1/Fortnite/parties/" + partyId,
            headers = listOf(
                "Authorization" to "bearer $token",
                "Accept" to "application/json",
                "User-Agent" to USER_AGENT
            ),
            body = null
        )

        /** The PATCH body: fixed key order, so the text is the same on every run. */
        fun patchRequest(
            partyId: String,
            revision: Int,
            token: String,
            joinability: Joinability,
            invite: InvitePermission
        ): EpicRequest = EpicRequest(
            method = "PATCH",
            url = PARTY_HOST + "/party/api/v1/Fortnite/parties/" + partyId,
            headers = listOf(
                "Authorization" to "bearer $token",
                "Content-Type" to "application/json",
                "User-Agent" to USER_AGENT,
                "Accept" to "*/*",
                "Accept-Encoding" to "gzip, deflate",
                "Connection" to "keep-alive"
            ),
            body = buildString {
                append('{')
                append("\"revision\":").append(revision).append(',')
                append("\"config\":{\"joinability\":\"").append(joinability.wire).append("\"},")
                append("\"meta\":{\"update\":{\"").append(INVITE_KEY).append("\":\"")
                append(invite.wire).append("\"},\"delete\":[]}")
                append('}')
            }
        )
    }

    /** Read the party: its id, revision, your role, and both privacy settings. */
    fun read(): Result<PartyPrivacyState> {
        val token = tokenProvider()
            ?: return Result.failure(IllegalStateException("Sign in first."))
        val accountId = accountIdProvider()
            ?: return Result.failure(IllegalStateException("Sign in first."))
        return try {
            val user = transport.send(userPartyRequest(accountId, token))
            if (user.status != 200) {
                return Result.failure(IllegalStateException("Epic answered ${user.status} for your party."))
            }
            val partyId = partyIdIn(user.body)
                ?: return Result.failure(IllegalStateException("You are not in a party right now."))
            val party = transport.send(partyRequest(partyId, token))
            if (party.status != 200) {
                return Result.failure(IllegalStateException("Epic answered ${party.status} for the party."))
            }
            Result.success(stateOf(partyId, party.body, accountId))
        } catch (e: Exception) {
            val reason = e.message?.takeIf { it.isNotBlank() } ?: e.javaClass.simpleName
            Result.failure(IllegalStateException("Cannot read the party: $reason"))
        }
    }

    /**
     * Write both settings once, then read them back. The report says only what the
     * read-back showed.
     */
    fun set(joinability: Joinability, invite: InvitePermission): PrivacyReport {
        val token = tokenProvider()
            ?: return PrivacyReport(false, "Sign in first. Nothing was sent.", "no token")
        val accountId = accountIdProvider()
            ?: return PrivacyReport(false, "Sign in first. Nothing was sent.", "no account id")

        val before = read().getOrElse { error ->
            return PrivacyReport(
                false,
                "Cannot read the party, so nothing was sent. ${error.message}",
                "read failed: ${error.message}"
            )
        }
        if (!before.isCaptain) {
            return PrivacyReport(
                false,
                "Only the party leader can change the party privacy. Nothing was sent.",
                "party=${before.partyId} role not captain"
            )
        }

        val patch = patchRequest(before.partyId, before.revision, token, joinability, invite)
        val response = try {
            transport.send(patch)
        } catch (e: Exception) {
            val reason = e.message?.takeIf { it.isNotBlank() } ?: e.javaClass.simpleName
            return PrivacyReport(false, "The privacy did not change. The request failed: $reason", reason)
        }
        if (response.status !in 200..204) {
            return PrivacyReport(
                false,
                "The privacy did not change. " + epicReason(response.status, response.body),
                "party=${before.partyId} HTTP ${response.status}"
            )
        }

        // A write is not a result: read the party again and compare.
        val after = try {
            val party = transport.send(partyRequest(before.partyId, token))
            if (party.status != 200) {
                return PrivacyReport(
                    false,
                    "Epic accepted the change but the read-back failed with ${party.status}, so it is not confirmed.",
                    "party=${before.partyId} read-back HTTP ${party.status}"
                )
            }
            stateOf(before.partyId, party.body, accountId)
        } catch (e: Exception) {
            val reason = e.message?.takeIf { it.isNotBlank() } ?: e.javaClass.simpleName
            return PrivacyReport(
                false,
                "Epic accepted the change but the read-back failed, so it is not confirmed: $reason",
                "party=${before.partyId} read-back failed: $reason"
            )
        }

        val joinOk = after.joinability == joinability
        val inviteOk = after.invitePermission == invite
        val detail = "party=${before.partyId} revision ${before.revision} -> ${after.revision} " +
            "joinability=${after.joinability?.wire ?: "unknown"} " +
            "invite=${after.invitePermission?.wire ?: "unknown"}"
        return when {
            joinOk && inviteOk -> PrivacyReport(
                true,
                "The party service kept both settings. ${after.spoken}",
                detail
            )
            joinOk -> PrivacyReport(
                false,
                "Joinability changed, but the invite permission did not stick. ${after.spoken}",
                detail
            )
            inviteOk -> PrivacyReport(
                false,
                "The invite permission changed, but joinability did not stick. ${after.spoken}",
                detail
            )
            else -> PrivacyReport(
                false,
                "The party service did not keep the change. ${after.spoken}",
                detail
            )
        }
    }

    private fun stateOf(partyId: String, json: String, accountId: String): PartyPrivacyState {
        val members = Regex("\"account_id\"").findAll(json).count()
        return PartyPrivacyState(
            partyId = partyId,
            revision = Regex("\"revision\"\\s*:\\s*(\\d+)").find(json)?.groupValues?.get(1)?.toIntOrNull() ?: 0,
            memberCount = members,
            isCaptain = isCaptain(json, accountId),
            joinability = Joinability.byWire(field(json, "joinability")),
            invitePermission = InvitePermission.byWire(field(json, INVITE_KEY))
        )
    }

    /** Your own member record says CAPTAIN, not somebody else's. */
    private fun isCaptain(json: String, accountId: String): Boolean {
        val at = json.indexOf(accountId)
        if (at < 0) return false
        val next = json.indexOf("\"account_id\"", at + accountId.length)
        val segment = json.substring(at, if (next > at) next else json.length)
        return field(segment, "role") == "CAPTAIN"
    }

    private fun partyIdIn(json: String): String? {
        val start = json.indexOf("\"current\"")
        val from = if (start >= 0) start else 0
        return Regex("\"id\"\\s*:\\s*\"([^\"]{8,})\"")
            .find(json.substring(from))
            ?.groupValues?.get(1)
    }

    private fun epicReason(status: Int, body: String): String {
        val message = field(body, "errorMessage") ?: field(body, "message")
        val code = field(body, "errorCode")
        return when {
            message != null && code != null -> "Epic said: $message ($code)."
            message != null -> "Epic said: $message."
            else -> "Epic answered $status."
        }
    }
}
