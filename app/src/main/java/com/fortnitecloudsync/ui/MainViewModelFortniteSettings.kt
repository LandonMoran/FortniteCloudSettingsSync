package com.fortnitecloudsync.ui

import android.app.Application
import android.content.Context
import android.net.Uri
import android.os.VibrationEffect
import android.os.Vibrator
import android.provider.OpenableColumns
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.fortnitecloudsync.data.AppBackend
import com.fortnitecloudsync.data.AppSettings
import com.fortnitecloudsync.data.AppSettingsStore
import com.fortnitecloudsync.data.AuthRepository
import com.fortnitecloudsync.data.CloudStorageRepository
import com.fortnitecloudsync.data.DownloadSaver
import com.fortnitecloudsync.data.InvitePermission
import com.fortnitecloudsync.data.Joinability
import com.fortnitecloudsync.data.ModeCatalog
import com.fortnitecloudsync.data.GameMode
import com.fortnitecloudsync.data.ModeSwitch
import com.fortnitecloudsync.data.PartyChanges
import com.fortnitecloudsync.data.PartyPrivacy
import com.fortnitecloudsync.data.PartyStatusLine
import com.fortnitecloudsync.data.ResultDetail
import com.fortnitecloudsync.data.SharedPreferencesAppSettingsStore
import com.fortnitecloudsync.data.Session
import com.fortnitecloudsync.data.ShellState
import com.fortnitecloudsync.data.ShellTab
import com.fortnitecloudsync.data.StatusCache
import com.fortnitecloudsync.data.TeamSize
import com.fortnitecloudsync.data.UsualMode
import com.fortnitecloudsync.data.Wording
import com.fortnitecloudsync.data.model.CloudFile
import com.fortnitecloudsync.data.token.SessionKeeper
import com.fortnitecloudsync.data.token.SignInProof
import com.fortnitecloudsync.data.model.FortniteSetting
import com.fortnitecloudsync.data.model.SettingsGroup
import com.fortnitecloudsync.data.model.SettingsTab
import com.fortnitecloud.discovery.ModeResult
import com.fortnitecloud.discovery.ModeSearch
import com.fortnitecloud.discovery.UrlConnectionTransport as DiscoveryTransport
import com.fortnitecloudsync.eosparties.AcceptPartyInvite
import com.fortnitecloudsync.eosparties.EosPartyApi
import com.fortnitecloudsync.eosparties.FetchPartyState
import com.fortnitecloudsync.eosparties.Friend
import com.fortnitecloudsync.eosparties.Friends
import com.fortnitecloudsync.eosparties.InvitePartyMember
import com.fortnitecloudsync.eosparties.KickPartyMember
import com.fortnitecloudsync.eosparties.PartyException
import com.fortnitecloudsync.eosparties.PartyInvite
import com.fortnitecloudsync.eosparties.PartyJoinRequest
import com.fortnitecloudsync.eosparties.PartyState
import com.fortnitecloudsync.eosparties.PromotePartyMember
import com.fortnitecloudsync.eosparties.RequestToJoinParty
import com.fortnitecloudsync.eosparties.UrlConnectionTransport
import com.fortnitecloudsync.partysocial.ChatApi
import com.fortnitecloudsync.partysocial.ChatException
import com.fortnitecloudsync.partysocial.ChatKey
import com.fortnitecloudsync.partysocial.ChatKeyStore
import com.fortnitecloudsync.partysocial.ChatMessage
import com.fortnitecloudsync.partysocial.EpicChat
import com.fortnitecloudsync.partysocial.Whisper
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.text.ParsePosition
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicReference

/** The Fortnite settings file: open the editor, change one setting, save it. */
abstract class MainViewModelFortniteSettings(application: Application) : MainViewModelFiles(application) {

    // Fortnite's own settings, edited outside the game -----------------------------------------

    /** Download one of the account's settings files and open the editor on it.
     *
     * An account can have more than one settings file. `ClientSettings.Sav` is shared by
     * all platforms; a console keeps its own as well, such as `ClientSettingsXSX.Sav` on an
     * Xbox. [fileName] picks the one to edit. Without it the shared file is used, or the
     * only settings file the account has. The edit goes back to the same file it came from. */
    fun openSettingsEditor(fileName: String? = null) {
        launchWithLoading {
            if (!authRepository.isAuthenticated) {
                log("Not signed in to Epic. Sign in to Epic, then open the editor again.")
                return@launchWithLoading
            }
            val settingsFiles = _state.value.cloudFiles
                .filter { isSettingsFileName(it.uniqueFilename) && cloudRepository.isFileAllowed(it.uniqueFilename) }
            val file = when {
                fileName != null -> settingsFiles.firstOrNull {
                    it.uniqueFilename.equals(fileName, ignoreCase = true)
                }
                else -> settingsFiles.firstOrNull {
                    it.uniqueFilename.equals(SETTINGS_FILE_NAME_VALUE, ignoreCase = true)
                } ?: settingsFiles.firstOrNull()
            }
            if (file == null) {
                log("No $SETTINGS_FILE_NAME_VALUE in your Epic cloud storage yet. Open Fortnite once, then open the editor again.")
                return@launchWithLoading
            }
            log("Downloading ${file.uniqueFilename} to edit.")
            val download = cloudRepository.downloadFile(file.uniqueFilename)
            val bytes = download.getOrNull()
            if (bytes == null) {
                log("${file.uniqueFilename} could not be downloaded: ${download.exceptionOrNull()?.message}")
                return@launchWithLoading
            }
            val size = cloudRepository.formatSize(bytes.size.toLong())
            val result = try {
                withContext(Dispatchers.IO) { AppBackend.openFortniteSettings(bytes) }
            } catch (e: Exception) {
                log("The settings editor could not open the file: ${e.message ?: "unknown error"}")
                return@launchWithLoading
            }
            if (!result.ok) {
                log("${file.uniqueFilename} ($size) could not be read: ${result.error}")
                return@launchWithLoading
            }
            baseSettingsBytes = bytes
            val count = result.tabs.sumOf { tab -> tab.groups.sumOf { it.settings.size } }
            log("Your Fortnite settings are ready from ${file.uniqueFilename}: $count settings in ${result.tabs.size} tabs.")
            _state.value = _state.value.copy(
                settingsLoaded = true,
                settingsTabs = result.tabs,
                settingsChanges = result.changes,
                settingsStatus = result.status,
                settingsFileName = file.uniqueFilename
            )
        }
    }

