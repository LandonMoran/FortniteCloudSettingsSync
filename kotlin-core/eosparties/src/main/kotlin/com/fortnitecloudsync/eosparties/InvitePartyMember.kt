package com.fortnitecloudsync.eosparties

// Sending, accepting and declining a party invite.
//
// Routes and shapes as FA11y sends them (epic_eos.py, EpicParties.invite and
// decline_invite):
//   POST   {base}/users/{inviteeAccountId}/invites/{myAccountId}   body {}
//   DELETE {base}/users/{myAccountId}/invites/{inviterAccountId}
//
// The invite is addressed to the invitee; the sender is the last path segment.
// 409 means an invite to that player already exists, which is not a failure.
// 404 on the decline means the invite is already gone, also not a failure.
//
// Accepting a join request is the same call as inviting: the player who asked
// becomes a normal invitee.
class InvitePartyMember(private val api: EosPartyApi) {

    fun invite(inviteeAccountId: String): PartyResponse {
        val path = "/users/" + PartyJson.encode(inviteeAccountId) +
            "/invites/" + PartyJson.encode(api.selfId())
        return api.request("POST", path, "{}", operation = "the party invite", accept = setOf(409))
    }

    fun acceptJoinRequest(requesterAccountId: String): PartyResponse = invite(requesterAccountId)

    fun decline(inviterAccountId: String): PartyResponse {
        val path = "/users/" + PartyJson.encode(api.selfId()) +
            "/invites/" + PartyJson.encode(inviterAccountId)
        return api.request("DELETE", path, operation = "declining the party invite", accept = setOf(404))
    }
}
