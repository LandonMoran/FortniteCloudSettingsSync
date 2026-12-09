package com.fortnitecloudsync.data

import com.fortnitecloudsync.data.python.PythonBackend
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

// Authentication repository backed by the embedded Python module.
class AuthRepository {

    var accessToken: String? = null
        private set
    var accountId: String? = null
        private set
    var refreshToken: String? = null
        private set

    val isAuthenticated: Boolean
        get() = accessToken != null && accountId != null

    fun clearSession() {
        PythonBackend.clearSession()
        accessToken = null
        accountId = null
        refreshToken = null
    }

    fun getAuthorizationUrl(): String = PythonBackend.getAuthorizationUrl()

    suspend fun extractCode(input: String): String? = withContext(Dispatchers.Default) {
        PythonBackend.extractCodeFromInput(input)
    }

    // The token request is one blocking call into Python: it returns when Epic answers,
    // and not at all when the connection stalls. Callers run it on their own thread and
    // give it a time limit, because a coroutine timeout cannot stop a blocked call.
    fun exchangeCodeNow(code: String): Result<String> {
        return try {
            val result = PythonBackend.exchangeCodeLogin(code)

            if (result.success && result.accessToken != null && result.accountId != null) {
                accessToken = result.accessToken
                accountId = result.accountId
                refreshToken = result.refreshToken
                Result.success(result.message)
            } else {
                Result.failure(Exception(result.message.ifBlank { "Authentication failed" }))
            }
        } catch (e: Exception) {
            val reason = e.message?.takeIf { it.isNotBlank() } ?: "the token request failed"
            Result.failure(Exception(reason))
        }
    }

    suspend fun verifyToken(): Boolean = withContext(Dispatchers.IO) {
        try {
            accessToken != null && PythonBackend.verifyToken()
        } catch (_: Exception) {
            false
        }
    }
}
