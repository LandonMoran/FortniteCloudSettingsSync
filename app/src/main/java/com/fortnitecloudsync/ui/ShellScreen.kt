package com.fortnitecloudsync.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Checkroom
import androidx.compose.material.icons.filled.ConfirmationNumber
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.MilitaryTech
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.fortnitecloud.discovery.ModeResult
import com.fortnitecloudsync.data.LockerActions
import com.fortnitecloudsync.data.LockerUiState
import com.fortnitecloudsync.data.PassesActions
import com.fortnitecloudsync.data.PassesUiState
import com.fortnitecloudsync.data.ProgressActions
import com.fortnitecloudsync.data.ProgressUiState
import com.fortnitecloudsync.data.ResultDetail
import com.fortnitecloudsync.data.ShellTab
import com.fortnitecloudsync.data.ShopActions
import com.fortnitecloudsync.data.ShopUiState
import com.fortnitecloudsync.data.ShellTabs
import com.fortnitecloudsync.data.Wording
import com.fortnitecloudsync.eosparties.Friend
import com.fortnitecloudsync.eosparties.PartyInvite
import com.fortnitecloudsync.eosparties.PartyJoinRequest

/** Every action the shell can take. The screen only draws and calls these. */
data class ShellActions(
    val selectTab: (ShellTab) -> Unit = {},
    val refreshParty: () -> Unit = {},
    val chooseMode: (String) -> Unit = {},
    val cancelModeChoice: () -> Unit = {},
    val chooseTeam: (String) -> Unit = {},
    val confirmSwitch: () -> Unit = {},
    val cancelSwitch: () -> Unit = {},
    val search: (String) -> Unit = {},
    val searchLive: () -> Unit = {},
    val switchResult: (ModeResult) -> Unit = {},
    val acceptInvite: (PartyInvite) -> Unit = {},
    val declineInvite: (PartyInvite) -> Unit = {},
    val acceptRequest: (PartyJoinRequest) -> Unit = {},
    val declineRequest: (PartyJoinRequest) -> Unit = {},
    val joinability: (Boolean) -> Unit = {},
    val leaveParty: () -> Unit = {},
    val promoteMember: (String, String) -> Unit = { _, _ -> },
    val kickMember: (String, String) -> Unit = { _, _ -> },
    val friendQuery: (String) -> Unit = {},
    val inviteFriend: (Friend) -> Unit = {},
    val openPartyChat: () -> Unit = {},
    val openWhisper: (Friend) -> Unit = {},
    val closeChat: () -> Unit = {},
    val chatDraft: (String) -> Unit = {},
    val sendChat: () -> Unit = {},
    val openSettings: (SettingsPane) -> Unit = {},
    val editSettings: () -> Unit = {},
    val backFromSettings: () -> Unit = {},
    val applySetting: (String, String) -> Unit = { _, _ -> },
    val discardSettings: () -> Unit = {},
    val saveSettings: () -> Unit = {},
    val announceOnOpen: (Boolean) -> Unit = {},
    val resultDetail: (ResultDetail) -> Unit = {},
    val resultsPerPage: (Int) -> Unit = {},
    val askBeforeSwitch: (Boolean) -> Unit = {},
    val announceJoinLeave: (Boolean) -> Unit = {},
    val vibrateOnSwitch: (Boolean) -> Unit = {},
    val wording: (Wording) -> Unit = {},
    val signOut: () -> Unit = {},
    val addShortcut: () -> Unit = {}
)

/**
 * The whole app after sign-in: eight bottom tabs, and every one of them starts with
 * the same spoken status line before any button.
 *
 * Nothing sits behind a drawer or a long press. The team size question, the party
 * actions, the chat, the locker, the item shop, progress, the passes and every
 * setting are plain buttons with spoken labels.
 */
