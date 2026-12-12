package com.fortnitecloudsync.eosparties

// Making another member the party leader.
//
// Route: POST {base}/parties/{partyId}/members/{memberAccountId}/promote, body {}.
// The service checks the role: only the leader can promote. FA11y reads its own
// state to find the party id first; here the caller passes the party id that
// FetchPartyState already gave it.
class PromotePartyMember(private val api: EosPartyApi) {

    fun promote(partyId: String, memberAccountId: String): PartyResponse {
        val path = "/parties/" + PartyJson.encode(partyId) +
            "/members/" + PartyJson.encode(memberAccountId) + "/promote"
        return api.request("POST", path, "{}", operation = "promoting the party member")
    }
}
