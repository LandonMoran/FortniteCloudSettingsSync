package com.fortnitecloud.endpoint.http

import com.fortnitecloud.endpoint.security.TokenRedactor
import java.io.IOException

/**
 * An error response from an Epic service.
 *
 * The message and the stored response body are already redacted. Read [statusCode]
 * and [errorCode] to decide what to do. Do not show [responseBody] to the user
 * without a further redaction step if you add data to it.
 */
open class EpicApiException(
    val statusCode: Int,
    val errorCode: String?,
    rawMessage: String,
    rawBody: String? = null,
) : IOException(TokenRedactor.redact(rawMessage)) {

    /** The response body, with token-shaped text removed. */
    val responseBody: String = TokenRedactor.redact(rawBody.orEmpty())

    /** True when the party revision was out of date. */
    internal val isStaleRevision: Boolean
        get() = errorCode?.contains("stale_revision") == true ||
            responseBody.contains("stale_revision")
}

/** No saved session exists. Run `login <code>` first. */
class NotLoggedInException : IllegalStateException(
    "No saved session. Run `login <code>` first.",
)

/** The account is not in a party, or the party has no such member. */
class PartyNotFoundException(message: String) : IOException(message)

/**
 * The live switch did not start.
 *
 * The tool refuses before it writes when the party has more than one member, or
 * when the account is in a match or in matchmaking. Nothing was changed.
 */
class LiveSwitchRefusedException(message: String) : IOException(message)

/** The party did not come back after the member left it. */
class LiveSwitchTimeoutException(message: String) : IOException(message)

/** The server sent JSON that does not have the shape this library expects. */
class MalformedResponseException(message: String) : IOException(message)

/** A mnemonic is not known to the links service. */
class MnemonicNotFoundException(val mnemonic: String) : IOException(
    "The mnemonic \"$mnemonic\" was not found. Check the name and try again.",
)
