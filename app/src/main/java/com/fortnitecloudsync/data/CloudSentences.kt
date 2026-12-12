package com.fortnitecloudsync.data

/**
 * The status lines the Python app writes, word for word.
 *
 * `FortniteCloudSettingsSync.py` (`FortniteCloudApp`) is the reference: same sentences, same
 * emoji, same punctuation, same order of words. Every line the app logs for cloud work comes
 * from here, so a wording change is made in one place and the tests can compare it with the
 * Python text.
 */
object CloudSentences {

    // The first lines of the Python app's status box (create_ui).
    const val READY = "Ready. Please login with your Epic Games account."
    const val NOTE_REPLACE =
        "Note: Uploading files will automatically replace any existing files with the same name."
    const val NOTE_FILTERED = "Note: UUID-named files and some platform files (e.g. Switch) " +
        "are restricted and filtered out by default."

    // Sign-in (on_authenticate / on_login).
    const val NO_CODE = "❌ No authorization code found. Please check your input."
    const val NO_CODE_HINT = "   You should paste the URL, JSON response, or the code itself."
    const val AUTHENTICATING = "🔄 Authenticating with Epic Games..."

    /** `🔑 Authorization code extracted: {code[:6]}...{code[-4:]}`. */
    fun codeExtracted(code: String): String =
        "🔑 Authorization code extracted: ${code.take(6)}...${code.takeLast(4)}"

    // The file list.
    const val FETCHING = "🔄 Fetching cloud storage file list..."

    /** The backend's list message, `Found {n} files in cloud storage`. */
    fun found(count: Int, filteredCount: Int): String = if (filteredCount > 0) {
        "Found $count files in cloud storage (filtered $filteredCount restricted files)"
    } else {
        "Found $count files in cloud storage"
    }

    fun hideRestricted(hiding: Boolean): String =
        "${if (hiding) "Hiding" else "Showing"} restricted files."

    // One download (on_download / after_download_file / download_file).
    fun downloading(uniqueFilename: String): String = "⬇️ Downloading $uniqueFilename..."

    /** `✅ Downloaded {name} ({size})\nSaved to: {local_path}`. */
    fun downloaded(uniqueFilename: String, size: String, location: String): String =
        "✅ Downloaded $uniqueFilename ($size)\nSaved to: $location"

    /** The Python app logs `❌ {message}`, and download_file's message starts with this. */
    fun downloadFailed(reason: String): String = "❌ Download failed: $reason"

    fun saveFailed(reason: String): String = "❌ Failed to save file: $reason"

    // Every file (on_download_all / do_download_all_files / after_download_all).
    const val NO_FILES = "❌ No files available to download"

    fun downloadingAll(count: Int): String = "⬇️ Starting download of all $count files..."

    /** `⬇️ Downloading {i+1}/{total}: {filename}`. */
    fun downloadingPart(index: Int, total: Int, uniqueFilename: String): String =
        "⬇️ Downloading $index/$total: $uniqueFilename"

    fun partDownloadFailed(uniqueFilename: String, reason: String): String =
        "❌ Failed to download $uniqueFilename: $reason"

    /** `✅ Download complete: {ok}/{total} files downloaded successfully, {failed} failed`. */
    fun downloadAllDone(ok: Int, total: Int, failed: Int): String =
        "✅ Download complete: $ok/$total files downloaded successfully, $failed failed"

    // Upload (on_upload / do_upload_files / after_upload_files).
    fun uploadingAll(count: Int): String = "⬆️ Starting upload of $count file(s)..."

    /** `⬆️ Uploading {i+1}/{total}: {filename}`. */
    fun uploadingPart(index: Int, total: Int, name: String): String =
        "⬆️ Uploading $index/$total: $name"

    fun skippedRestricted(name: String): String = "❌ Skipping restricted file: $name"

    fun readFailed(name: String): String = "❌ Failed to read local file: $name"

    /** The Python app logs `✅ {message}` for the backend's Uploaded/Replaced sentence. */
    fun uploaded(message: String): String = "✅ $message"

    /** The Python app logs `❌ {message}` for the backend's failure sentence. */
    fun uploadFailed(message: String): String = "❌ $message"

    /** `✅ Upload complete: {ok}/{total} files uploaded successfully, {failed} failed`. */
    fun uploadAllDone(ok: Int, total: Int, failed: Int): String =
        "✅ Upload complete: $ok/$total files uploaded successfully, $failed failed"

    // Delete (on_delete / after_delete_file).
    fun deleting(uniqueFilename: String): String = "🗑️ Deleting $uniqueFilename..."

    fun deleted(message: String): String = "✅ $message"

    fun deleteFailed(message: String): String = "❌ $message"

    fun confirmDelete(uniqueFilename: String): String =
        "Are you sure you want to delete '$uniqueFilename'?\nThis action cannot be undone!"

    // What the storage class refuses (fortnite_cloud_sync_backend.py / FortniteCloudStorage).
    const val AUTHENTICATION_REQUIRED = "Authentication required"

    /** `File {name} is restricted and cannot be downloaded/moved/deleted`. */
    fun restricted(uniqueFilename: String, action: String): String =
        "File $uniqueFilename is restricted and cannot be $action"
}
