package com.fortnitecloud.endpoint.http

import com.fortnitecloud.endpoint.security.TokenRedactor

/**
 * A small log sink for the library.
 *
 * Every line passes through [TokenRedactor] before it reaches [sink], so a token
 * cannot reach the log even if a caller passes one by mistake. The default sink
 * writes to standard error.
 *
 * An Android app can replace the sink, for example to write to Logcat, or turn
 * logging off with `EpicLog.sink = {}`.
 */
object EpicLog {

    @Volatile
    var sink: (String) -> Unit = { line -> System.err.println(line) }

    /** Writes one already-formed line, after redaction. */
    internal fun write(line: String) {
        sink(TokenRedactor.redact(line))
    }

    fun info(message: String) {
        write("info: $message")
    }

    fun warn(message: String) {
        write("warn: $message")
    }
}
