package com.fortnitecloudsync.data

import org.junit.Assert.assertEquals
import org.junit.Test

/**
 * Every line here is copied from `FortniteCloudSettingsSync.py` (`FortniteCloudApp`), which is
 * the reference. The Python source is quoted above each case, and the expected value is the
 * text that source produces.
 */
class CloudSentencesTest {

    @Test
    fun the_first_lines_are_the_python_ones() {
        // create_ui: self.log_status("Ready. Please login with your Epic Games account.")
        assertEquals("Ready. Please login with your Epic Games account.", CloudSentences.READY)
        // "Note: Uploading files will automatically replace any existing files with the same name."
        assertEquals(
            "Note: Uploading files will automatically replace any existing files with the same name.",
            CloudSentences.NOTE_REPLACE
        )
        // "Note: UUID-named files and some platform files (e.g. Switch) are restricted and filtered out by default."
        assertEquals(
            "Note: UUID-named files and some platform files (e.g. Switch) are restricted and filtered out by default.",
            CloudSentences.NOTE_FILTERED
        )
    }

    @Test
    fun a_missing_code_is_the_python_sentence() {
        // on_authenticate: log_status("❌ No authorization code found. Please check your input.")
        //                 log_status("   You should paste the URL, JSON response, or the code itself.")
        assertEquals(
            "❌ No authorization code found. Please check your input.",
            CloudSentences.NO_CODE
        )
        assertEquals(
            "   You should paste the URL, JSON response, or the code itself.",
            CloudSentences.NO_CODE_HINT
        )
        // on_authenticate: log_status("🔄 Authenticating with Epic Games...")
        assertEquals("🔄 Authenticating with Epic Games...", CloudSentences.AUTHENTICATING)
    }

    @Test
    fun the_extracted_code_line_has_no_extra_text() {
        // f"🔑 Authorization code extracted: {auth_code[:6]}...{auth_code[-4:]}"
        assertEquals(
            "🔑 Authorization code extracted: abcdef...4567",
            CloudSentences.codeExtracted("abcdef0123456789abcdef01234567")
        )
        // A short code is kept whole on both sides, as Python's slices do.
        assertEquals("🔑 Authorization code extracted: abc...abc", CloudSentences.codeExtracted("abc"))
    }

    @Test
    fun the_file_list_messages_are_the_python_ones() {
        // "🔄 Fetching cloud storage file list..."
        assertEquals("🔄 Fetching cloud storage file list...", CloudSentences.FETCHING)
        assertEquals("Found 7 files in cloud storage", CloudSentences.found(7, 0))
        assertEquals(
            "Found 3 files in cloud storage (filtered 2 restricted files)",
            CloudSentences.found(3, 2)
        )
        // on_filter_toggle: f"{'Hiding' if self.filter_restricted else 'Showing'} restricted files."
        assertEquals("Hiding restricted files.", CloudSentences.hideRestricted(true))
        assertEquals("Showing restricted files.", CloudSentences.hideRestricted(false))
    }

    @Test
    fun one_download_says_what_python_says() {
        // on_download: f"⬇️ Downloading {filename}..."
        assertEquals(
            "⬇️ Downloading ClientSettings.Sav...",
            CloudSentences.downloading("ClientSettings.Sav")
        )
        // after_download_file: f"✅ {message}"; download_file's message is
        // f"Downloaded {unique_filename} ({size_str})\nSaved to: {local_path}"
        assertEquals(
            "✅ Downloaded ClientSettings.Sav (2.0 KB)\nSaved to: /sdcard/Download/ClientSettings.Sav",
            CloudSentences.downloaded(
                "ClientSettings.Sav",
                "2.0 KB",
                "/sdcard/Download/ClientSettings.Sav"
            )
        )
        // The same "❌ {message}" line for a failed download.
        assertEquals(
            "❌ Download failed: Download failed: 403 Client Error",
            CloudSentences.downloadFailed("Download failed: 403 Client Error")
        )
    }