    /** Change one setting in the draft. Nothing is uploaded until saveSettings(). */
    fun applySetting(settingId: String, value: String) {
        launchWithLoading {
            val delta = try {
                withContext(Dispatchers.IO) { AppBackend.applyFortniteSetting(settingId, value) }
            } catch (e: Exception) {
                log("That setting did not change: ${e.message ?: "unknown error"}")
                return@launchWithLoading
            }
            if (!delta.ok) {
                log(delta.error ?: "That setting did not change. Choose the value again.")
                return@launchWithLoading
            }
            // The backend sends back only the settings that changed, so replace those rows
            // and leave the rest of the list (and the screen) alone.
            val changedLabels = delta.changes.toSet()
            val updates = LinkedHashMap<String, FortniteSetting>()
            delta.tabs.forEach { tab ->
                tab.groups.forEach { group ->
                    group.settings.forEach { setting ->
                        updates[setting.id] = setting.copy(changed = setting.label in changedLabels)
                    }
                }
            }
            val tabs = if (updates.isEmpty()) {
                _state.value.settingsTabs
            } else {
                _state.value.settingsTabs.map { tab ->
                    SettingsTab(
                        name = tab.name,
                        groups = tab.groups.map { group ->
                            SettingsGroup(
                                heading = group.heading,
                                settings = group.settings.map { setting ->
                                    updates[setting.id] ?: setting
                                }
                            )
                        }
                    )
                }
            }
            _state.value = _state.value.copy(
                settingsTabs = tabs,
                settingsChanges = delta.changes,
                settingsStatus = delta.status
            )
            if (delta.ms > 120.0) {
                log("The settings change took ${delta.ms} milliseconds.")
            }
        }
    }

    fun discardSettings() {
        launchWithLoading {
            val result = try {
                withContext(Dispatchers.IO) { AppBackend.discardFortniteSettings() }
            } catch (e: Exception) {
                log("Your changes were not discarded: ${e.message ?: "unknown error"}")
                return@launchWithLoading
            }
            if (!result.ok) {
                log(result.error ?: "Your changes were not discarded. Try again.")
                return@launchWithLoading
            }
            _state.value = _state.value.copy(
                settingsTabs = result.tabs,
                settingsChanges = result.changes,
                settingsStatus = result.status
            )
            log("Your changes are discarded. The file is as you downloaded it.")
        }
    }

    fun closeSettingsEditor() {
        if (_state.value.settingsLoaded) {
            runCatching { AppBackend.closeFortniteSettings() }
                .onFailure { e -> log("The settings editor did not close cleanly: ${e.message}") }
        }
        baseSettingsBytes = null
        _state.value = _state.value.copy(
            settingsLoaded = false,
            settingsTabs = emptyList(),
            settingsChanges = emptyList(),
            settingsStatus = "",
            settingsFileName = ""
        )
    }

    /** Write the edited file to Epic's cloud storage, after keeping a backup of the old one. */
    fun saveSettings(context: Context) {
        if (_state.value.settingsChanges.isEmpty()) {
            log("No changes to save.")
            return
        }
        log("Saving your Fortnite settings now. Close Fortnite first, or it uploads its own settings over yours.")
        launchWithLoading {
            val base = baseSettingsBytes
            if (base != null) {
                val backupName = _state.value.settingsFileName.ifBlank { SETTINGS_FILE_NAME_VALUE } + ".bak"
                DownloadSaver.save(context, backupName, base)
                    .onSuccess { log("Your previous settings are backed up at: $it") }
                    .onFailure { e -> log("The backup was not written: ${e.message}") }
            }
            val bytes = try {
                withContext(Dispatchers.IO) { AppBackend.buildFortniteSettingsFile() }
            } catch (e: Exception) {
                log("The settings file was not built: ${e.message ?: "unknown error"}")
                return@launchWithLoading
            }
            val upload = cloudRepository.uploadFile(_state.value.settingsFileName.ifBlank { SETTINGS_FILE_NAME_VALUE }, bytes)
            if (upload.isFailure) {
                log("The save failed: ${upload.exceptionOrNull()?.message}. Check your connection, then save again.")
                return@launchWithLoading
            }
            log("Saved to your Epic account. Fortnite uses these settings the next time it starts.")
            closeSettingsEditor()
            refreshFilesInternal()
        }
    }
}
