/** The Fortnite cloud-storage half of the Python module, with the same request bytes. */
package com.fortnitecloud.cloudsync

import java.io.IOException
import java.nio.file.Files
import java.nio.file.Path

/** The four values Python returns from `list_files_data`. */
data class ListFilesResult(
    val success: Boolean,
    val message: String,
    val files: List<Map<String, Any?>>,
    val filteredCount: Int,
)

/**
 * Handle Fortnite cloud storage operations.
 *
 * The Python module has no retry and no conflict handling of its own. A 409, a 403 or a 401
 * becomes an error message that includes the status and the response text; only `requests`
 * itself follows redirects. This class keeps that behaviour, because the app's sync logic is
 * built on those answers.
 */
class FortniteCloudStorage(
    val auth: EpicGamesAuth,
    baseUrl: String = FORTNITE_BASE_URL,
    private val http: CloudHttpClient = CloudHttpClient(),
) {
    var baseUrl: String = baseUrl
    val restrictedFiles: MutableSet<String> = RESTRICTED_FILES.toMutableSet()
    val uuidPattern: Regex = UUID_PATTERN
    var blacklistedPatterns: MutableList<String> = mutableListOf()

    fun formatSize(bytesCount: Long): String = when {
        bytesCount >= 1024L * 1024L -> PyCompat.fixed(bytesCount / (1024.0 * 1024.0), 1) + " MB"
        bytesCount >= 1024L -> PyCompat.fixed(bytesCount / 1024.0, 1) + " KB"
        else -> "$bytesCount bytes"
    }

    fun isFileAllowed(filename: String): Boolean {
        if (filename in restrictedFiles) return false
        if (uuidPattern.containsMatchIn(filename)) return false
        for (pattern in blacklistedPatterns) {
            if (Regex(pattern, RegexOption.IGNORE_CASE).containsMatchIn(filename)) return false
        }
        return true
    }

    /** `list_files_data`: the same four answers, including the filtered-file count. */
    fun listFilesData(filterRestricted: Boolean = true): ListFilesResult {
        val token = auth.accessToken
        val accountId = auth.accountId
        if (token.isNullOrEmpty() || accountId.isNullOrEmpty()) {
            return ListFilesResult(false, "Authentication required", emptyList(), 0)
        }

        val url = "$baseUrl/fortnite/api/cloudstorage/user/$accountId"
        val headers = linkedMapOf("Authorization" to "bearer $token")

        return try {
            val response = http.get(url, headers)
            response.raiseForStatus()
            val data = JsonValue.parse(response.text)

            val files: List<Map<String, Any?>> = when (data) {
                is List<*> -> data.mapNotNull { JsonValue.asStringMap(it) }
                is Map<*, *> -> {
                    @Suppress("UNCHECKED_CAST")
                    val map = data as Map<String, Any?>
                    when {
                        "files" in map -> (map["files"] as? List<*>)
                            ?.mapNotNull { JsonValue.asStringMap(it) } ?: emptyList()
                        "data" in map -> {
                            val inner = map["data"]
                            if (inner is List<*>) inner.mapNotNull { JsonValue.asStringMap(it) }
                            else listOfNotNull(JsonValue.asStringMap(inner))
                        }
                        "items" in map -> (map["items"] as? List<*>)
                            ?.mapNotNull { JsonValue.asStringMap(it) } ?: emptyList()
                        "uniqueFilename" in map -> listOf(map)
                        else -> {
                            val keys = map.keys.toList()
                            return ListFilesResult(
                                true,
                                "Unexpected response format: ${PyCompat.listRepr(keys)}",
                                emptyList(),
                                0,
                            )
                        }
                    }
                }
                else -> return ListFilesResult(
                    true,
                    "Unexpected response type: <class '${PyCompat.jsonTypeName(data)}'>",
                    emptyList(),
                    0,
                )
            }

            val originalCount = files.size
            val filtered = if (filterRestricted) {
                files.filter { isFileAllowed(JsonValue.stringOrNull(it["uniqueFilename"]) ?: "") }
            } else {
                files
            }
            val filteredCount = originalCount - filtered.size
            val message = if (filteredCount > 0) {
                "Found ${filtered.size} files in cloud storage " +
                    "(filtered $filteredCount restricted files)"
            } else {
                "Found ${filtered.size} files in cloud storage"
            }
            ListFilesResult(true, message, filtered, filteredCount)
        } catch (exc: CloudRequestException) {
            var errorMessage = "Failed to list cloud storage files: ${exc.message}"
            if (exc is CloudHttpStatusException) {
                errorMessage += "\nStatus: ${exc.response.status}\nResponse: ${exc.response.text}"
            }
            ListFilesResult(false, errorMessage, emptyList(), 0)
        }
    }

    fun listFiles(filterRestricted: Boolean = true): Triple<Boolean, String, List<Map<String, Any?>>> {
        val result = listFilesData(filterRestricted)
        return Triple(result.success, result.message, result.files)
    }

    /** `download_file_to_bytes` on top of the same private download the Python module has. */
    fun downloadFileToBytes(uniqueFilename: String): ByteArray {
        val (success, message, data) = downloadFileBytes(uniqueFilename)
        if (!success) throw CloudOperationException(message)
        return data
    }

    private fun downloadFileBytes(uniqueFilename: String): Triple<Boolean, String, ByteArray> {
        val token = auth.accessToken
        val accountId = auth.accountId
        if (token.isNullOrEmpty() || accountId.isNullOrEmpty()) {
            return Triple(false, "Authentication required", ByteArray(0))
        }
        if (!isFileAllowed(uniqueFilename)) {
            return Triple(
                false,
                "File $uniqueFilename is restricted and cannot be downloaded",
                ByteArray(0),
            )
        }

        val encodedFilename = PyCompat.quote(uniqueFilename)
        val url = "$baseUrl/fortnite/api/cloudstorage/user/$accountId/$encodedFilename"
        val headers = linkedMapOf("Authorization" to "bearer $token")

        return try {
            val response = http.get(url, headers)
            response.raiseForStatus()
            Triple(
                true,
                "Downloaded $uniqueFilename (${formatSize(response.body.size.toLong())})",
                response.body,
            )
        } catch (exc: CloudRequestException) {
            Triple(false, "Download failed: ${exc.message}", ByteArray(0))
        }
    }

    /** Saves the bytes the same way `download_file` does, with the same message text. */
    fun downloadFile(uniqueFilename: String, localPath: String): Pair<Boolean, String> {
        val (success, message, data) = downloadFileBytes(uniqueFilename)
        if (!success) return false to message
        return try {
            Files.write(Path.of(localPath), data)
            true to "$message\nSaved to: $localPath"
        } catch (exc: IOException) {
            false to "Failed to save file: ${exc.message}"
        }
    }

    /** `upload_file_from_bytes`: list first (to say Replaced or Uploaded), then PUT. */
    fun uploadFileFromBytes(uniqueFilename: String, fileData: ByteArray): String {
        val (success, message) = uploadFileBytes(uniqueFilename, fileData)
        if (!success) throw CloudOperationException(message)
        return message
    }

    private fun uploadFileBytes(
        uniqueFilename: String,
        fileData: ByteArray,
    ): Pair<Boolean, String> {
        val token = auth.accessToken
        val accountId = auth.accountId
        if (token.isNullOrEmpty() || accountId.isNullOrEmpty()) {
            return false to "Authentication required"
        }
        if (!isFileAllowed(uniqueFilename)) {
            return false to "File $uniqueFilename is restricted and cannot be modified"
        }

        val encodedFilename = PyCompat.quote(uniqueFilename)
        val url = "$baseUrl/fortnite/api/cloudstorage/user/$accountId/$encodedFilename"
        val headers = linkedMapOf(
            "Authorization" to "bearer $token",
            "Content-Type" to "application/octet-stream",
        )

        return try {
            // Python ignores a failure of this list call: it gets an empty list back and still
            // sends the PUT. The port must do that too, or it would send fewer requests.
            val fileExists = listFilesData(false).files.any {
                JsonValue.stringOrNull(it["uniqueFilename"]) == uniqueFilename
            }
            val response = http.put(url, headers, fileData)
            response.raiseForStatus()

            val action = if (fileExists) "Replaced" else "Uploaded"
            true to "$action $uniqueFilename (${formatSize(fileData.size.toLong())})\n" +
                "Status: ${response.status}"
        } catch (exc: CloudRequestException) {
            var errorMessage = "Upload failed: ${exc.message}"
            if (exc is CloudHttpStatusException) {
                errorMessage += "\nStatus: ${exc.response.status}\nResponse: ${exc.response.text}"
            }
            false to errorMessage
        }
    }

    fun uploadFile(localPath: String, uniqueFilename: String): Pair<Boolean, String> {
        val path = Path.of(localPath)
        if (!Files.exists(path)) {
            return false to "Local file not found: $localPath"
        }
        val data = try {
            Files.readAllBytes(path)
        } catch (exc: IOException) {
            return false to "Failed to read local file: ${exc.message}"
        }
        return uploadFileBytes(uniqueFilename, data)
    }

    fun deleteFile(uniqueFilename: String): Pair<Boolean, String> {
        val token = auth.accessToken
        val accountId = auth.accountId
        if (token.isNullOrEmpty() || accountId.isNullOrEmpty()) {
            return false to "Authentication required"
        }
        if (!isFileAllowed(uniqueFilename)) {
            return false to "File $uniqueFilename is restricted and cannot be deleted"
        }

        val encodedFilename = PyCompat.quote(uniqueFilename)
        val url = "$baseUrl/fortnite/api/cloudstorage/user/$accountId/$encodedFilename"
        val headers = linkedMapOf("Authorization" to "bearer $token")

        return try {
            val response = http.delete(url, headers)
            response.raiseForStatus()
            true to "Deleted $uniqueFilename\nStatus: ${response.status}"
        } catch (exc: CloudRequestException) {
            var errorMessage = "Deletion failed: ${exc.message}"
            if (exc is CloudHttpStatusException) {
                errorMessage += "\nStatus: ${exc.response.status}\nResponse: ${exc.response.text}"
            }
            false to errorMessage
        }
    }
}

/** Python's `RuntimeError` from `download_file_to_bytes`, `upload_file_from_bytes`, `delete_file`. */
class CloudOperationException(message: String) : RuntimeException(message)

val RESTRICTED_FILES: Set<String> = setOf("ClientSettingsSwitch.Sav")

val UUID_PATTERN: Regex = Regex(
    """^[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}_r\d+_a\d+\.sav$""",
    RegexOption.IGNORE_CASE,
)
