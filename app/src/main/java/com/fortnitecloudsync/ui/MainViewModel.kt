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
import com.fortnitecloudsync.data.CloudSentences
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
import com.fortnitecloudsync.data.SignInGate
import com.fortnitecloudsync.data.StatusCache
import com.fortnitecloudsync.data.TeamSize
import com.fortnitecloudsync.data.UsualMode
import com.fortnitecloudsync.data.Wording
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

// The token request is one blocking call, so the app runs it on its own thread and waits
// at most this long. Epic normally answers in under a second.
private const val EXCHANGE_LIMIT_MS = 30_000L

/** How the token request ended: its result, and the steps it reported before it ended. */
private data class ExchangeAnswer(val result: Result<String>?, val steps: List<String>)

/** One member, as the Party tab speaks them. */
data class PartyMemberLine(
    val accountId: String,
    val name: String,
    val role: String,
    val platform: String
)

/** The two groups at the top of the Settings tab. */
enum class SettingsPane { CHOICE, FORTNITE, APP }

/** A switch he asked for, held until he confirms it. */
data class PendingSwitch(val modeKey: String, val teamKey: String, val spoken: String)

/** Where a chat goes: the party, or one friend. */
data class ChatTarget(val title: String, val conversationId: String?, val friendId: String?)

/** One line of a chat, with the name TalkBack says. */
data class ChatLine(val id: String, val sender: String, val text: String, val mine: Boolean)

