package com.fortnitecloud.endpoint

/**
 * Epic service base URLs and the public Fortnite client credentials.
 *
 * The client id and secret are not user secrets. They are the credentials of the
 * Fortnite game client itself, and they ship with the game and with open-source
 * libraries. They only identify which application makes a request.
 */
object EpicEndpoints {
    const val ACCOUNT = "https://account-public-service-prod.ol.epicgames.com"
    const val PARTY = "https://party-service-prod.ol.epicgames.com"
    const val CREATIVE = "https://fortnite-public-service-prod11.ol.epicgames.com"
    const val LINKS = "https://links-public-service-live.ol.epicgames.com"
    const val CONTENT = "https://content-service.bfda.live.use1a.on.epicgames.com"

    /** Client id of the Fortnite PC game client. */
    const val CLIENT_ID = "ec684b8c687f479fadea3cb2ad83f5c6"

    /** Public secret of the Fortnite PC game client. */
    const val CLIENT_SECRET = "e1f31c211f28413186262d37a13fc84d"
}

/**
 * Base URLs for every service this library talks to.
 *
 * The defaults are the live Epic services. Tests and local tools replace them with
 * the address of a mock server.
 */
data class ServiceEndpoints(
    val accountBase: String = EpicEndpoints.ACCOUNT,
    val partyBase: String = EpicEndpoints.PARTY,
    val creativeBase: String = EpicEndpoints.CREATIVE,
    val linksBase: String = EpicEndpoints.LINKS,
    val contentBase: String = EpicEndpoints.CONTENT,
)

/** Joins a base URL and a path without a double slash. */
internal fun joinUrl(base: String, path: String): String = base.trimEnd('/') + path
