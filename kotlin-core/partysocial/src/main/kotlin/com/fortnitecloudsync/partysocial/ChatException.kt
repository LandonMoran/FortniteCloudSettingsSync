package com.fortnitecloudsync.partysocial

// Every chat failure carries a sentence the app can speak. The HTTP status is
// kept for the log. FA11y raises EosError with a spoken sentence for the same
// cases, and these strings follow it.
class ChatException(
    val status: Int?,
    val speakable: String
) : Exception(speakable) {

    val logLine: String
        get() = buildString {
            append("chat failed")
            if (status != null) append(" (HTTP ").append(status).append(")")
            append(": ").append(speakable)
        }
}
