package com.fortnitecloudsync.data

import com.fortnitecloudsync.data.bridge.AuthBridge
import com.fortnitecloudsync.data.bridge.CloudBridge
import com.fortnitecloudsync.data.bridge.SettingsBridge
import com.fortnitecloudsync.data.model.CloudFile
import com.fortnitecloudsync.data.model.FortniteSetting
import com.fortnitecloudsync.data.model.FortniteSettingsDelta
import com.fortnitecloudsync.data.model.FortniteSettingsState
import com.fortnitecloudsync.data.model.SettingChoice
import com.fortnitecloudsync.data.model.SettingsGroup
import com.fortnitecloudsync.data.model.SettingsTab
import com.fortnitecloudsync.locker.LockerBackup
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

data class AuthResult(
    val success: Boolean,
    val message: String,
    val accessToken: String?,
    val accountId: String?,
    val refreshToken: String?,
    val expiresInSeconds: Long = 0L,
    val refreshExpiresInSeconds: Long = 0L
)

data class ListFilesResult(
    val success: Boolean,
    val message: String,
    val files: List<CloudFile>,
    val filteredCount: Int
)

/** Where Epic's sign-in starts, and the page that answers with the authorization code. */
data class EpicSignInUrls(
    val loginUrl: String,
    val redirectUrl: String
)

/** One finished sign-in page, and what the browser should do next. */
data class EpicSignInStep(
    val action: String,
    val code: String?,
    val url: String?,
    val message: String?
)

/**
 * Everything the app needs from the game, from Epic and from cloud storage.
 *
 * This used to be a bridge into an embedded Python runtime. It now calls the Kotlin modules
 * `settings-core`, `epic-auth` and `cloudsync` directly. The answers keep the same shape the
 * screens already read, so no screen changed with the port.
 */
object AppBackend {

    /**
     * The settings catalogue reads two JSON files from a folder. They ship in the APK's assets,
     * which are not files, so copy them out once and point the catalogue at the copy.
     */
    fun prepare(context: android.content.Context) {
        val folder = File(context.filesDir, "settings-data")
        if (!folder.isDirectory) folder.mkdirs()
        for (name in listOf("client_settings_schema_4230.json", "client_settings_defaults.json")) {
            val target = File(folder, name)
            if (target.isFile && target.length() > 0) continue
            context.assets.open("settings-data/$name").use { input ->
                target.outputStream().use { output -> input.copyTo(output) }
            }
        }
        SettingsBridge.configure(folder)
        // The locker keeps a copy of the group before each write, so a failed
        // write never loses the slots he did not touch.
        LockerBackup.writer = { json ->
            runCatching { File(context.filesDir, "locker-backup.json").writeText(json) }
        }
        Session.configure(context)
    }

    fun clearSession() {
        AuthBridge.clearSession()
    }

    fun getAuthorizationUrl(): String = AuthBridge.authorizationUrl()

    // Returns the parsed authorization code, or null when the input simply did not contain one.
    fun extractCodeFromInput(input: String): String? = AuthBridge.extractCodeFromInput(input)

    fun exchangeCodeLogin(code: String): AuthResult {
        val json = JSONObject(AuthBridge.exchangeCodeLoginJson(code))
        return AuthResult(
            success = json.optBoolean("success"),
            message = json.optString("message"),
            accessToken = json.optString("access_token").takeIf { it.isNotBlank() },
            accountId = json.optString("account_id").takeIf { it.isNotBlank() },
            refreshToken = json.optString("refresh_token").takeIf { it.isNotBlank() },
            expiresInSeconds = json.optLong("expires_in", 0L),
            refreshExpiresInSeconds = json.optLong("refresh_expires_in", 0L)
        )
    }

    fun verifyToken(): Boolean = AuthBridge.verifyToken()

    /**
     * Put the saved session into the one sign-in object the token calls use, as Python's
     * single `AUTH` object does. Without this the verifier looks at a different, empty
     * session and can never confirm a token the app kept between launches.
     */
    fun restoreSession(accessToken: String?, accountId: String?, refreshToken: String?) {
        AuthBridge.restoreSession(accessToken, accountId, refreshToken)
    }

    /**
     * Where the token request writes its steps. The app reads that file while it waits,
     * because a call into a request that is still running could block too.
     */
    fun setSignInTracePath(path: String) {
        AuthBridge.setTokenTracePath(path)
    }

