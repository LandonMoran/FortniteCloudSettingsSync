package com.fortnitecloudsync.eosparties

// Joining a party when you know its party id. The invite path ends here too.
//
// Routes (FA11y, epic_eos.py):
//   POST {base}/parties/{partyId}/members/{myAccountId}/join
//   POST {base}/parties/{partyId}/members/{myAccountId}/keep-alive   body {}
//
// The join body carries my own running-game connection:
//   {"connection":{"id":...,"deployment_id":...,"meta":{...}},"meta":{}}
// FA11y takes that connection from my party record (meta game "fn", or an id
// with "#sub-eas-"). A join that names it is what makes the open game follow the
// party change in about a second and a half.
//
// FA11y does not send keep-alive: the connection is enough for it. The route
// stays here for callers that want to hold a membership the SDK way.
class JoinPartyById(private val api: EosPartyApi) {

    fun join(partyId: String, connection: PartyConnection): PartyResponse {
        val path = "/parties/" + PartyJson.encode(partyId) +
            "/members/" + PartyJson.encode(api.selfId()) + "/join"
        val body = Json.write(
            linkedMapOf(
                "connection" to linkedMapOf(
                    "id" to connection.id,
                    "deployment_id" to connection.deploymentId,
                    "meta" to connection.meta
                ),
                "meta" to emptyMap<String, Any?>()
            )
        )
        return api.request("POST", path, body, operation = "joining the party")
    }

    fun keepAlive(partyId: String): PartyResponse {
        val path = "/parties/" + PartyJson.encode(partyId) +
            "/members/" + PartyJson.encode(api.selfId()) + "/keep-alive"
        return api.request("POST", path, "{}", operation = "staying in the party")
    }
}