    @Test
    fun downloading_every_file_says_what_python_says() {
        // on_download_all: log_status("❌ No files available to download")
        assertEquals("❌ No files available to download", CloudSentences.NO_FILES)
        // f"⬇️ Starting download of all {len(self.cloud_files)} files..."
        assertEquals(
            "⬇️ Starting download of all 4 files...",
            CloudSentences.downloadingAll(4)
        )
        // do_download_all_files: f"⬇️ Downloading {i+1}/{total_files}: {filename}"
        assertEquals(
            "⬇️ Downloading 2/4: ClientSettings.Sav",
            CloudSentences.downloadingPart(2, 4, "ClientSettings.Sav")
        )
        // f"❌ Failed to download {filename}: {message}"
        assertEquals(
            "❌ Failed to download ClientSettings.Sav: Download failed: timeout",
            CloudSentences.partDownloadFailed("ClientSettings.Sav", "Download failed: timeout")
        )
        // after_download_all:
        // f"✅ Download complete: {successful}/{total} files downloaded successfully, {failed} failed"
        assertEquals(
            "✅ Download complete: 3/4 files downloaded successfully, 1 failed",
            CloudSentences.downloadAllDone(3, 4, 1)
        )
    }

    @Test
    fun uploading_files_says_what_python_says() {
        // on_upload: f"⬆️ Starting upload of {len(paths)} file(s)..."
        assertEquals("⬆️ Starting upload of 2 file(s)...", CloudSentences.uploadingAll(2))
        // do_upload_files: f"⬆️ Uploading {i+1}/{total_files}: {filename}"
        assertEquals(
            "⬆️ Uploading 1/2: ClientSettings.Sav",
            CloudSentences.uploadingPart(1, 2, "ClientSettings.Sav")
        )
        // f"❌ Skipping restricted file: {filename}"
        assertEquals(
            "❌ Skipping restricted file: ClientSettingsSwitch.Sav",
            CloudSentences.skippedRestricted("ClientSettingsSwitch.Sav")
        )
        // after_upload_files: f"✅ {message}" / f"❌ {message}"
        assertEquals(
            "✅ Uploaded ClientSettings.Sav (2.0 KB)\nStatus: 200",
            CloudSentences.uploaded("Uploaded ClientSettings.Sav (2.0 KB)\nStatus: 200")
        )
        assertEquals(
            "❌ Upload failed: 500 Server Error",
            CloudSentences.uploadFailed("Upload failed: 500 Server Error")
        )
        // f"✅ Upload complete: {successful}/{total} files uploaded successfully, {failed} failed"
        assertEquals(
            "✅ Upload complete: 1/2 files uploaded successfully, 1 failed",
            CloudSentences.uploadAllDone(1, 2, 1)
        )
    }

    @Test
    fun deleting_a_file_says_what_python_says() {
        // on_delete: f"🗑️ Deleting {filename}..."
        assertEquals(
            "🗑️ Deleting ClientSettings.Sav...",
            CloudSentences.deleting("ClientSettings.Sav")
        )
        // The confirm dialog: f"Are you sure you want to delete '{filename}'?\nThis action cannot be undone!"
        assertEquals(
            "Are you sure you want to delete 'ClientSettings.Sav'?\nThis action cannot be undone!",
            CloudSentences.confirmDelete("ClientSettings.Sav")
        )
        // after_delete_file: f"✅ {message}" / f"❌ {message}"
        assertEquals(
            "✅ Deleted ClientSettings.Sav\nStatus: 200",
            CloudSentences.deleted("Deleted ClientSettings.Sav\nStatus: 200")
        )
        assertEquals(
            "❌ Deletion failed: 404 Not Found",
            CloudSentences.deleteFailed("Deletion failed: 404 Not Found")
        )
    }

    @Test
    fun the_storage_refusals_are_the_python_ones() {
        // FortniteCloudStorage: "Authentication required"
        assertEquals("Authentication required", CloudSentences.AUTHENTICATION_REQUIRED)
        // f"File {unique_filename} is restricted and cannot be downloaded"
        assertEquals(
            "File ClientSettingsSwitch.Sav is restricted and cannot be downloaded",
            CloudSentences.restricted("ClientSettingsSwitch.Sav", "downloaded")
        )
        // f"File {unique_filename} is restricted and cannot be modified"
        assertEquals(
            "File ClientSettingsSwitch.Sav is restricted and cannot be modified",
            CloudSentences.restricted("ClientSettingsSwitch.Sav", "modified")
        )
        // f"File {unique_filename} is restricted and cannot be deleted"
        assertEquals(
            "File ClientSettingsSwitch.Sav is restricted and cannot be deleted",
            CloudSentences.restricted("ClientSettingsSwitch.Sav", "deleted")
        )
    }
}
