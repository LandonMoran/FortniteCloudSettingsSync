package com.fortnitecloudsync.eosparties

// Removing a member from a party, and leaving a party.
//
// Route (FA11y, epic_eos.py):
//   DELETE {base}/parties/{partyId}/members/{accountId}
//
// The service does not tell the difference between a leader removing someone and
// a member leaving. The same call does both; the role check is on the server.
// 404 means the membership is already gone, which is not a failure.
class KickPartyMember(private val api: EosPartyApi) {

    fun kick(partyId: String, memberAccountId: String): PartyResponse {
        val path = "/parties/" + PartyJson.encode(partyId) +
            "/members/" + PartyJson.encode(memberAccountId)
        return api.request("DELETE", path, operation = "removing the party member", accept = setOf(404))
    }

    fun leave(partyId: String): PartyResponse = kick(partyId, api.selfId())
}
