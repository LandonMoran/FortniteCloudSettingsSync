/**
 * Epic Games authentication: the code exchange and the token check.
 *
 * This is the sign-in half of `fortnite_cloud_sync_backend.py` (`EpicGamesAuth`). The other half,
 * cloud storage, is not part of this port. The request is written byte for byte like the Python
 * `requests` call: same URL and path, same form body and field order, same header lines and
 * order, same Basic credentials, same redirects and the same `(5, 10)` timeout.
 *
 * Python does not refresh an expired access token: `verify_token` simply returns false and the
 * stored refresh token is left for a later sign-in. This port does the same, on purpose.
 */
package com.fortnitecloud.epic

import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import java.nio.charset.StandardCharsets
import java.util.Base64

const val EPIC_CLIENT_SECRET = "e1f31c211f28413186262d37a13fc84d"
const val ACCOUNT_BASE_URL = "https://account-public-service-prod03.ol.epicgames.com"
const val FORTNITE_BASE_URL = "https://fortnite-public-service-prod11.ol.epicgames.com"
const val AUTHORIZATION_URL =
    "https://www.epicgames.com/id/logout?redirectUrl=https%3A//www.epicgames.com/id/login%3F" +
        "redirectUrl%3Dhttps%253A//www.epicgames.com/id/api/redirect%253F" +
        "clientId%253Dec684b8c687f479fadea3cb2ad83f5c6%2526responseType%253Dcode"

/**
 * The `User-Agent` the recorded Python `requests` sends. `requests` puts its own version in this
 * header, so the Kotlin port must name the same version to send the same bytes. The value comes
 * from the environment that recorded `src/test/resources/fixtures/epic/http_cases.json`.
 */
const val PYTHON_REQUESTS_USER_AGENT = "python-requests/2.34.2"

class EpicGamesAuth(
    clientIdValue: String = EPIC_CLIENT_ID,
    private val clientSecret: String = EPIC_CLIENT_SECRET,
    baseUrl: String = ACCOUNT_BASE_URL,
) {
    private val clientId: String = clientIdValue
    private val accountBaseUrl: String = baseUrl.trimEnd('/')

    var accessToken: String? = null
        private set
    var accountId: String? = null
        private set
    var refreshToken: String? = null
        private set

    // How long Epic said the two tokens last. The app saves the refresh token and
    // its expiry, so it can renew without a browser the next time.
    var accessExpiresInSeconds: Long = 0L
        private set
    var refreshExpiresInSeconds: Long = 0L
        private set

    fun clearSession() {
        accessToken = null
        accountId = null
        refreshToken = null
    }

    /** Put back a session the app kept, the way the Python object's attributes hold it. */
    fun restoreSession(accessToken: String? = null, accountId: String? = null, refreshToken: String? = null) {
        this.accessToken = accessToken
        this.accountId = accountId
        this.refreshToken = refreshToken
    }

    fun getAuthHeader(): String {
        val text = "$clientId:$clientSecret"
        return Base64.getEncoder().encodeToString(text.toByteArray(StandardCharsets.UTF_8))
    }

    fun getAuthorizationUrl(): String = AUTHORIZATION_URL

    /**
     * Trade the browser's authorization code for tokens.
     *
     * The result is Python's `(success, message)` pair. A network failure is a message, not an
     * exception. A 200 response whose body is not JSON raises, exactly as `response.json()` does
     * in Python.
     */
    fun exchangeCodeLogin(exchangeCode: String): Pair<Boolean, String> {
        val url = "$accountBaseUrl/account/api/oauth/token"
        val headers = apiHeaders()
        headers["Authorization"] = "basic ${getAuthHeader()}"
        headers["Content-Type"] = "application/x-www-form-urlencoded"
        val body = PyText.urlEncode(
            listOf(
                "grant_type" to "authorization_code",
                // A code can arrive still URL-encoded from the page link.
                "code" to PyText.unquote(exchangeCode),
                "token_type" to "eg1",
            )
        ).toByteArray(StandardCharsets.UTF_8)

        val response = try {
            RawHttpClient.request("POST", url, headers, body)
        } catch (error: EpicHttpException) {
            return false to "Network error during authentication: ${error.message}"
        }

        if (response.status == 200) {
            val result = parseObject(response.text())
                ?: throw IllegalStateException("Epic's token answer was not a JSON object")
            accessToken = valueText(result["access_token"])
            accountId = valueText(result["account_id"])
            refreshToken = valueText(result["refresh_token"])
            accessExpiresInSeconds = number(result["expires_in"])
            refreshExpiresInSeconds = number(result["refresh_expires_in"])
            if (!accessToken.isNullOrEmpty() && !accountId.isNullOrEmpty()) {
                return true to "Authentication successful! Account ID: $accountId"
            }
            return false to "Authentication failed: Missing token or account ID"
        }

        var errorMessage: String
        val errorData = try {
            parseObject(response.text())
        } catch (error: Exception) {
            null
        }
        if (errorData != null) {
            val rawMessage = if (errorData.containsKey("errorMessage")) errorData["errorMessage"] else "Unknown error"
            errorMessage = PyText.str(rawMessage)
            val rawCode = if (errorData.containsKey("errorCode")) errorData["errorCode"] else ""
            val errorCode = PyText.str(rawCode)
            if (errorCode.isNotEmpty()) errorMessage = "$errorMessage [$errorCode]"
        } else {
            errorMessage = response.text()
        }
        return false to "Authentication failed: ${response.status}\nError: $errorMessage"
    }

    /** The JSON text `exchange_code_login_json` returns, for the Android bridge. */
    fun exchangeCodeLoginJson(exchangeCode: String): String {
        val (success, message) = exchangeCodeLogin(exchangeCode)
        return PyJson.dumps(
            linkedMapOf(
                "success" to success,
                "message" to message,
                "access_token" to accessToken,
                "account_id" to accountId,
                "refresh_token" to refreshToken,
                "expires_in" to accessExpiresInSeconds,
                "refresh_expires_in" to refreshExpiresInSeconds,
            )
        )
    }

    /** True only when Epic answers 200. There is no refresh request here, as in the Python. */
    fun verifyToken(): Boolean {
        val token = accessToken ?: return false
        val url = "$accountBaseUrl/account/api/oauth/verify"
        val headers = apiHeaders()
        headers["Authorization"] = "bearer $token"
        return try {
            RawHttpClient.request("GET", url, headers, null).status == 200
        } catch (error: EpicHttpException) {
            false
        }
    }

    /** The headers `requests` adds, in the order it writes them, before the call's own headers. */
    private fun apiHeaders(): LinkedHashMap<String, String> = linkedMapOf(
        "User-Agent" to PYTHON_REQUESTS_USER_AGENT,
        "Accept-Encoding" to "gzip, deflate",
        "Accept" to "*/*",
        "Connection" to "keep-alive",
    )

    private fun parseObject(text: String): Map<String, Any?>? {
        val type = object : TypeToken<Map<String, Any?>>() {}.type
        return Gson().fromJson(text, type)
    }

    private fun valueText(value: Any?): String? = when (value) {
        null -> null
        is String -> value
        else -> PyText.str(value)
    }

    private fun number(value: Any?): Long = when (value) {
        is Number -> value.toLong()
        is String -> value.toLongOrNull() ?: 0L
        else -> 0L
    }
}