    fun listFiles(
        accessToken: String,
        accountId: String,
        filterRestricted: Boolean = true
    ): ListFilesResult {
        val json = JSONObject(CloudBridge.listFilesJson(accessToken, accountId, filterRestricted))
        val filesArray = json.optJSONArray("files")
        val files = if (filesArray != null) parseCloudFiles(filesArray) else emptyList()

        return ListFilesResult(
            success = json.optBoolean("success"),
            message = json.optString("message"),
            files = files,
            filteredCount = json.optInt("filtered_count", 0)
        )
    }

    fun downloadFile(accessToken: String, accountId: String, uniqueFilename: String): ByteArray =
        CloudBridge.downloadFileBytes(accessToken, accountId, uniqueFilename)

    fun uploadFile(
        accessToken: String,
        accountId: String,
        uniqueFilename: String,
        fileData: ByteArray
    ): String = CloudBridge.uploadFileBytes(accessToken, accountId, uniqueFilename, fileData)

    fun deleteFile(accessToken: String, accountId: String, uniqueFilename: String): String =
        CloudBridge.deleteFile(accessToken, accountId, uniqueFilename)

    // Fortnite's own settings (ClientSettings.Sav), the FA11y settings editor.

    /** Start editing a settings file downloaded from cloud storage. */
    fun openFortniteSettings(data: ByteArray): FortniteSettingsState =
        parseSettingsState(JSONObject(SettingsBridge.openSettings(data)))

    /**
     * Set one setting: [settingId] is "<section>/<key>", [value] is the control's value.
     * The answer holds only the settings whose value changed.
     */
    fun applyFortniteSetting(settingId: String, value: String): FortniteSettingsDelta =
        parseSettingsDelta(JSONObject(SettingsBridge.applySetting(settingId, value)))

    /** Throw the draft away and start again from the file as it was downloaded. */
    fun discardFortniteSettings(): FortniteSettingsState =
        parseSettingsState(JSONObject(SettingsBridge.discardChanges()))

    fun fortniteSettingsState(): FortniteSettingsState =
        parseSettingsState(JSONObject(SettingsBridge.stateJson()))

    /** The edited file, ready to upload to Epic's cloud storage. */
    fun buildFortniteSettingsFile(): ByteArray = SettingsBridge.buildFile()

    fun hasFortniteSettings(): Boolean = SettingsBridge.hasSettings()

    fun closeFortniteSettings() {
        SettingsBridge.closeSettings()
    }

    // Epic sign-in, the same flow FA11y uses ------------------------------------------------

    /** Epic's sign-in page, and the page that answers with the authorization code. */
    fun signInStart(): EpicSignInUrls {
        val json = JSONObject(AuthBridge.startUrls())
        return EpicSignInUrls(
            loginUrl = json.text("login"),
            redirectUrl = json.text("redirect")
        )
    }

    /** One finished page: returns what the browser should do next. */
    fun readSignInPage(url: String, text: String, source: String): EpicSignInStep {
        val json = JSONObject(AuthBridge.readPage(url, text, source))
        return EpicSignInStep(
            action = json.text("action"),
            code = json.text("code").takeIf { it.isNotBlank() },
            url = json.text("url").takeIf { it.isNotBlank() },
            message = json.text("message").takeIf { it.isNotBlank() }
        )
    }

    fun resetSignIn() {
        AuthBridge.resetSignIn()
    }

    private fun JSONObject.text(key: String): String {
        val value = opt(key) ?: return ""
        return if (value == JSONObject.NULL) "" else value.toString()
    }

    private fun parseSettingsState(json: JSONObject): FortniteSettingsState {
        if (!json.optBoolean("ok")) {
            return FortniteSettingsState(
                ok = false,
                error = json.text("error").ifBlank { "Could not read your Fortnite settings." },
                tabs = emptyList(),
                changes = emptyList(),
                status = ""
            )
        }

        val changes = changesOf(json)
        return FortniteSettingsState(
            ok = true,
            error = null,
            tabs = tabsOf(json, changes.toSet()),
            changes = changes,
            status = json.text("status")
        )
    }

