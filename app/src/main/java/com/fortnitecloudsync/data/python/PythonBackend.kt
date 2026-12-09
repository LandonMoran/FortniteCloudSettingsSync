package com.fortnitecloudsync.data.python

import com.chaquo.python.PyObject
import com.chaquo.python.Python
import com.fortnitecloudsync.data.model.CloudFile
import com.fortnitecloudsync.data.model.FortniteSetting
import com.fortnitecloudsync.data.model.FortniteSettingsDelta
import com.fortnitecloudsync.data.model.FortniteSettingsState
import com.fortnitecloudsync.data.model.SettingChoice
import com.fortnitecloudsync.data.model.SettingsGroup
import com.fortnitecloudsync.data.model.SettingsTab
import org.json.JSONArray
import org.json.JSONObject

data class PythonAuthResult(
    val success: Boolean,
    val message: String,
    val accessToken: String?,
    val accountId: String?,
    val refreshToken: String?
)

data class PythonListFilesResult(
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

object PythonBackend {

    private const val MODULE_NAME = "fortnite_cloud_sync_backend"
    private const val SETTINGS_MODULE_NAME = "fortnite_settings_backend"
    private const val SIGNIN_MODULE_NAME = "epic_signin_backend"

    private val module: PyObject by lazy {
        Python.getInstance().getModule(MODULE_NAME)
    }

    private val settingsModule: PyObject by lazy {
        Python.getInstance().getModule(SETTINGS_MODULE_NAME)
    }

    private val signInModule: PyObject by lazy {
        Python.getInstance().getModule(SIGNIN_MODULE_NAME)
    }

    private fun call(functionName: String, vararg args: Any?): PyObject =
        module.callAttr(functionName, *args)

    private fun callString(functionName: String, vararg args: Any?): String =
        call(functionName, *args).toString()

    private fun callBoolean(functionName: String, vararg args: Any?): Boolean =
        call(functionName, *args).toBoolean()

    private fun callSettings(functionName: String, vararg args: Any?): PyObject =
        settingsModule.callAttr(functionName, *args)

    private fun callSettingsString(functionName: String, vararg args: Any?): String =
        callSettings(functionName, *args).toString()

    private fun callSignIn(functionName: String, vararg args: Any?): PyObject =
        signInModule.callAttr(functionName, *args)

    private fun callSignInString(functionName: String, vararg args: Any?): String =
        callSignIn(functionName, *args).toString()

    fun clearSession() {
        call("clear_session")
    }

    fun getAuthorizationUrl(): String = callString("get_authorization_url")

    // Returns the parsed authorization code, or null when the input simply did not
    // contain one. Errors from the Python bridge itself (e.g. the backend failing to
    // initialise) are intentionally NOT swallowed here, so callers can distinguish
    // "no code in the input" from "the backend is broken" instead of always blaming
    // the user's input.
    fun extractCodeFromInput(input: String): String? =
        callString("extract_code_from_input", input).trim().takeIf { it.isNotBlank() }

    fun exchangeCodeLogin(code: String): PythonAuthResult {
        val json = JSONObject(callString("exchange_code_login_json", code))
        return PythonAuthResult(
            success = json.optBoolean("success"),
            message = json.optString("message"),
            accessToken = json.optString("access_token").takeIf { it.isNotBlank() },
            accountId = json.optString("account_id").takeIf { it.isNotBlank() },
            refreshToken = json.optString("refresh_token").takeIf { it.isNotBlank() }
        )
    }

    fun verifyToken(): Boolean = callBoolean("verify_token")

    /** Where the token request writes its steps. The app reads that file while it waits,
     * because a call into a request that is still running could block too. */
    fun setSignInTracePath(path: String) {
        call("set_token_trace_path", path)
    }

    fun listFiles(filterRestricted: Boolean = true): PythonListFilesResult {
        val json = JSONObject(callString("list_files_json", filterRestricted))
        val filesArray = json.optJSONArray("files")
        val files = if (filesArray != null) {
            parseCloudFiles(filesArray)
        } else {
            emptyList()
        }

        return PythonListFilesResult(
            success = json.optBoolean("success"),
            message = json.optString("message"),
            files = files,
            filteredCount = json.optInt("filtered_count", 0)
        )
    }

    fun downloadFile(uniqueFilename: String): ByteArray =
        call("download_file_bytes", uniqueFilename).toJava(ByteArray::class.java)

    fun uploadFile(uniqueFilename: String, fileData: ByteArray): String =
        callString("upload_file_bytes", uniqueFilename, fileData)

    fun deleteFile(uniqueFilename: String): String =
        callString("delete_file", uniqueFilename)

    // Fortnite's own settings (ClientSettings.Sav), edited by the embedded FA11y
    // settings editor. All of these go through fortnite_settings_backend.py.

    /** Start editing a settings file downloaded from cloud storage. */
    fun openFortniteSettings(data: ByteArray): FortniteSettingsState =
        parseSettingsState(JSONObject(callSettingsString("open_settings", data)))

    /** Set one setting: [settingId] is "<section>/<key>", [value] is the control's value.
     * The answer holds only the settings whose value changed. */
    fun applyFortniteSetting(settingId: String, value: String): FortniteSettingsDelta =
        parseSettingsDelta(JSONObject(callSettingsString("apply_setting", settingId, value)))

    /** Throw the draft away and start again from the file as it was downloaded. */
    fun discardFortniteSettings(): FortniteSettingsState =
        parseSettingsState(JSONObject(callSettingsString("discard_changes")))

    fun fortniteSettingsState(): FortniteSettingsState =
        parseSettingsState(JSONObject(callSettingsString("state_json")))

    /** The edited file, ready to upload to Epic's cloud storage. */
    fun buildFortniteSettingsFile(): ByteArray =
        callSettings("build_file").toJava(ByteArray::class.java)

    fun hasFortniteSettings(): Boolean = callSettings("has_settings").toBoolean()

    fun closeFortniteSettings() {
        callSettings("close_settings")
    }

    // Epic sign-in, the same flow FA11y uses ------------------------------------------------

    /** Epic's sign-in page, and the page that answers with the authorization code. */
    fun signInStart(): EpicSignInUrls {
        val json = JSONObject(callSignInString("start_urls"))
        return EpicSignInUrls(
            loginUrl = json.text("login"),
            redirectUrl = json.text("redirect")
        )
    }

    /** One finished page: returns what the browser should do next. */
    fun readSignInPage(url: String, text: String, source: String): EpicSignInStep {
        val json = JSONObject(callSignInString("read_page", url, text, source))
        return EpicSignInStep(
            action = json.text("action"),
            code = json.text("code").takeIf { it.isNotBlank() },
            url = json.text("url").takeIf { it.isNotBlank() },
            message = json.text("message").takeIf { it.isNotBlank() }
        )
    }

    fun resetSignIn() {
        callSignIn("reset")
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
