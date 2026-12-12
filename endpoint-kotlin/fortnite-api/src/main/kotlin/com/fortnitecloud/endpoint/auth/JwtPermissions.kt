package com.fortnitecloud.endpoint.auth

import com.fortnitecloud.endpoint.http.stringOrNull
import com.google.gson.JsonObject
import com.google.gson.JsonParser
import java.io.ByteArrayOutputStream
import java.nio.charset.StandardCharsets
import java.util.Base64
import java.util.zip.Inflater

/**
 * Reads the permission list from an Epic `eg1` access token.
 *
 * An `eg1` token is a JWT. The middle segment is a base64url JSON object. Its `p`
 * claim is a base64url zlib stream with one permission per line, and a leading `+`
 * marks a permission that is present.
 *
 * All functions return an empty list when the token is not a JWT or when the claim
 * is missing. They never throw for a bad token, because a status screen must still
 * work with an opaque token.
 */
object JwtPermissions {

    /** The JWT payload as a JSON object, or null when the token is not a JWT. */
    fun payload(accessToken: String): JsonObject? {
        val parts = accessToken.trim().split('.')
        if (parts.size < 2) return null
        val bytes = decodeBase64Url(parts[1]) ?: return null
        val text = String(bytes, StandardCharsets.UTF_8)
        return runCatching { JsonParser.parseString(text).asJsonObject }.getOrNull()
    }

    /**
     * The permission list from the `p` claim, in server order, with the leading
     * `+` removed. Returns an empty list when there is no permission claim.
     */
    fun permissions(accessToken: String): List<String> {
        val claim = payload(accessToken)?.stringOrNull("p") ?: return emptyList()
        val compressed = decodeBase64Url(claim) ?: return emptyList()
        if (compressed.size <= 2) return emptyList()

        // The first two bytes are the zlib header. Inflater starts after them.
        val inflated = runCatching { inflate(compressed.copyOfRange(2, compressed.size)) }
            .getOrNull() ?: return emptyList()

        return String(inflated, StandardCharsets.UTF_8)
            .lineSequence()
            .map { it.trim().removePrefix("+") }
            .filter { it.isNotEmpty() }
            .toList()
    }

    /** True when the token lists [permission]. */
    fun has(accessToken: String, permission: String): Boolean =
        permissions(accessToken).any { it == permission }

    private fun decodeBase64Url(value: String): ByteArray? {
        val trimmed = value.trim()
        if (trimmed.isEmpty()) return null
        val padded = trimmed + "=".repeat((4 - trimmed.length % 4) % 4)
        return runCatching { Base64.getUrlDecoder().decode(padded) }.getOrNull()
    }

    private fun inflate(data: ByteArray): ByteArray {
        // The zlib header is already skipped, so the stream is raw deflate data.
        val inflater = Inflater(true)
        try {
            inflater.setInput(data)
            val output = ByteArrayOutputStream(data.size * 4)
            val buffer = ByteArray(4096)
            while (!inflater.finished()) {
                val count = inflater.inflate(buffer)
                if (count == 0) {
                    if (inflater.needsInput() || inflater.needsDictionary()) break
                } else {
                    output.write(buffer, 0, count)
                }
            }
            return output.toByteArray()
        } finally {
            inflater.end()
        }
    }
}
