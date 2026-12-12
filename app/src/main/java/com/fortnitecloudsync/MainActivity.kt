package com.fortnitecloudsync

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.core.content.pm.ShortcutInfoCompat
import androidx.core.content.pm.ShortcutManagerCompat
import androidx.core.graphics.drawable.IconCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.fortnitecloudsync.data.AppBackend
import com.fortnitecloudsync.ui.LoginScreen
import com.fortnitecloudsync.ui.MainViewModel
import com.fortnitecloudsync.ui.ShellScreen
import com.fortnitecloudsync.ui.WebLoginScreen
import com.fortnitecloudsync.ui.theme.FortniteCloudTheme
import com.fortnitecloudsync.widget.StatusWidgetProvider

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // The settings catalogue reads two JSON files from a folder, so copy them out of the APK's
        // assets once and point the catalogue at the copy. This also sets up the saved session.
        AppBackend.prepare(this)
        StatusWidgetProvider.refresh(this)

        val quickSwitch = intent?.action == ACTION_QUICK_SWITCH

        setContent {
            FortniteCloudTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    val viewModel: MainViewModel = viewModel()
                    val state by viewModel.state.collectAsStateWithLifecycle()
                    var showWebLogin by remember { mutableStateOf(false) }
                    var quickSwitchDone by remember { mutableStateOf(false) }

                    if (showWebLogin && !state.isAuthenticated) {
                        // The sign-in page stays on screen while the code is exchanged, so
                        // the progress and any failure are visible. It goes away by itself
                        // once the state says the account is signed in.
                        WebLoginScreen(
                            onCodeCaptured = { captured -> viewModel.authenticate(captured) },
                            onCancel = { showWebLogin = false },
                            onLog = { msg -> viewModel.appendLog(msg) },
                            signInError = state.signInError,
                            onRetry = { viewModel.clearSignInError() }
                        )
                    } else if (!state.isAuthenticated) {
                        LoginScreen(
                            onSignIn = {
                                viewModel.appendLog("🌐 Opening in-app Epic sign-in…")
                                showWebLogin = true
                            },
                            isLoading = state.isLoading,
                            statusMessages = state.statusMessages
                        )
                    } else {
                        // The widget button or the home screen shortcut landed here.
                        LaunchedEffect(quickSwitch, state.isAuthenticated) {
                            if (quickSwitch && !quickSwitchDone) {
                                quickSwitchDone = true
                                viewModel.switchUsualMode()
                            }
                        }
                        BackHandler(enabled = state.settingsLoaded) {
                            viewModel.closeSettingsEditor()
                        }
                        ShellScreen(
                            state = state,
                            onSelectTab = { tab -> viewModel.selectTab(tab) },
                            onRefreshParty = { viewModel.refreshParty() },
                            onChooseMode = { mode -> viewModel.chooseMode(mode) },
                            onCancelModeChoice = { viewModel.cancelModeChoice() },
                            onChooseTeam = { team -> viewModel.chooseTeam(team) },
                            onSearch = { query -> viewModel.searchModes(query) },
                            onSearchLive = { viewModel.searchLive() },
                            onSwitchResult = { result -> viewModel.switchToResult(result) },
                            onAcceptInvite = { invite -> viewModel.acceptInvite(invite) },
                            onDeclineInvite = { invite -> viewModel.declineInvite(invite) },
                            onAcceptRequest = { request -> viewModel.acceptJoinRequest(request) },
                            onDeclineRequest = { request -> viewModel.declineJoinRequest(request) },
                            onJoinability = { open -> viewModel.setJoinability(open) },
                            onEditSettings = { viewModel.openSettingsEditor() },
                            onBackFromSettings = { viewModel.closeSettingsEditor() },
                            onApplySetting = { id, value -> viewModel.applySetting(id, value) },
                            onDiscardSettings = { viewModel.discardSettings() },
                            onSaveSettings = { viewModel.saveSettings(this@MainActivity) },
                            onSignOut = { viewModel.logout() },
                            onAddShortcut = { addHomeScreenShortcut() }
                        )
                    }
                }
            }
        }
    }

    /**
     * A pinned shortcut on the home screen. It is the same action the widget's
     * button uses, so one tap from the home screen switches his usual mode.
     */
    private fun addHomeScreenShortcut() {
        val shortcut = ShortcutInfoCompat.Builder(this, "usual-mode")
            .setShortLabel(getString(R.string.shortcut_usual_mode_short))
            .setLongLabel(getString(R.string.shortcut_usual_mode_long))
            .setIcon(IconCompat.createWithResource(this, R.mipmap.ic_launcher))
            .setIntent(
                Intent(this, MainActivity::class.java).setAction(ACTION_QUICK_SWITCH)
            )
            .build()
        runCatching { ShortcutManagerCompat.requestPinShortcut(this, shortcut, null) }
    }

    companion object {
        /** The widget button and the shortcut both use this action. */
        const val ACTION_QUICK_SWITCH = "com.fortnitecloudsync.action.SWITCH_USUAL_MODE"
    }
}