/** The chat key, kept in the app's own files so it survives a launch. */
private class FileChatKeyStore(context: Context) : ChatKeyStore {
    private val file = File(context.filesDir, "chat-key.json")
    override fun read(): String? = runCatching { file.readText() }.getOrNull()
    override fun write(json: String) {
        runCatching { file.writeText(json) }
    }
}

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
    val selfAccountId: String = "",
    val partyId: String = "",
    val isLeader: Boolean = false,
    val chatConversationId: String = "",

    // Inviting a friend, and the chat inside the Party tab.
    val friendQuery: String = "",
    val friends: List<Friend> = emptyList(),
    val friendsBusy: Boolean = false,
    val chatTarget: ChatTarget? = null,
    val chatTitle: String = "",
    val chatMessages: List<ChatLine> = emptyList(),
    val chatText: String = "",
    val chatBusy: Boolean = false,
    val chatUnread: Int = 0,

    // App settings, and a switch that waits for his yes.
    val appSettings: AppSettings = AppSettings.DEFAULT,
    val settingsPane: SettingsPane = SettingsPane.CHOICE,
    val pendingSwitch: PendingSwitch? = null,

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
    private val settingsStore: AppSettingsStore = SharedPreferencesAppSettingsStore(application)
    private var settings = AppSettings.DEFAULT
    private var lastMembers: Map<String, String> = emptyMap()
    private val chatStore: FileChatKeyStore = FileChatKeyStore(application)
    private var chatApi: ChatApi? = null
    private var chatKeys: ChatKey? = null
    private var chat: EpicChat? = null
    private var partyReadOnce = false

    init {
        val app = getApplication<Application>()
        usual = StatusCache.usualMode(app)
        settings = settingsStore.read()
        _state.value = _state.value.copy(
            usualMode = usual,
            statusLine = PartyStatusLine.noParty(usual, settings.wording),
            appVersion = appVersion(app),
            appSettings = settings
        )
        log(CloudSentences.READY)
        log(CloudSentences.NOTE_REPLACE)
        log(CloudSentences.NOTE_FILTERED)

        // No browser, no code: if a refresh token is saved, renew silently and prove the
        // session with Epic's verify call. The signed-in screens open only when both worked,
        // as in Python, where the cloud buttons are enabled only after Epic proved the token.
        // A first run has nothing saved, so it says nothing about a sign-in that ended.
        _state.value = _state.value.copy(isLoading = true)
        viewModelScope.launch {
            val hadSignIn = withContext(Dispatchers.IO) { Session.hasSignIn() }
            val restored = hadSignIn &&
                withContext(Dispatchers.IO) { authRepository.restoreSession() }
            val proved = SignInGate.proved(
                restored = restored,
                verified = restored && withContext(Dispatchers.IO) { authRepository.verifyToken() }
            )
            if (proved) {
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
                if (restored) {
                    // A token came back but Epic did not confirm it. The saved tokens stay,
                    // and the next launch tries again, but this one must not look signed in.
                    log("Epic did not confirm your saved sign-in.")
                }
                SignInGate.failureSentence(hadSignIn, Session.lastFailureSentence())
                    ?.let { sentence ->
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
        val mode = ModeCatalog.byKey(modeKey)
        if (mode == null) {
            speak("Unknown mode. Nothing was sent.")
            return
        }
        if (settings.askBeforeSwitch) {
            val team = TeamSize.byKey(teamKey ?: usual.teamKey) ?: TeamSize.SOLO
            _state.value = _state.value.copy(
                pendingSwitch = PendingSwitch(mode.key, team.key, "${mode.name}, ${team.key}")
            )
            speak("Switch to ${mode.name}, ${team.key}?")
            return
        }
        launchSwitch(mode, teamKey)
    }

    /** He said yes to the switch question. */
    fun confirmSwitch() {
        val pending = _state.value.pendingSwitch ?: return
        _state.value = _state.value.copy(pendingSwitch = null)
        val mode = ModeCatalog.byKey(pending.modeKey) ?: return
        launchSwitch(mode, pending.teamKey)
    }

    /** He said no. Nothing is sent. */
    fun cancelSwitch() {
        if (_state.value.pendingSwitch == null) return
        _state.value = _state.value.copy(pendingSwitch = null)
        speak("No switch made.")
    }

    private fun launchSwitch(mode: GameMode, teamKey: String?) {
        launchWithLoading {
            val report = withContext(Dispatchers.IO) {
                ModeSwitch({ Session.epicToken() }).launch(mode.key, teamKey)
            }
            speak(report.spoken)
            if (!report.ok) return@launchWithLoading
            val team = TeamSize.byKey(teamKey ?: usual.teamKey) ?: TeamSize.SOLO
            usual = UsualMode(modeKey = mode.key, teamKey = team.key, fill = usual.fill)
            afterModeSwitch()
            if (settings.vibrateOnSwitch) vibrate()
        }
    }

    /** A short buzz, so he feels that the switch worked. */
    private fun vibrate() {
        runCatching {
            val vibrator = getApplication<Application>()
                .getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator ?: return
            vibrator.vibrate(VibrationEffect.createOneShot(40L, VibrationEffect.DEFAULT_AMPLITUDE))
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
        val line = PartyStatusLine.text(partyState, Session.accountId().orEmpty(), usual, settings.wording)
        StatusCache.save(getApplication(), line, usual)
        _state.value = _state.value.copy(usualMode = usual, statusLine = line)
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
            val line = PartyStatusLine.text(state, account, usual, settings.wording)
            StatusCache.save(getApplication(), line, usual)
            val leader = state.party?.leaderId.orEmpty()
            val members = state.party?.members.orEmpty().map { member ->
                PartyMemberLine(
                    accountId = member.accountId,
                    name = member.displayName.ifBlank { "Player " + member.accountId.takeLast(4) },
                    role = if (member.accountId == leader) "leader" else "member",
                    platform = PartyStatusLine.platform(member)
                )
            }
            val names = members.associate { it.accountId to it.name }
            // Say who came and who went, but only after the first read of a party
            // that was already there, so a launch does not read out the list.
            if (partyReadOnce && settings.announceJoinLeave) {
                PartyChanges.sentences(lastMembers, names).forEach { speak(it) }
            }
            lastMembers = names
            partyReadOnce = true
            _state.value = _state.value.copy(
                partyBusy = false,
                partyLoaded = true,
                statusLine = line,
                partyMembers = members,
                invites = state.invites,
                joinRequests = state.joinRequests,
                joinability = privacy?.joinability,
                accountLabel = accountLabel(),
                selfAccountId = account,
                partyId = state.party?.id.orEmpty(),
                isLeader = leader.isNotBlank() && leader == account,
                chatConversationId = state.party?.chatConversationId.orEmpty()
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

    // App settings ----------------------------------------------------------------

    fun openSettingsPane(pane: SettingsPane) {
        _state.value = _state.value.copy(settingsPane = pane)
    }

    fun setAnnounceStatusOnOpen(on: Boolean) = updateSettings(
        { it.copy(announceStatusOnOpen = on) },
        "Say the status line when the app opens is ${said(on)}."
    )

    fun setResultDetail(detail: ResultDetail) = updateSettings(
        { it.copy(resultDetail = detail) },
        "Search result detail is ${detail.spoken}."
    )

    fun setResultsPerPage(size: Int) {
        val chosen = if (size in AppSettings.PAGE_CHOICES) size else AppSettings.DEFAULT.resultsPerPage
        updateSettings({ it.copy(resultsPerPage = chosen) }, "Results per page is $chosen.")
    }

    fun setAskBeforeSwitch(on: Boolean) = updateSettings(
        { it.copy(askBeforeSwitch = on) },
        "Ask before switching mode is ${said(on)}."
    )

    fun setAnnounceJoinLeave(on: Boolean) = updateSettings(
        { it.copy(announceJoinLeave = on) },
        "Tell me when someone joins or leaves my party is ${said(on)}."
    )

    fun setVibrateOnSwitch(on: Boolean) = updateSettings(
        { it.copy(vibrateOnSwitch = on) },
        "Confirm a switch with a short vibration is ${said(on)}."
    )

    fun setWording(wording: Wording) = updateSettings(
        { it.copy(wording = wording) },
        "Wording is ${wording.spoken}."
    )

    /** Save one setting, rebuild the status line in the new wording, and say it. */
    private fun updateSettings(change: (AppSettings) -> AppSettings, sentence: String) {
        settings = change(settings)
        settingsStore.write(settings)
        val account = Session.accountId().orEmpty()
        val line = if (partyState.party == null) {
            PartyStatusLine.noParty(usual, settings.wording)
        } else {
            PartyStatusLine.text(partyState, account, usual, settings.wording)
        }
        StatusCache.save(getApplication(), line, usual)
        _state.value = _state.value.copy(appSettings = settings, statusLine = line)
        speak(sentence)
    }

    private fun said(value: Boolean): String = if (value) "on" else "off"

    // The rest of the party actions -------------------------------------------------

    fun leaveParty() {
        launchWithLoading {
            val api = partyApi() ?: return@launchWithLoading
            val partyId = _state.value.partyId
            if (partyId.isBlank()) {
                speak("You are not in a party.")
                return@launchWithLoading
            }
            try {
                withContext(Dispatchers.IO) { KickPartyMember(api).leave(partyId) }
                lastMembers = emptyMap()
                partyReadOnce = false
                speak("You left the party.")
                refreshPartyInternal()
            } catch (e: PartyException) {
                speak(e.speakable)
            } catch (e: Exception) {
                speak("I could not leave the party. Check your connection.")
            }
        }
    }

    fun promoteMember(accountId: String, name: String) {
        launchWithLoading {
            val api = partyApi() ?: return@launchWithLoading
            val partyId = _state.value.partyId
            if (partyId.isBlank()) {
                speak("You are not in a party.")
                return@launchWithLoading
            }
            try {
                withContext(Dispatchers.IO) { PromotePartyMember(api).promote(partyId, accountId) }
                speak("$name is now the leader.")
                refreshPartyInternal()
            } catch (e: PartyException) {
                speak(e.speakable)
            } catch (e: Exception) {
                speak("I could not make $name the leader. Check your connection.")
            }
        }
    }

    fun kickMember(accountId: String, name: String) {
        launchWithLoading {
            val api = partyApi() ?: return@launchWithLoading
            val partyId = _state.value.partyId
            if (partyId.isBlank()) {
                speak("You are not in a party.")
                return@launchWithLoading
            }
            try {
                withContext(Dispatchers.IO) { KickPartyMember(api).kick(partyId, accountId) }
                speak("You removed $name from the party.")
                refreshPartyInternal()
            } catch (e: PartyException) {
                speak(e.speakable)
            } catch (e: Exception) {
                speak("I could not remove $name. Check your connection.")
            }
        }
    }

    /** Find a friend by name, so one tap can invite them. */
    fun searchFriends(query: String) {
        _state.value = _state.value.copy(friendQuery = query)
        if (query.isBlank()) {
            _state.value = _state.value.copy(friends = emptyList(), friendsBusy = false)
            return
        }
        val account = Session.accountId() ?: return
        _state.value = _state.value.copy(friendsBusy = true)
        viewModelScope.launch {
            val found = withContext(Dispatchers.IO) {
                runCatching {
                    Friends(UrlConnectionTransport(), { Session.partyToken() }, account).search(query)
                }.getOrNull()
            }
            if (_state.value.friendQuery != query) return@launch
            if (found == null) {
                _state.value = _state.value.copy(friendsBusy = false, friends = emptyList())
                speak("I could not read your friends. Check your connection.")
            } else {
                _state.value = _state.value.copy(friendsBusy = false, friends = found)
            }
        }
    }

    fun inviteFriend(friend: Friend) {
        launchWithLoading {
            val api = partyApi() ?: return@launchWithLoading
            try {
                withContext(Dispatchers.IO) { InvitePartyMember(api).invite(friend.accountId) }
                speak("You invited ${friend.displayName}.")
                refreshPartyInternal()
            } catch (e: PartyException) {
                speak(inviteSentence(e, friend.displayName))
            } catch (e: Exception) {
                speak("I could not send the invite. Check your connection.")
            }
        }
    }

    /** The invite only works when his game is online and in a party. Say that plainly. */
    private fun inviteSentence(error: PartyException, name: String): String = when {
        error.errorCode?.contains("user_is_offline") == true ->
            "$name is not online. Ask them to open Fortnite, then invite again."
        error.errorCode?.contains("user_has_no_party") == true ->
            "Your game is not in a party. Join the party in Fortnite, then invite again."
        else -> error.speakable
    }

    // Chat, inside the Party tab ------------------------------------------------------

    private class ChatTools(val chat: EpicChat, val api: ChatApi, val keys: ChatKey)

    private fun chatTools(): ChatTools? {
        val account = Session.accountId() ?: return null
        val api = chatApi ?: ChatApi(UrlConnectionTransport(), { Session.partyToken() })
            .also { chatApi = it }
        val keys = chatKeys ?: ChatKey(
            transport = UrlConnectionTransport(),
            epicAccessToken = { Session.epicToken() },
            accountId = account,
            store = chatStore
        ).also { chatKeys = it }
        val chat = chat ?: EpicChat(api, keys, account).also { this.chat = it }
        return ChatTools(chat, api, keys)
    }

    fun openPartyChat() {
        val id = _state.value.chatConversationId
        if (id.isBlank()) {
            speak("There is no party chat yet.")
            return
        }
        openChat(ChatTarget("Party chat", id, null), partyChat = true)
    }

    fun openWhisper(friend: Friend) {
        openChat(ChatTarget(friend.displayName, null, friend.accountId), partyChat = false)
    }

    fun closeChat() {
        _state.value = _state.value.copy(
            chatTarget = null,
            chatTitle = "",
            chatMessages = emptyList(),
            chatText = "",
            chatBusy = false
        )
    }

    fun chatDraft(text: String) {
        _state.value = _state.value.copy(chatText = text)
    }

    private fun openChat(target: ChatTarget, partyChat: Boolean) {
        val tools = chatTools() ?: return
        val self = Session.accountId().orEmpty()
        _state.value = _state.value.copy(
            chatTarget = target,
            chatTitle = target.title,
            chatMessages = emptyList(),
            chatText = "",
            chatBusy = true
        )
        viewModelScope.launch {
            val loaded = withContext(Dispatchers.IO) {
                runCatching {
                    val id = target.conversationId
                        ?: target.friendId?.let { tools.chat.directConversationId(it) }
                    if (id == null) {
                        // No conversation yet: a first whisper starts it when he sends.
                        return@runCatching Triple("", emptyList<ChatMessage>(), 0)
                    }
                    val type = if (partyChat) "party" else "dm"
                    val messages = tools.chat.messages(id, type)
                    val unread = tools.chat.conversations()
                        .firstOrNull { it.id == id }?.unread ?: 0
                    Triple(id, messages, unread)
                }
            }
            if (_state.value.chatTarget?.title != target.title) return@launch
            loaded.onSuccess { (id, messages, unread) ->
                _state.value = _state.value.copy(
                    chatTarget = target.copy(conversationId = id.ifBlank { target.conversationId }),
                    chatMessages = chatLines(messages, self),
                    chatUnread = unread,
                    chatBusy = false
                )
            }.onFailure { error ->
                _state.value = _state.value.copy(chatBusy = false)
                speak(chatSentence(error))
            }
        }
    }

    private fun chatLines(messages: List<ChatMessage>, self: String): List<ChatLine> {
        val names = buildMap {
            putAll(_state.value.friends.associate { it.accountId to it.displayName })
            putAll(_state.value.partyMembers.associate { it.accountId to it.name })
        }
        return messages.map { message ->
            ChatLine(
                id = message.id.ifBlank { message.senderId + message.text },
                sender = names[message.senderId] ?: "A player",
                text = message.text,
                mine = message.senderId == self
            )
        }
    }

    fun sendChat() {
        val target = _state.value.chatTarget ?: return
        val text = _state.value.chatText.trim()
        if (text.isEmpty()) return
        val tools = chatTools() ?: return
        val self = Session.accountId().orEmpty()
        _state.value = _state.value.copy(chatBusy = true)
        viewModelScope.launch {
            val sent = withContext(Dispatchers.IO) {
                runCatching {
                    val friendId = target.friendId
                    if (friendId == null) {
                        val id = target.conversationId ?: _state.value.chatConversationId
                        if (id.isBlank()) throw ChatException(null, "There is no party chat yet.")
                        val recipients = _state.value.partyMembers.map { it.accountId }
                        tools.chat.send(id, recipients, text, party = true)
                    } else {
                        // A chat that already exists takes the normal route. A first
                        // message needs the game's whisper route.
                        val existing = runCatching {
                            tools.chat.directConversationId(friendId)
                        }.getOrNull()
                        if (existing != null) {
                            tools.chat.send(existing, listOf(friendId), text)
                        } else {
                            Whisper(tools.api, tools.keys, self).send(friendId, text)
                        }
                    }
                }
            }
            if (sent.isSuccess) {
                _state.value = _state.value.copy(chatBusy = false, chatText = "")
                speak("Sent")
                val current = _state.value.chatTarget
                if (current != null) {
                    openChat(current, partyChat = current.friendId == null)
                }
            } else {
                _state.value = _state.value.copy(chatBusy = false)
                speak(chatSentence(sent.exceptionOrNull()))
            }
        }
    }

    private fun chatSentence(error: Throwable?): String {
        val said = (error as? ChatException)?.speakable
        return if (!said.isNullOrBlank()) said else "I could not reach chat. Check your connection."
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
                log(CloudSentences.NO_CODE)
                log(CloudSentences.NO_CODE_HINT)
                return@launchWithLoading
            }

            log(CloudSentences.codeExtracted(code))
            log(CloudSentences.AUTHENTICATING)

            // The exchange is one blocking call, and a coroutine timeout cannot stop a
            // blocked call. Give it its own thread and a hard limit, so the screen always
            // gets an answer instead of waiting on a request that never returns.
            val startedAt = System.currentTimeMillis()
            val exchange = withContext(Dispatchers.IO) { exchangeOnOwnThread(code) }
            val seconds = String.format(Locale.US, "%.1f", (System.currentTimeMillis() - startedAt) / 1000.0)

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
            statusLine = PartyStatusLine.noParty(usual, settings.wording),
            appSettings = settings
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
        log(CloudSentences.FETCHING)
        cloudRepository.listFiles(_state.value.filterRestricted)
            .onSuccess { (files, filteredCount) ->
                log(CloudSentences.found(files.size, filteredCount))
                _state.value = _state.value.copy(
                    cloudFiles = files,
                    cloudStatus = "Cloud sync: ${files.size} files, checked at " +
                        timestampFormat.format(Date())
                )
            }
            .onFailure { e ->
                // Python logs the backend's own sentence, which starts this way.
                log(e.message ?: "Failed to list cloud storage files")
            }
    }

    fun toggleFilter(enabled: Boolean) {
        _state.value = _state.value.copy(filterRestricted = enabled)
        log(CloudSentences.hideRestricted(enabled))
        refreshFiles()
    }

    fun selectFile(file: CloudFile?) {
        _state.value = _state.value.copy(selectedFile = file)
    }

    fun downloadFile(context: Context, file: CloudFile) {
        log(CloudSentences.downloading(file.uniqueFilename))
        launchWithLoading {
            cloudRepository.downloadFile(file.uniqueFilename)
                .onSuccess { bytes ->
                    saveBytes(context, file.uniqueFilename, bytes)
                        .onSuccess { location ->
                            log(
                                CloudSentences.downloaded(
                                    file.uniqueFilename,
                                    cloudRepository.formatSize(bytes.size.toLong()),
                                    location
                                )
                            )
                        }
                        .onFailure { e ->
                            log(CloudSentences.saveFailed(e.message ?: "unknown error"))
                        }
                }
                .onFailure { e ->
                    log(CloudSentences.downloadFailed(e.message ?: "unknown error"))
                }
        }
    }

    fun downloadAllFiles(context: Context) {
        val files = _state.value.cloudFiles
        if (files.isEmpty()) {
            log(CloudSentences.NO_FILES)
            return
        }
        log(CloudSentences.downloadingAll(files.size))
        launchWithLoading {
            var successful = 0
            var failed = 0
            files.forEach { file ->
                log(
                    CloudSentences.downloadingPart(
                        successful + failed + 1,
                        files.size,
                        file.uniqueFilename
                    )
                )
                cloudRepository.downloadFile(file.uniqueFilename)
                    .onSuccess { bytes ->
                        saveBytes(context, file.uniqueFilename, bytes)
                            .onSuccess { successful++ }
                            .onFailure { e ->
                                log(
                                    CloudSentences.partDownloadFailed(
                                        file.uniqueFilename,
                                        "Failed to save file: ${e.message ?: "unknown error"}"
                                    )
                                )
                                failed++
                            }
                    }
                    .onFailure { e ->
                        log(
                            CloudSentences.partDownloadFailed(
                                file.uniqueFilename,
                                e.message ?: "unknown error"
                            )
                        )
                        failed++
                    }
            }
            log(CloudSentences.downloadAllDone(successful, files.size, failed))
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
        log(CloudSentences.uploadingAll(uris.size))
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
                    log(CloudSentences.skippedRestricted(filename))
                    failed++
                    return@forEachIndexed
                }
                log(CloudSentences.uploadingPart(index + 1, uris.size, filename))
                val bytes = try {
                    context.contentResolver.openInputStream(uri)?.readBytes()
                } catch (e: Exception) {
                    null
                }
                if (bytes == null) {
                    log(CloudSentences.readFailed(filename))
                    failed++
                    return@forEachIndexed
                }
                cloudRepository.uploadFile(filename, bytes)
                    .onSuccess { message ->
                        log(CloudSentences.uploaded(message))
                        successful++
                    }
                    .onFailure { e ->
                        log(CloudSentences.uploadFailed(e.message ?: "unknown error"))
                        failed++
                    }
            }
            log(CloudSentences.uploadAllDone(successful, uris.size, failed))
            refreshFilesInternal()
        }
    }

    fun deleteFile(file: CloudFile) {
        log(CloudSentences.deleting(file.uniqueFilename))
        launchWithLoading {
            cloudRepository.deleteFile(file.uniqueFilename)
                .onSuccess { message ->
                    log(CloudSentences.deleted(message))
                    _state.value = _state.value.copy(selectedFile = null)
                    refreshFilesInternal()
                }
                .onFailure { e ->
                    log(CloudSentences.deleteFailed(e.message ?: "unknown error"))
                }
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
        // Python's strftime writes ASCII digits and a dot, whatever the phone's locale is.
        val output = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US)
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