@Composable
fun ShellScreen(
    state: AppState,
    actions: ShellActions,
    locker: LockerUiState = LockerUiState(),
    lockerActions: LockerActions = LockerActions(),
    shop: ShopUiState = ShopUiState(),
    shopActions: ShopActions = ShopActions(),
    progress: ProgressUiState = ProgressUiState(),
    progressActions: ProgressActions = ProgressActions(),
    passes: PassesUiState = PassesUiState(),
    passesActions: PassesActions = PassesActions()
) {
    val view = LocalView.current

    // The status line is the first thing heard when a tab opens, unless he turned
    // that off in App settings. The line is still on screen and still readable.
    LaunchedEffect(state.shell.tab, state.statusLine) {
        if (state.appSettings.announceStatusOnOpen && state.statusLine.isNotBlank()) {
            view.announceForAccessibility(state.statusLine)
        }
    }
    // And every result, refusal or failure is said once.
    LaunchedEffect(state.noticeId) {
        if (state.notice.isNotBlank()) view.announceForAccessibility(state.notice)
    }

    if (state.shell.choosingMode != null) {
        TeamSizeDialog(
            mode = state.shell.choosingMode!!,
            onPick = actions.chooseTeam,
            onDismiss = actions.cancelModeChoice
        )
    }

    state.pendingSwitch?.let { pending ->
        ConfirmDialog(
            question = "Switch to ${pending.spoken}?",
            confirm = "Switch",
            dismiss = "Not now",
            onConfirm = actions.confirmSwitch,
            onDismiss = actions.cancelSwitch
        )
    }

    Scaffold(
        bottomBar = {
            NavigationBar {
                ShellTabs.all.forEach { tab ->
                    NavigationBarItem(
                        selected = state.shell.tab == tab,
                        onClick = { actions.selectTab(tab) },
                        icon = { Icon(tabIcon(tab), contentDescription = null) },
                        label = { Text(tab.label) },
                        modifier = Modifier.semantics { contentDescription = tab.spoken }
                    )
                }
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            StatusLine(state.statusLine)

            // The two party calls that have their own small screen: ask to join,
            // and the friend requests. Both open a dialog and never cover the tab.
            if (state.shell.tab == ShellTab.PARTY) PartyExtrasBar()

            Box(modifier = Modifier.weight(1f)) {
                when (state.shell.tab) {
                    ShellTab.MODE -> ModeTab(state, actions)

                    ShellTab.PARTY -> PartyTab(state, actions)

                    ShellTab.LOCKER -> LockerTab(locker, lockerActions)

                    ShellTab.SHOP -> ShopTab(shop, shopActions)

                    ShellTab.PROGRESS -> ProgressTab(progress, progressActions)

                    ShellTab.PASSES -> PassesTab(passes, passesActions)

                    ShellTab.SETTINGS -> SettingsRoot(state, actions)

                    ShellTab.ACCOUNT -> AccountTab(state, actions)
                }
            }
        }
    }
}

private fun tabIcon(tab: ShellTab) = when (tab) {
    ShellTab.MODE -> Icons.Filled.SportsEsports
    ShellTab.PARTY -> Icons.Filled.Group
    ShellTab.LOCKER -> Icons.Filled.Checkroom
    ShellTab.SHOP -> Icons.Filled.Storefront
    ShellTab.PROGRESS -> Icons.Filled.MilitaryTech
    ShellTab.PASSES -> Icons.Filled.ConfirmationNumber
    ShellTab.SETTINGS -> Icons.Filled.Settings
    ShellTab.ACCOUNT -> Icons.Filled.AccountCircle
}

/** The one spoken line. It is the first thing on every tab. */
@Composable
private fun StatusLine(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.SemiBold,
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .padding(horizontal = 16.dp, vertical = 12.dp)
            .semantics {
                heading()
                liveRegion = LiveRegionMode.Polite
                contentDescription = text
            }
    )
}

@Composable
internal fun Notice(text: String) {
    if (text.isBlank()) return
    Text(
        text = text,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.tertiary,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp)
            .semantics { contentDescription = text }
    )
}

@Composable
internal fun ConfirmDialog(
    question: String,
    confirm: String,
    dismiss: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                question,
                modifier = Modifier.semantics {
                    contentDescription = question
                    liveRegion = LiveRegionMode.Assertive
                }
            )
        },
        text = { Text(question, style = MaterialTheme.typography.bodyLarge) },
        confirmButton = {
            Button(
                onClick = onConfirm,
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .semantics { contentDescription = "$confirm. $question" }
            ) { Text(confirm) }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.semantics { contentDescription = "$dismiss. $question" }
            ) { Text(dismiss) }
        }
    )
}
