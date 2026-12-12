package com.fortnitecloudsync.eosparties

// Asking to join a party, and answering a request from someone else.
//
// Routes (FA11y, epic_eos.py):
//   POST   {base}/users/{partyOwnerAccountId}/joinRequests/{myAccountId}   body {}
//   DELETE {base}/users/{myAccountId}/joinRequests/{requesterAccountId}
//
// The request goes to the player, not to the party id. 409 means a request is
// already waiting, which is not a failure. 404 means that player is in no party
// they can invite to.
//
// To accept a request, invite the requester: see InvitePartyMember.acceptJoinRequest.
class RequestToJoinParty(private val api: EosPartyApi) {

    fun send(partyOwnerAccountId: String): PartyResponse {
        val path = "/users/" + PartyJson.encode(partyOwnerAccountId) +
            "/joinRequests/" + PartyJson.encode(api.selfId())
        return api.request(
            method = "POST",
            path = path,
            body = "{}",
            operation = "the request to join",
            accept = setOf(409),
            notFound = "They are not in a party that you can join."
        )
    }

    fun decline(requesterAccountId: String): PartyResponse {
        val path = "/users/" + PartyJson.encode(api.selfId()) +
            "/joinRequests/" + PartyJson.encode(requesterAccountId)
        return api.request("DELETE", path, operation = "declining the request to join", accept = setOf(404))
    }
}
