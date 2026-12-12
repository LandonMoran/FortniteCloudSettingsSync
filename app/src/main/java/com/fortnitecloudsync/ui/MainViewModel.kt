package com.fortnitecloudsync.ui

import android.app.Application
import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.fortnitecloudsync.data.AppBackend
import com.fortnitecloudsync.data.AuthRepository
import com.fortnitecloudsync.data.CloudStorageRepository
import com.fortnitecloudsync.data.DownloadSaver
import com.fortnitecloudsync.data.InvitePermission
import com.fortnitecloudsync.data.Joinability
import com.fortnitecloudsync.data.ModeCatalog
import com.fortnitecloudsync.data.ModeSwitch
import com.fortnitecloudsync.data.PartyPrivacy
import com.fortnitecloudsync.data.PartyStatusLine
import com.fortnitecloudsync.data.Session
import com.fortnitecloudsync.data.ShellState
import com.fortnitecloudsync.data.ShellTab
import com.fortnitecloudsync.data.StatusCache
import com.fortnitecloudsync.data.TeamSize
import com.fortnitecloudsync.data.UsualMode
import com.fortnitecloudsync.data.model.CloudFile
import com.fortnitecloudsync.data.model.FortniteSetting
import com.fortnitecloudsync.data.model.SettingsGroup
import com.fortnitecloudsync.data.model.SettingsTab
import com.fortnitecloud.discovery.ModeResult
import com.fortnitecloud.discovery.ModeSearch
import com.fortnitecloud.discovery.UrlConnectionTransport as DiscoveryTransport
import com.fortnitecloudsync.eosparties.AcceptPartyInvite
import com.fortnitecloudsync.eosparties.EosPartyApi
import com.fortnitecloudsync.eosparties.FetchPartyState
import com.fortnitecloudsync.eosparties.InvitePartyMember
import com.fortnitecloudsync.eosparties.PartyException
import com.fortnitecloudsync.eosparties.PartyInvite
import com.fortnitecloudsync.eosparties.PartyJoinRequest
import com.fortnitecloudsync.eosparties.PartyState
import com.fortnitecloudsync.eosparties.RequestToJoinParty
import com.fortnitecloudsync.eosparties.UrlConnectionTransport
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

// The token request is one blocking call, so the app runs it on its own thread and waits
// at most this long. Epic normally answers in under a second.
private const val EXCHANGE_LIMIT_MS = 30_000L

/** How the token request ended: its result, and the steps it reported before it ended. */
private data class ExchangeAnswer(val result: Result<String>?, val steps: List<String>)

/** One member, as the Party tab speaks them. */
data class PartyMemberLine(val name: String, val role: String, val platform: String)

