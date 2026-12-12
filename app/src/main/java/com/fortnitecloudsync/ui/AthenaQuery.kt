package com.fortnitecloudsync.ui

import com.fortnitecloudsync.eosparties.EpicUserAgent
import com.fortnitecloudsync.eosparties.PartyRequest
import com.fortnitecloudsync.eosparties.PartyTransport
import com.fortnitecloudsync.progress.AthenaProgress
import java.util.UUID

/**
 * The one read the Progress and Passes tabs share: QueryProfile on athena.
 *
 * It is the same route the locker already uses. The answer is data; nothing in
 * it is followed.
 */
object AthenaQuery {

    const val BASE_URL = "https://fortnite-public-service-prod11.ol.epicgames.com"

    fun url(accountId: String): String = BASE_URL +
        "/fortnite/api/game/v2/profile/" + accountId + "/client/QueryProfile?profileId=athena&rvn=-1"

    /** The profile, or null when the read failed or the body is not a profile. */
    fun read(transport: PartyTransport, bearer: String, accountId: String): AthenaProgress? {
        val response = try {
            transport.send(
                PartyRequest(
                    method = "POST",
                    url = url(accountId),
                    headers = mapOf(
                        "Authorization" to "Bearer $bearer",
                        "Accept" to "application/json",
                        "Content-Type" to "application/json",
                        "X-Epic-Correlation-ID" to UUID.randomUUID().toString(),
                        "User-Agent" to EpicUserAgent.VALUE
                    ),
                    body = "{}"
                )
            )
        } catch (e: Exception) {
            return null
        }
        if (!response.isSuccess) return null
        return AthenaProgress.parse(response.body)
    }
}