    private fun parseSettingsDelta(json: JSONObject): FortniteSettingsDelta {
        if (!json.optBoolean("ok")) {
            return FortniteSettingsDelta(
                ok = false,
                error = json.text("error").ifBlank { "Could not change that setting." },
                tabs = emptyList(),
                changes = emptyList(),
                status = "",
                ms = 0.0
            )
        }

        val changes = changesOf(json)
        return FortniteSettingsDelta(
            ok = true,
            error = null,
            tabs = tabsOf(json, changes.toSet()),
            changes = changes,
            status = json.text("status"),
            ms = json.optDouble("ms", 0.0)
        )
    }

    private fun changesOf(json: JSONObject): List<String> =
        json.optJSONArray("changes")?.let { array ->
            (0 until array.length()).mapNotNull { index ->
                array.optString(index).takeIf { it.isNotBlank() }
            }
        } ?: emptyList()

    private fun tabsOf(json: JSONObject, changedLabels: Set<String>): List<SettingsTab> {
        val tabs = ArrayList<SettingsTab>()
        val tabsArray = json.optJSONArray("tabs") ?: return tabs
        for (i in 0 until tabsArray.length()) {
            val tabObject = tabsArray.optJSONObject(i) ?: continue
            tabs.add(
                SettingsTab(
                    name = tabObject.text("name"),
                    groups = parseGroups(tabObject.optJSONArray("groups"), changedLabels)
                )
            )
        }
        return tabs
    }

    private fun parseGroups(groupsArray: JSONArray?, changedLabels: Set<String>): List<SettingsGroup> {
        if (groupsArray == null) return emptyList()
        val groups = ArrayList<SettingsGroup>(groupsArray.length())
        for (i in 0 until groupsArray.length()) {
            val groupObject = groupsArray.optJSONObject(i) ?: continue
            groups.add(
                SettingsGroup(
                    heading = groupObject.text("heading"),
                    settings = parseSettings(groupObject.optJSONArray("settings"), changedLabels)
                )
            )
        }
        return groups
    }

    private fun parseSettings(settingsArray: JSONArray?, changedLabels: Set<String>): List<FortniteSetting> {
        if (settingsArray == null) return emptyList()
        val settings = ArrayList<FortniteSetting>(settingsArray.length())
        for (i in 0 until settingsArray.length()) {
            val settingObject = settingsArray.optJSONObject(i) ?: continue
            settings.add(parseSetting(settingObject, changedLabels))
        }
        return settings
    }

    private fun parseSetting(json: JSONObject, changedLabels: Set<String>): FortniteSetting {
        val choices = ArrayList<SettingChoice>()
        json.optJSONArray("choices")?.let { array ->
            for (i in 0 until array.length()) {
                val choiceObject = array.optJSONObject(i) ?: continue
                choices.add(SettingChoice(choiceObject.text("value"), choiceObject.text("label")))
            }
        }
        val label = json.text("label")
        return FortniteSetting(
            id = json.text("id"),
            section = json.text("section"),
            key = json.text("key"),
            label = label,
            description = json.text("description"),
            showDescription = json.optBoolean("show_description"),
            kind = json.text("kind"),
            value = json.text("value"),
            choices = choices,
            gameDefault = if (json.has("default") && !json.isNull("default")) json.text("default") else null,
            min = json.optDouble("min", 0.0),
            max = json.optDouble("max", 0.0),
            step = json.optDouble("step", 1.0),
            decimals = json.optInt("decimals", 0),
            changed = label in changedLabels
        )
    }

    private fun parseCloudFiles(filesArray: JSONArray): List<CloudFile> {
        val files = ArrayList<CloudFile>(filesArray.length())
        for (i in 0 until filesArray.length()) {
            val fileObject = filesArray.optJSONObject(i) ?: continue
            parseCloudFile(fileObject)?.let(files::add)
        }
        return files
    }

    private fun parseCloudFile(fileObject: JSONObject): CloudFile? {
        val filename = fileObject.optString("uniqueFilename").takeIf { it.isNotBlank() } ?: return null
        val length = fileObject.optLong("length", 0L)
        val modified = fileObject.optString("lastModified").takeIf { it.isNotBlank() }
            ?: fileObject.optString("uploaded").takeIf { it.isNotBlank() }
            ?: fileObject.optString("updated").takeIf { it.isNotBlank() }
            ?: fileObject.optString("dateModified").takeIf { it.isNotBlank() }
        return CloudFile(
            uniqueFilename = filename,
            length = length,
            lastModified = modified
        )
    }
}