data class AppState(
    val isAuthenticated: Boolean = false,
    val isLoading: Boolean = false,
    /** Why the last sign-in attempt failed, for the sign-in screen to show. */
    val signInError: String? = null,
    val cloudFiles: List<CloudFile> = emptyList(),
    val statusMessages: List<String> = emptyList(),
    val filterRestricted: Boolean = true,
    val selectedFile: CloudFile? = null,
    val settingsLoaded: Boolean = false,
    val settingsTabs: List<SettingsTab> = emptyList(),
    val settingsChanges: List<String> = emptyList(),
    val settingsStatus: String = "",
    val settingsFileName: String = "",

    // The shell: four tabs, and the spoken line each one starts with.
    val shell: ShellState = ShellState(),
    val statusLine: String = "",
    val appVersion: String = "",
    val accountLabel: String = "",
    val cloudStatus: String = "Cloud sync: not checked yet",

    // The Party tab.
    val partyMembers: List<PartyMemberLine> = emptyList(),
    val invites: List<PartyInvite> = emptyList(),
    val joinRequests: List<PartyJoinRequest> = emptyList(),
    val joinability: Joinability? = null,
    val partyLoaded: Boolean = false,
    val partyBusy: Boolean = false,

    // The Mode tab.
    val usualMode: UsualMode = UsualMode(),
    val searchQuery: String = "",
    val searchResults: List<ModeResult> = emptyList(),
    val searchBusy: Boolean = false,

    // The last sentence to speak, and a number so the screen says each one once.
    val notice: String = "",
    val noticeId: Long = 0L
)

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val authRepository = AuthRepository()
    private val cloudRepository = CloudStorageRepository(authRepository)

    private val _state = MutableStateFlow(AppState())
    val state: StateFlow<AppState> = _state.asStateFlow()

    private val timestampFormat = SimpleDateFormat("HH:mm:ss", Locale.getDefault())

    // The settings file exactly as it was downloaded: the editor's draft starts from it,
    // and it is saved as a backup before the first upload.
    private var baseSettingsBytes: ByteArray? = null

    // The token request writes its steps here, in the app's cache folder.
    private val traceFile: File by lazy { File(getApplication<Application>().cacheDir, "epic-token-trace.log") }

    // The last party read, kept so the status line can be rebuilt after a change.
    private var partyState: PartyState = PartyState.NONE
    private var invitePermission: InvitePermission? = null
    private var usual = UsualMode()
    private var noticeSeq = 0L

    init {
        val app = getApplication<Application>()
        usual = StatusCache.usualMode(app)
        _state.value = _state.value.copy(
            usualMode = usual,
            statusLine = PartyStatusLine.noParty(usual),
            appVersion = appVersion(app)
        )
        log("Ready. Please login with your Epic Games account.")
        log("Note: Uploading files will automatically replace any existing files with the same name.")
        log("Note: UUID-named files and some platform files (e.g. Switch) are restricted and filtered out by default.")

        // No browser, no code: if a refresh token is saved, renew silently. The
        // renewal is a network call, so it runs off the main thread.
        _state.value = _state.value.copy(isLoading = true)
        viewModelScope.launch {
            val restored = withContext(Dispatchers.IO) { authRepository.restoreSession() }
            if (restored) {
                _state.value = _state.value.copy(
                    isAuthenticated = true,
                    accountLabel = accountLabel(),
                    isLoading = false
                )
                log("Signed in again without a browser.")
                refreshFilesInternal()
                refreshPartyInternal()
            } else {
                _state.value = _state.value.copy(isLoading = false)
                Session.lastFailureSentence()?.let { sentence ->
                    log(sentence)
                    speak(sentence)
                    // The sign-in screen shows this, so the sentence is not lost there.
                    _state.value = _state.value.copy(signInError = sentence)
                }
            }
        }
    }

    private fun appVersion(app: Application): String = runCatching {
        app.packageManager.getPackageInfo(app.packageName, 0).versionName
    }.getOrNull().orEmpty().ifBlank { "unknown" }

    private fun accountLabel(): String {
        val account = Session.accountId().orEmpty()
        val name = partyState.party?.members
            ?.firstOrNull { it.accountId == account }
            ?.displayName
            .orEmpty()
        return if (name.isNotBlank()) name else "account ending ${account.takeLast(6)}"
    }

    /** Say one sentence once. The screen watches [AppState.noticeId]. */
    private fun speak(sentence: String) {
        noticeSeq += 1
        _state.value = _state.value.copy(notice = sentence, noticeId = noticeSeq)
        log(sentence)
    }

    // The shell ------------------------------------------------------------------

    fun selectTab(tab: ShellTab) {
        _state.value = _state.value.copy(shell = _state.value.shell.open(tab))
        if (tab == ShellTab.PARTY) refreshParty()
    }

    fun chooseMode(modeKey: String) {
        if (ModeCatalog.byKey(modeKey) == null) return
        _state.value = _state.value.copy(shell = _state.value.shell.choose(modeKey))
    }

    fun cancelModeChoice() {
        _state.value = _state.value.copy(shell = _state.value.shell.stopChoosing())
    }

    /** A team size was said: pick it and switch with one call. */
    fun chooseTeam(teamKey: String) {
        val mode = _state.value.shell.choosingMode ?: return
        _state.value = _state.value.copy(shell = _state.value.shell.stopChoosing())
        switchMode(mode.key, teamKey)
    }

    fun switchMode(modeKey: String, teamKey: String?) {
        launchWithLoading {
            val mode = ModeCatalog.byKey(modeKey)
            if (mode == null) {
                speak("Unknown mode. Nothing was sent.")
                return@launchWithLoading
            }
            val report = withContext(Dispatchers.IO) {
                ModeSwitch({ Session.epicToken() }).launch(modeKey, teamKey)
            }
            speak(report.spoken)
            if (!report.ok) return@launchWithLoading
            val team = TeamSize.byKey(teamKey ?: usual.teamKey) ?: TeamSize.SOLO
            usual = UsualMode(modeKey = mode.key, teamKey = team.key, fill = usual.fill)
            afterModeSwitch()
        }
    }

    /** One tap on a search result: switch by its link code. */
    fun switchToResult(result: ModeResult) {
        val team = when (result.teamSize) {
            1 -> "solo"
            2 -> "duo"
            3, 4 -> "squad"
            else -> null
        }
        switchIsland(result.code, team)
    }

    private fun switchIsland(code: String, teamKey: String?) {
        launchWithLoading {
            val report = withContext(Dispatchers.IO) {
                ModeSwitch({ Session.epicToken() }).launchIsland(code, teamKey)
            }
            speak(report.spoken)
            if (!report.ok) return@launchWithLoading
            val named = PartyStatusLine.describe(code)
            val key = named?.first?.let { name ->
                ModeCatalog.modes.firstOrNull { it.name == name }?.key
            }
            if (key != null) {
                val team = named?.second ?: teamKey ?: usual.teamKey
                usual = UsualMode(modeKey = key, teamKey = team, fill = usual.fill)
            }
            afterModeSwitch()
        }
    }

    private suspend fun afterModeSwitch() {
        StatusCache.save(getApplication(), PartyStatusLine.text(partyState, Session.accountId().orEmpty(), usual), usual)
        _state.value = _state.value.copy(
            usualMode = usual,
            statusLine = PartyStatusLine.text(partyState, Session.accountId().orEmpty(), usual)
        )
        refreshPartyInternal()
    }

    /** The widget button and the home screen shortcut land here. */
    fun switchUsualMode() {
        switchMode(usual.modeKey, usual.teamKey)
    }

    fun searchModes(query: String) {
        _state.value = _state.value.copy(searchQuery = query)
        if (query.isBlank()) {
            _state.value = _state.value.copy(searchResults = emptyList(), searchBusy = false)
            return
        }
        val account = Session.accountId() ?: return
        val token = Session.epicToken().orEmpty()
        val local = ModeSearch(DiscoveryTransport(), token, "", account).searchLocal(query)
        _state.value = _state.value.copy(searchResults = local, searchBusy = false)
    }

    /** Ask Epic for live matches, with their player counts. Typing stays offline. */
    fun searchLive() {
        val query = _state.value.searchQuery.trim()
        if (query.isBlank()) return
        val account = Session.accountId() ?: return
        val token = Session.epicToken().orEmpty()
        _state.value = _state.value.copy(searchBusy = true)
        viewModelScope.launch {
            val live = withContext(Dispatchers.IO) {
                runCatching {
                    ModeSearch(DiscoveryTransport(), token, "", account).search(query)
                }.getOrNull()
            }
            if (_state.value.searchQuery.trim() != query) return@launch
            if (live == null) {
                _state.value = _state.value.copy(searchBusy = false)
                speak("Live search is not available. Showing your modes.")
            } else {
                _state.value = _state.value.copy(searchResults = live, searchBusy = false)
            }
        }
    }

    // The Party tab ---------------------------------------------------------------

    fun refreshParty() {
        launchWithLoading { refreshPartyInternal() }
    }

    private fun partyApi(): EosPartyApi? {
        val account = Session.accountId() ?: return null
        val token = Session.partyToken()
        if (token == null) {
            speak(Session.lastFailureSentence() ?: "Please sign in again.")
            return null
        }
        return EosPartyApi(UrlConnectionTransport(), { token }, account)
    }

    private suspend fun refreshPartyInternal() {
        val account = Session.accountId() ?: return
        _state.value = _state.value.copy(partyBusy = true)
        try {
            val api = partyApi()
            if (api == null) {
                _state.value = _state.value.copy(partyBusy = false)
                return
            }
            val state = withContext(Dispatchers.IO) { FetchPartyState(api).state() }
            partyState = state
            val privacy = withContext(Dispatchers.IO) {
                runCatching {
                    PartyPrivacy({ Session.epicToken() }, { account }).read().getOrNull()
                }.getOrNull()
            }
            invitePermission = privacy?.invitePermission
            val line = PartyStatusLine.text(state, account, usual)
            StatusCache.save(getApplication(), line, usual)
            val leader = state.party?.leaderId.orEmpty()
            val members = state.party?.members.orEmpty().map { member ->
                PartyMemberLine(
                    name = member.displayName.ifBlank { "Player " + member.accountId.takeLast(4) },
                    role = if (member.accountId == leader) "leader" else "member",
                    platform = PartyStatusLine.platform(member)
                )
            }
            _state.value = _state.value.copy(
                partyBusy = false,
                partyLoaded = true,
                statusLine = line,
                partyMembers = members,
                invites = state.invites,
                joinRequests = state.joinRequests,
                joinability = privacy?.joinability,
                accountLabel = accountLabel()
            )
        } catch (e: PartyException) {
            _state.value = _state.value.copy(partyBusy = false)
            speak(e.speakable)
        } catch (e: Exception) {
            _state.value = _state.value.copy(partyBusy = false)
            speak("I could not read your party. Check your connection.")
        }
    }

    fun acceptInvite(invite: PartyInvite) {
        launchWithLoading {
            val api = partyApi() ?: return@launchWithLoading
            try {
                withContext(Dispatchers.IO) { AcceptPartyInvite(api).accept(invite) }
                speak("You joined the party.")
                refreshPartyInternal()
            } catch (e: PartyException) {
                speak(e.speakable)
            } catch (e: Exception) {
                speak("I could not join the party. Check your connection.")
            }
        }
    }

    fun declineInvite(invite: PartyInvite) {
        launchWithLoading {
            val api = partyApi() ?: return@launchWithLoading
            try {
                withContext(Dispatchers.IO) { InvitePartyMember(api).decline(invite.inviterId) }
                speak("Invite declined.")
                refreshPartyInternal()
            } catch (e: PartyException) {
                speak(e.speakable)
            } catch (e: Exception) {
                speak("I could not decline the invite. Check your connection.")
            }
        }
    }

    fun acceptJoinRequest(request: PartyJoinRequest) {
        launchWithLoading {
            val api = partyApi() ?: return@launchWithLoading
            try {
                withContext(Dispatchers.IO) { InvitePartyMember(api).acceptJoinRequest(request.requesterId) }
                val name = request.requesterName.ifBlank { "The player" }
                speak("$name can now join the party.")
                refreshPartyInternal()
            } catch (e: PartyException) {
                speak(e.speakable)
            } catch (e: Exception) {
                speak("I could not accept the request. Check your connection.")
            }
        }
    }

    fun declineJoinRequest(request: PartyJoinRequest) {
        launchWithLoading {
            val api = partyApi() ?: return@launchWithLoading
            try {
                withContext(Dispatchers.IO) { RequestToJoinParty(api).decline(request.requesterId) }
                speak("Request declined.")
                refreshPartyInternal()
            } catch (e: PartyException) {
                speak(e.speakable)
            } catch (e: Exception) {
                speak("I could not decline the request. Check your connection.")
            }
        }
    }

    /** Open or invite only. The write is read back before the app says it worked. */
    fun setJoinability(open: Boolean) {
        launchWithLoading {
            val account = Session.accountId() ?: return@launchWithLoading
            val target = if (open) Joinability.OPEN else Joinability.INVITE_ONLY
            val invite = invitePermission ?: InvitePermission.ANY_MEMBER
            val report = withContext(Dispatchers.IO) {
                PartyPrivacy({ Session.epicToken() }, { account }).set(target, invite)
            }
            speak(report.spoken)
            refreshPartyInternal()
        }
    }

    fun getAuthorizationUrl(): String = authRepository.getAuthorizationUrl()

    fun authenticate(input: String) {
        _state.value = _state.value.copy(signInError = null)
        launchWithLoading {
            val code = try {
                authRepository.extractCode(input)
            } catch (e: Exception) {
                log("❌ Authentication backend error: ${e.message ?: "unknown error"}")
                log("The app settings reader failed to start. Try reinstalling the app.")
                return@launchWithLoading
            }
            if (code.isNullOrBlank()) {
                log("❌ No authorization code found in input.")
                log("Please paste the FULL URL, JSON response, or the code itself.")
                return@launchWithLoading
            }

            log("🔑 Authorization code extracted: ${code.take(6)}...${code.takeLast(4)} " +
                "(${code.length} characters)")
            log("🔄 Authenticating with Epic Games...")

            // The exchange is one blocking call, and a coroutine timeout cannot stop a
            // blocked call. Give it its own thread and a hard limit, so the screen always
            // gets an answer instead of waiting on a request that never returns.
            val startedAt = System.currentTimeMillis()
            val exchange = withContext(Dispatchers.IO) { exchangeOnOwnThread(code) }
            val seconds = "%.1f".format((System.currentTimeMillis() - startedAt) / 1000.0)

            // The request writes each step to a file, so a request that stops says where.
            exchange.steps.forEach { step -> log("Epic step: $step") }

            val result = exchange.result
            if (result == null) {
                val stoppedAt = exchange.steps.lastOrNull()
                log("❌ Epic did not answer in ${EXCHANGE_LIMIT_MS / 1000} seconds.")
                if (stoppedAt != null) log("The request stopped at: $stoppedAt")
                log("Check your connection, then sign in again to get a fresh code.")
                _state.value = _state.value.copy(
                    signInError = if (stoppedAt == null) {
                        "Epic did not answer. Check your connection, then try again."
                    } else {
                        "Epic did not answer. It stopped at: $stoppedAt"
                    }
                )
                return@launchWithLoading
            }

            log("Epic answered in $seconds s")

            result
                .onSuccess { message ->
                    log(message)
                    _state.value = _state.value.copy(
                        isAuthenticated = true,
                        accountLabel = accountLabel()
                    )
                    refreshFilesInternal()
                    refreshPartyInternal()
                }
                .onFailure { e ->
                    log("❌ Authentication failed: ${e.message}")
                    log("⚠️ Epic codes are single-use and expire in about 5 minutes.")
                    log("Sign in again to get a fresh code, and try again right away.")
                    _state.value = _state.value.copy(
                        signInError = "Epic did not accept the code: ${e.message}"
                    )
                }
        }
    }

    /** Runs the blocking token request on its own thread, and waits at most [EXCHANGE_LIMIT_MS].
     * The request writes its steps to a file, which this reads while the request runs; a
     * second call into the request would block too. A null result means it did not answer in
     * time. */
    private fun exchangeOnOwnThread(code: String): ExchangeAnswer {
        val answer = AtomicReference<Result<String>?>(null)
        val done = CountDownLatch(1)
        runCatching { AppBackend.setSignInTracePath(traceFile.absolutePath) }
        val worker = Thread({
            try {
                answer.set(authRepository.exchangeCodeNow(code))
            } finally {
                done.countDown()
            }
        }, "epic-token")
        worker.isDaemon = true
        worker.start()

        val steps = ArrayList<String>()
        val deadline = System.currentTimeMillis() + EXCHANGE_LIMIT_MS
        while (true) {
            val finished = done.await(1000, TimeUnit.MILLISECONDS)
            for (step in readTraceSteps()) {
                if (step !in steps) steps.add(step)
            }
            if (finished) return ExchangeAnswer(answer.get(), steps)
            if (System.currentTimeMillis() >= deadline) return ExchangeAnswer(null, steps)
        }
    }

    /** The steps the token request has written so far. No file yet means no steps yet. */
    private fun readTraceSteps(): List<String> {
        val lines = runCatching { traceFile.readLines() }.getOrNull() ?: return emptyList()
        return lines.mapNotNull { line -> line.trim().takeIf { it.isNotEmpty() } }
    }

    /** The sign-in screen shows [AppState.signInError]; clear it when it starts over. */
    fun clearSignInError() {
        if (_state.value.signInError != null) {
            _state.value = _state.value.copy(signInError = null)
        }
    }

    fun logout() {
        // Reset the UI first so the user always lands back on the login screen —
        // the transition must never depend on the backend call below.
        closeSettingsEditor()
        val version = _state.value.appVersion
        _state.value = AppState(
            appVersion = version,
            usualMode = usual,
            statusLine = PartyStatusLine.noParty(usual)
        )
        // Guard the backend session-clear. Every other call into the backend is wrapped
        // in error handling; logout was the lone exception, so any throwable from
        // clearSession() propagated uncaught on the main thread and crashed the entire
        // app. The session is already gone from the UI's perspective, so a cleanup
        // failure is non-fatal.
        runCatching { authRepository.clearSession() }
            .onFailure { e -> log("⚠️ Backend logout cleanup failed: ${e.message}") }
        log("Logged out. Please login again.")
    }

    private fun launchWithLoading(block: suspend () -> Unit) {
        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true)
            try {
                block()
            } finally {
                _state.value = _state.value.copy(isLoading = false)
            }
        }
    }

    fun refreshFiles() {
        launchWithLoading { refreshFilesInternal() }
    }

    private suspend fun refreshFilesInternal() {
        if (!authRepository.isAuthenticated) {
            log("Please authenticate first.")
            return
        }
        log("🔄 Fetching cloud storage file list...")
        cloudRepository.listFiles(_state.value.filterRestricted)
            .onSuccess { (files, filteredCount) ->
                val msg = if (filteredCount > 0) {
                    "Found ${files.size} files in cloud storage (filtered $filteredCount restricted files)"
                } else {
                    "Found ${files.size} files in cloud storage"
                }
                log(msg)
                _state.value = _state.value.copy(
                    cloudFiles = files,
                    cloudStatus = "Cloud sync: ${files.size} files, checked at " +
                        timestampFormat.format(Date())
                )
            }
            .onFailure { e ->
                log("Failed to list files: ${e.message}")
            }
    }

    fun toggleFilter(enabled: Boolean) {
        _state.value = _state.value.copy(filterRestricted = enabled)
        log("${if (enabled) "Hiding" else "Showing"} restricted files.")
        refreshFiles()
    }

    fun selectFile(file: CloudFile?) {
        _state.value = _state.value.copy(selectedFile = file)
    }

    fun downloadFile(context: Context, file: CloudFile) {
        log("⬇️ Downloading ${file.uniqueFilename}...")
        launchWithLoading {
            cloudRepository.downloadFile(file.uniqueFilename)
                .onSuccess { bytes ->
                    saveBytes(context, file.uniqueFilename, bytes)
                        .onSuccess { location ->
                            log("Downloaded ${file.uniqueFilename} (${cloudRepository.formatSize(bytes.size.toLong())})")
                            log("Saved to: $location")
                        }
                        .onFailure { e -> log("Failed to save file: ${e.message}") }
                }
                .onFailure { e -> log("Download failed: ${e.message}") }
        }
    }

    fun downloadAllFiles(context: Context) {
        val files = _state.value.cloudFiles
        if (files.isEmpty()) {
            log("No files available to download")
            return
        }
        log("⬇️ Starting download of all ${files.size} files...")
        launchWithLoading {
            var successful = 0
            var failed = 0
            files.forEach { file ->
                log("Downloading (${successful + failed + 1}/${files.size}): ${file.uniqueFilename}")
                cloudRepository.downloadFile(file.uniqueFilename)
                    .onSuccess { bytes ->
                        saveBytes(context, file.uniqueFilename, bytes)
                            .onSuccess { successful++ }
                            .onFailure { e ->
                                log("Failed to save ${file.uniqueFilename}: ${e.message}")
                                failed++
                            }
                    }
                    .onFailure { e ->
                        log("Failed to download ${file.uniqueFilename}: ${e.message}")
                        failed++
                    }
            }
            log("Download complete: $successful/${files.size} succeeded, $failed failed")
            if (successful > 0) log("Files saved to: Downloads/FortniteCloudSync")
        }
    }

    // Saves to the public Downloads/FortniteCloudSync folder; if that fails
    // (e.g. older Android without storage permission), falls back to the
    // app-private folder so a download is never lost.
    private fun saveBytes(context: Context, filename: String, bytes: ByteArray): Result<String> =
        DownloadSaver.save(context, filename, bytes).recoverCatching { error ->
            val dir = context.getExternalFilesDir(null) ?: context.filesDir
            File(dir, filename).writeBytes(bytes)
            log("⚠️ Saved to app folder (couldn't reach Downloads: ${error.message})")
            File(dir, filename).absolutePath
        }

    fun uploadFiles(context: Context, uris: List<Uri>) {
        if (uris.isEmpty()) return
        log("⬆️ Starting upload of ${uris.size} file(s)...")
        launchWithLoading {
            var successful = 0
            var failed = 0
            uris.forEachIndexed { index, uri ->
                val filename = getFilenameFromUri(context, uri)
                if (filename == null) {
                    log("Could not determine filename for URI: $uri")
                    failed++
                    return@forEachIndexed
                }
                if (!cloudRepository.isFileAllowed(filename)) {
                    log("Skipping restricted file: $filename")
                    failed++
                    return@forEachIndexed
                }
                log("Uploading (${index + 1}/${uris.size}): $filename")
                val bytes = try {
                    context.contentResolver.openInputStream(uri)?.readBytes()
                } catch (e: Exception) {
                    null
                }
                if (bytes == null) {
                    log("Failed to read: $filename")
                    failed++
                    return@forEachIndexed
                }
                cloudRepository.uploadFile(filename, bytes)
                    .onSuccess { message ->
                        log(message)
                        successful++
                    }
                    .onFailure { e ->
                        log("Upload failed for $filename: ${e.message}")
                        failed++
                    }
            }
            log("Upload complete: $successful/${uris.size} succeeded, $failed failed")
            refreshFilesInternal()
        }
    }

    fun deleteFile(file: CloudFile) {
        log("🗑️ Deleting ${file.uniqueFilename}...")
        launchWithLoading {
            cloudRepository.deleteFile(file.uniqueFilename)
                .onSuccess { message ->
                    log(message)
                    _state.value = _state.value.copy(selectedFile = null)
                    refreshFilesInternal()
                }
                .onFailure { e -> log("Delete failed: ${e.message}") }
        }
    }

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
                log("Please authenticate first.")
                return@launchWithLoading
            }
            val settingsFiles = _state.value.cloudFiles
                .filter { isSettingsFile(it.uniqueFilename) && cloudRepository.isFileAllowed(it.uniqueFilename) }
            val file = when {
                fileName != null -> settingsFiles.firstOrNull {
                    it.uniqueFilename.equals(fileName, ignoreCase = true)
                }
                else -> settingsFiles.firstOrNull {
                    it.uniqueFilename.equals(SETTINGS_FILE_NAME, ignoreCase = true)
                } ?: settingsFiles.firstOrNull()
            }
            if (file == null) {
                log("❌ No $SETTINGS_FILE_NAME in your cloud storage yet. Open Fortnite once, then refresh.")
                return@launchWithLoading
            }
            log("🔄 Downloading ${file.uniqueFilename} to edit...")
            val download = cloudRepository.downloadFile(file.uniqueFilename)
            val bytes = download.getOrNull()
            if (bytes == null) {
                log("❌ Could not download ${file.uniqueFilename}: ${download.exceptionOrNull()?.message}")
                return@launchWithLoading
            }
            val size = cloudRepository.formatSize(bytes.size.toLong())
            val result = try {
                withContext(Dispatchers.IO) { AppBackend.openFortniteSettings(bytes) }
            } catch (e: Exception) {
                log("❌ Settings backend error: ${e.message ?: "unknown error"}")
                return@launchWithLoading
            }
            if (!result.ok) {
                log("❌ ${file.uniqueFilename} ($size): ${result.error}")
                return@launchWithLoading
            }
            baseSettingsBytes = bytes
            val count = result.tabs.sumOf { tab -> tab.groups.sumOf { it.settings.size } }
            log("✅ Loaded your Fortnite settings from ${file.uniqueFilename}: $count settings in ${result.tabs.size} tabs.")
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
                log("❌ Could not change that setting: ${e.message ?: "unknown error"}")
                return@launchWithLoading
            }
            if (!delta.ok) {
                log("❌ ${delta.error}")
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
                log("⚠️ Settings change took ${delta.ms} ms")
            }
        }
    }

    fun discardSettings() {
        launchWithLoading {
            val result = try {
                withContext(Dispatchers.IO) { AppBackend.discardFortniteSettings() }
            } catch (e: Exception) {
                log("❌ Could not discard your changes: ${e.message ?: "unknown error"}")
                return@launchWithLoading
            }
            if (!result.ok) {
                log("❌ ${result.error}")
                return@launchWithLoading
            }
            _state.value = _state.value.copy(
                settingsTabs = result.tabs,
                settingsChanges = result.changes,
                settingsStatus = result.status
            )
            log("↩️ Discarded your changes.")
        }
    }

    fun closeSettingsEditor() {
        if (_state.value.settingsLoaded) {
            runCatching { AppBackend.closeFortniteSettings() }
                .onFailure { e -> log("⚠️ Could not close the settings editor: ${e.message}") }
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
        log("⬆️ Saving your Fortnite settings. Fortnite must be closed, or it uploads its own settings over yours.")
        launchWithLoading {
            val base = baseSettingsBytes
            if (base != null) {
                val backupName = _state.value.settingsFileName.ifBlank { SETTINGS_FILE_NAME } + ".bak"
                DownloadSaver.save(context, backupName, base)
                    .onSuccess { log("Backup of your previous settings: $it") }
                    .onFailure { e -> log("⚠️ Could not write the backup: ${e.message}") }
            }
            val bytes = try {
                withContext(Dispatchers.IO) { AppBackend.buildFortniteSettingsFile() }
            } catch (e: Exception) {
                log("❌ Could not build the settings file: ${e.message ?: "unknown error"}")
                return@launchWithLoading
            }
            val upload = cloudRepository.uploadFile(_state.value.settingsFileName.ifBlank { SETTINGS_FILE_NAME }, bytes)
            if (upload.isFailure) {
                log("❌ Save failed: ${upload.exceptionOrNull()?.message}")
                return@launchWithLoading
            }
            log("✅ Saved to your Epic account. Fortnite uses these settings the next time it starts.")
            closeSettingsEditor()
            refreshFilesInternal()
        }
    }

    fun formatFileSize(bytes: Long): String = cloudRepository.formatSize(bytes)

    fun formatDate(dateStr: String?): String {
        if (dateStr.isNullOrBlank()) return "Unknown"
        val formats = listOf(
            "yyyy-MM-dd'T'HH:mm:ss.SSSSSS'Z'",
            "yyyy-MM-dd'T'HH:mm:ss.SSSSSS",
            "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'",
            "yyyy-MM-dd'T'HH:mm:ss.SSS",
            "yyyy-MM-dd'T'HH:mm:ss'Z'",
            "yyyy-MM-dd'T'HH:mm:ss"
        )
        val output = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())
        for (fmt in formats) {
            try {
                val parser = SimpleDateFormat(fmt, Locale.US)
                val pos = ParsePosition(0)
                val parsed = parser.parse(dateStr, pos)
                if (parsed != null && pos.index == dateStr.length) {
                    return output.format(parsed)
                }
            } catch (_: Exception) {
            }
        }
        return dateStr
    }

    // Public hook so UI (e.g. the in-app WebView login) can record progress in
    // the same status log the user can read and copy.
    fun appendLog(message: String) = log(message)

    private fun log(message: String) {
        val ts = timestampFormat.format(Date())
        val entry = "[$ts] $message"
        val current = _state.value.statusMessages.toMutableList()
        current.add(entry)
        if (current.size > 200) current.removeAt(0)
        _state.value = _state.value.copy(statusMessages = current)
    }

    private fun getFilenameFromUri(context: Context, uri: Uri): String? {
        context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
            if (cursor.moveToFirst()) {
                val idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                if (idx >= 0) {
                    val name = cursor.getString(idx)
                    if (!name.isNullOrBlank()) return name
                }
            }
        }
        val segment = uri.lastPathSegment
        if (!segment.isNullOrBlank()) return segment
        return null
    }

    companion object {
        const val SETTINGS_FILE_NAME = "ClientSettings.Sav"

        /** A settings file the editor can open: ClientSettings*.Sav, except the Switch one. */
        fun isSettingsFile(name: String): Boolean =
            name.startsWith("ClientSettings", ignoreCase = true) &&
                name.endsWith(".Sav", ignoreCase = true) &&
                !name.equals("ClientSettingsSwitch.Sav", ignoreCase = true)
    }
}
