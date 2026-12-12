package com.fortnitecloudsync.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.fortnitecloud.discovery.ModeResult
import com.fortnitecloudsync.data.AppSettings
import com.fortnitecloudsync.data.GameMode
import com.fortnitecloudsync.data.ModeCatalog
import com.fortnitecloudsync.data.ResultDetail
import com.fortnitecloudsync.data.SearchSpeech
import com.fortnitecloudsync.data.ShellTab
import com.fortnitecloudsync.data.ShellTabs
import com.fortnitecloudsync.data.TeamSize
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
 * The whole app after sign-in: four bottom tabs, and every one of them starts with
 * the same spoken status line before any button.
 *
 * Nothing sits behind a drawer or a long press. The team size question, the party
 * actions, the chat and every setting are plain buttons with spoken labels.
 */
@Composable
fun ShellScreen(state: AppState, actions: ShellActions) {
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

            Box(modifier = Modifier.weight(1f)) {
                when (state.shell.tab) {
                    ShellTab.MODE -> ModeTab(state, actions)

                    ShellTab.PARTY -> PartyTab(state, actions)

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
private fun Notice(text: String) {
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
private fun ConfirmDialog(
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

@Composable
private fun ModeTab(state: AppState, actions: ShellActions) {
    Column(modifier = Modifier.fillMaxSize()) {
        OutlinedTextField(
            value = state.searchQuery,
            onValueChange = actions.search,
            label = { Text("Search modes") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            keyboardActions = KeyboardActions(onSearch = { actions.searchLive() }),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp)
                .semantics { contentDescription = "Search modes" }
        )
        if (state.searchQuery.isNotBlank()) {
            // A button, not only the keyboard, so TalkBack can find it.
            Button(
                onClick = actions.searchLive,
                enabled = !state.searchBusy,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .heightIn(min = 48.dp)
                    .semantics { contentDescription = "Search live for ${state.searchQuery}" }
            ) {
                Text(if (state.searchBusy) "Searching live" else "Search live")
            }
        }
        Notice(state.notice)

        if (state.searchQuery.isNotBlank()) {
            if (state.searchBusy) {
                Text(
                    "Looking for more matches.",
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
                )
            }
            val shown = SearchSpeech.page(state.searchResults, state.appSettings.pageSize)
            val note = SearchSpeech.pageNote(shown.size, state.searchResults.size)
            if (note.isNotBlank()) {
                Text(
                    note,
                    modifier = Modifier
                        .padding(horizontal = 16.dp, vertical = 4.dp)
                        .semantics { contentDescription = note }
                )
            }
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (shown.isEmpty() && !state.searchBusy) {
                    item {
                        Text(
                            "No mode matches \"${state.searchQuery}\".",
                            modifier = Modifier.padding(vertical = 24.dp)
                        )
                    }
                }
                items(shown, key = { it.code }) { result ->
                    val line = SearchSpeech.text(result, state.appSettings.resultDetail)
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 56.dp)
                            .clickable { actions.switchResult(result) }
                            .semantics { contentDescription = "$line. Switch to this mode" },
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                    ) {
                        Text(
                            text = line,
                            style = MaterialTheme.typography.bodyLarge,
                            modifier = Modifier.padding(16.dp)
                        )
                    }
                }
            }
            return
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            item {
                Text(
                    "Pick a mode. Then pick a team size.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            items(ModeCatalog.modes, key = { it.key }) { mode ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 64.dp)
                        .clickable { actions.chooseMode(mode.key) }
                        .semantics { contentDescription = mode.spoken + " Pick this mode." },
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(mode.name, style = MaterialTheme.typography.titleMedium)
                        Text(
                            "Teams: " + mode.teams.joinToString(", ") { it.key },
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

/** The voice question: which team size? Every size is a full size button. */
@Composable
private fun TeamSizeDialog(
    mode: GameMode,
    onPick: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val question = "Which team size for ${mode.name}?"
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                mode.name,
                modifier = Modifier.semantics {
                    contentDescription = question
                    liveRegion = LiveRegionMode.Assertive
                }
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(question, style = MaterialTheme.typography.bodyLarge)
                mode.teams.forEach { team ->
                    Button(
                        onClick = { onPick(team.key) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 56.dp)
                            .semantics { contentDescription = team.spoken + ", pick this team size" }
                    ) {
                        Text(team.spoken.replaceFirstChar { it.uppercase() }, fontSize = 18.sp)
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

// The Party tab -----------------------------------------------------------------

@Composable
private fun PartyTab(state: AppState, actions: ShellActions) {
    var kickTarget by remember { mutableStateOf<PartyMemberLine?>(null) }
    var leaveAsked by remember { mutableStateOf(false) }

    kickTarget?.let { member ->
        ConfirmDialog(
            question = "Kick ${member.name}?",
            confirm = "Kick",
            dismiss = "Keep",
            onConfirm = {
                kickTarget = null
                actions.kickMember(member.accountId, member.name)
            },
            onDismiss = { kickTarget = null }
        )
    }
    if (leaveAsked) {
        ConfirmDialog(
            question = "Leave your party?",
            confirm = "Leave",
            dismiss = "Stay",
            onConfirm = {
                leaveAsked = false
                actions.leaveParty()
            },
            onDismiss = { leaveAsked = false }
        )
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    if (state.partyBusy) "Reading your party." else "Your party",
                    style = MaterialTheme.typography.titleSmall,
                    modifier = Modifier.weight(1f)
                )
                OutlinedButton(
                    onClick = actions.refreshParty,
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .semantics { contentDescription = "Refresh your party" }
                ) {
                    Icon(Icons.Filled.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.size(6.dp))
                    Text("Refresh")
                }
            }
        }

        item { Notice(state.notice) }

        item {
            Text("Joinability", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
        }
        item {
            val open = state.joinability?.wire == "OPEN"
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ChoiceButton(
                    text = "Open",
                    selected = open,
                    spoken = "Joinability Open" + if (open) ", selected" else "",
                    onClick = { actions.joinability(true) }
                )
                ChoiceButton(
                    text = "Invite only",
                    selected = state.joinability?.wire == "INVITE_ONLY",
                    spoken = "Joinability Invite only" +
                        if (state.joinability?.wire == "INVITE_ONLY") ", selected" else "",
                    onClick = { actions.joinability(false) }
                )
            }
        }

        if (state.partyId.isNotBlank()) {
            item {
                OutlinedButton(
                    onClick = { leaveAsked = true },
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 56.dp)
                        .semantics { contentDescription = "Leave your party. Asks first." }
                ) { Text("Leave party") }
            }
        }

        item {
            Divider(modifier = Modifier.padding(vertical = 4.dp))
            Text("Members", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
        }
        if (state.partyMembers.isEmpty()) {
            item {
                Text(
                    "No members to show.",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(vertical = 8.dp)
                )
            }
        } else {
            items(state.partyMembers, key = { it.accountId }) { member ->
                val spoken = "${member.name}, ${member.role}, ${member.platform}"
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .semantics { contentDescription = spoken },
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(member.name, style = MaterialTheme.typography.bodyLarge)
                        Text(
                            "${member.role}, ${member.platform}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        val canPromote = state.isLeader && member.accountId != state.selfAccountId
                        val canKick = state.isLeader && member.accountId != state.selfAccountId
                        if (canPromote || canKick) {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                if (canPromote) {
                                    OutlinedButton(
                                        onClick = {
                                            actions.promoteMember(member.accountId, member.name)
                                        },
                                        modifier = Modifier
                                            .heightIn(min = 48.dp)
                                            .semantics {
                                                contentDescription = "Make ${member.name} the leader"
                                            }
                                    ) { Text("Make ${member.name} the leader") }
                                }
                                if (canKick) {
                                    OutlinedButton(
                                        onClick = { kickTarget = member },
                                        modifier = Modifier
                                            .heightIn(min = 48.dp)
                                            .semantics { contentDescription = "Kick ${member.name}. Asks first." }
                                    ) { Text("Kick ${member.name}") }
                                }
                            }
                        }
                    }
                }
            }
        }

        if (state.invites.isNotEmpty()) {
            item {
                Divider(modifier = Modifier.padding(vertical = 4.dp))
                Text(
                    "Invitations to you",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold
                )
            }
            items(state.invites, key = { "invite-" + it.partyId + it.inviterId }) { invite ->
                val name = invite.inviterName.ifBlank { "a player" }
                AnswerRow(
                    spoken = "Invitation from $name",
                    text = "Invitation from $name",
                    onAccept = { actions.acceptInvite(invite) },
                    onDecline = { actions.declineInvite(invite) }
                )
            }
        }

        if (state.joinRequests.isNotEmpty()) {
            item {
                Divider(modifier = Modifier.padding(vertical = 4.dp))
                Text(
                    "Requests to join you",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold
                )
            }
            items(state.joinRequests, key = { "request-" + it.requesterId }) { request ->
                val name = request.requesterName.ifBlank { "a player" }
                AnswerRow(
                    spoken = "$name asks to join your party",
                    text = "$name asks to join your party",
                    onAccept = { actions.acceptRequest(request) },
                    onDecline = { actions.declineRequest(request) }
                )
            }
        }

        item {
            Divider(modifier = Modifier.padding(vertical = 4.dp))
            Text("Invite a friend", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
        }
        item {
            OutlinedTextField(
                value = state.friendQuery,
                onValueChange = actions.friendQuery,
                label = { Text("Find a friend by name") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .semantics { contentDescription = "Find a friend by name" }
            )
        }
        if (state.friendsBusy) {
            item { Text("Looking for your friends.", style = MaterialTheme.typography.bodyMedium) }
        }
        if (state.friendQuery.isNotBlank() && !state.friendsBusy && state.friends.isEmpty()) {
            item {
                Text(
                    "No friend matches \"${state.friendQuery}\".",
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        items(state.friends, key = { "friend-" + it.accountId }) { friend ->
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(friend.displayName, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
                OutlinedButton(
                    onClick = { actions.inviteFriend(friend) },
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .semantics { contentDescription = "Invite ${friend.displayName} to your party" }
                ) { Text("Invite") }
                Spacer(Modifier.size(8.dp))
                OutlinedButton(
                    onClick = { actions.openWhisper(friend) },
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .semantics { contentDescription = "Message ${friend.displayName}" }
                ) { Text("Message") }
            }
        }

        item {
            Divider(modifier = Modifier.padding(vertical = 4.dp))
            Text("Chat", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
        }

        if (state.chatTarget == null) {
            item {
                OutlinedButton(
                    onClick = actions.openPartyChat,
                    enabled = state.chatConversationId.isNotBlank() || state.partyId.isNotBlank(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 56.dp)
                        .semantics {
                            contentDescription = "Open party chat" +
                                if (state.chatUnread > 0) ", ${state.chatUnread} unread" else ""
                        }
                ) {
                    Text(
                        if (state.chatUnread > 0) "Party chat, ${state.chatUnread} unread" else "Party chat"
                    )
                }
            }
            item {
                Text(
                    "To send a direct message, search for a friend above and tap Message.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            item {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        state.chatTitle,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.weight(1f)
                    )
                    TextButton(
                        onClick = actions.closeChat,
                        modifier = Modifier.semantics { contentDescription = "Close chat" }
                    ) { Text("Close chat") }
                }
            }
            if (state.chatMessages.isEmpty()) {
                item {
                    Text(
                        "No messages yet.",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(vertical = 8.dp)
                    )
                }
            }
            items(state.chatMessages, key = { it.id }) { line ->
                val spoken = if (line.mine) "You said: ${line.text}" else "${line.sender} said: ${line.text}"
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp)
                        .semantics { contentDescription = spoken }
                ) {
                    Text(
                        if (line.mine) "You" else line.sender,
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(line.text, style = MaterialTheme.typography.bodyLarge)
                }
            }
            item {
                OutlinedTextField(
                    value = state.chatText,
                    onValueChange = actions.chatDraft,
                    label = { Text("Message") },
                    singleLine = false,
                    modifier = Modifier
                        .fillMaxWidth()
                        .semantics { contentDescription = "Message text" }
                )
            }
            item {
                Button(
                    onClick = actions.sendChat,
                    enabled = !state.chatBusy && state.chatText.isNotBlank(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 56.dp)
                        .semantics { contentDescription = "Send the message" }
                ) { Text(if (state.chatBusy) "Sending" else "Send") }
            }
        }
    }
}

@Composable
private fun ChoiceButton(
    text: String,
    selected: Boolean,
    spoken: String,
    onClick: () -> Unit
) {
    val modifier = Modifier
        .heightIn(min = 56.dp)
        .semantics { contentDescription = spoken }
    if (selected) {
        Button(onClick = onClick, modifier = modifier) { Text(text) }
    } else {
        OutlinedButton(onClick = onClick, modifier = modifier) { Text(text) }
    }
}

@Composable
private fun AnswerRow(
    spoken: String,
    text: String,
    onAccept: () -> Unit,
    onDecline: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .semantics { contentDescription = spoken },
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(text, style = MaterialTheme.typography.bodyLarge, maxLines = 2, overflow = TextOverflow.Ellipsis)
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = onAccept,
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .semantics { contentDescription = "Accept. $spoken" }
                ) { Text("Accept") }
                OutlinedButton(
                    onClick = onDecline,
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .semantics { contentDescription = "Decline. $spoken" }
                ) { Text("Decline") }
            }
        }
    }
}

// The Settings tab --------------------------------------------------------------

@Composable
private fun SettingsRoot(state: AppState, actions: ShellActions) {
    if (state.settingsLoaded) {
        SettingsScreen(
            state = state,
            onBack = actions.backFromSettings,
            onApply = actions.applySetting,
            onDiscard = actions.discardSettings,
            onSave = actions.saveSettings
        )
        return
    }
    when (state.settingsPane) {
        SettingsPane.APP -> AppSettingsTab(state, actions)
        SettingsPane.FORTNITE -> FortniteSettingsTab(state, actions)
        SettingsPane.CHOICE -> SettingsChoiceTab(actions)
    }
}

@Composable
private fun SettingsChoiceTab(actions: ShellActions) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Settings", style = MaterialTheme.typography.titleMedium)
        Text(
            "Two groups. Fortnite settings changes the game's own settings. " +
                "App settings changes how this app speaks and behaves.",
            style = MaterialTheme.typography.bodyMedium
        )
        Button(
            onClick = { actions.openSettings(SettingsPane.FORTNITE) },
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 64.dp)
                .semantics { contentDescription = "Fortnite settings. Open the settings editor." }
        ) { Text("Fortnite settings") }
        Button(
            onClick = { actions.openSettings(SettingsPane.APP) },
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 64.dp)
                .semantics { contentDescription = "App settings. Choose how the app speaks and behaves." }
        ) { Text("App settings") }
    }
}

@Composable
private fun FortniteSettingsTab(state: AppState, actions: ShellActions) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        TextButton(
            onClick = { actions.openSettings(SettingsPane.CHOICE) },
            modifier = Modifier.semantics { contentDescription = "Back to the two settings groups" }
        ) { Text("Back") }
        Text("Fortnite settings", style = MaterialTheme.typography.titleMedium)
        Text(
            "This reads ClientSettings.Sav from your Epic account and changes it. " +
                "Nothing changes in Fortnite until you save.",
            style = MaterialTheme.typography.bodyMedium
        )
        Button(
            onClick = actions.editSettings,
            enabled = !state.isLoading,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 56.dp)
                .semantics { contentDescription = "Edit my Fortnite settings" }
        ) { Text("Edit my Fortnite settings") }
        Notice(state.notice)
    }
}

@Composable
private fun AppSettingsTab(state: AppState, actions: ShellActions) {
    val settings = state.appSettings
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            TextButton(
                onClick = { actions.openSettings(SettingsPane.CHOICE) },
                modifier = Modifier.semantics { contentDescription = "Back to the two settings groups" }
            ) { Text("Back") }
        }
        item {
            Text(
                "App settings",
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.semantics { heading() }
            )
        }
        item { SettingLabel("Say the status line when the app opens", onOff(settings.announceStatusOnOpen)) }
        item {
            OnOffRow(
                spoken = "Say the status line when the app opens, ${onOff(settings.announceStatusOnOpen)}",
                onClick = { actions.announceOnOpen(!settings.announceStatusOnOpen) }
            )
        }

        item { SettingLabel("Search result detail", settings.resultDetail.spoken) }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ResultDetail.entries.forEach { detail ->
                    ChoiceButton(
                        text = detail.spoken,
                        selected = settings.resultDetail == detail,
                        spoken = "Search result detail, ${detail.spoken}" +
                            if (settings.resultDetail == detail) ", selected" else "",
                        onClick = { actions.resultDetail(detail) }
                    )
                }
            }
        }

        item { SettingLabel("Results per page", settings.pageSize.toString()) }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                AppSettings.PAGE_CHOICES.forEach { size ->
                    ChoiceButton(
                        text = size.toString(),
                        selected = settings.pageSize == size,
                        spoken = "Results per page, $size" +
                            if (settings.pageSize == size) ", selected" else "",
                        onClick = { actions.resultsPerPage(size) }
                    )
                }
            }
        }

        item { SettingLabel("Ask before switching mode", onOff(settings.askBeforeSwitch)) }
        item {
            OnOffRow(
                spoken = "Ask before switching mode, ${onOff(settings.askBeforeSwitch)}",
                onClick = { actions.askBeforeSwitch(!settings.askBeforeSwitch) }
            )
        }

        item { SettingLabel("Tell me when someone joins or leaves my party", onOff(settings.announceJoinLeave)) }
        item {
            OnOffRow(
                spoken = "Tell me when someone joins or leaves my party, ${onOff(settings.announceJoinLeave)}",
                onClick = { actions.announceJoinLeave(!settings.announceJoinLeave) }
            )
        }

        item { SettingLabel("Confirm a switch with a short vibration", onOff(settings.vibrateOnSwitch)) }
        item {
            OnOffRow(
                spoken = "Confirm a switch with a short vibration, ${onOff(settings.vibrateOnSwitch)}",
                onClick = { actions.vibrateOnSwitch(!settings.vibrateOnSwitch) }
            )
        }

        item { SettingLabel("Wording", settings.wording.spoken) }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Wording.entries.forEach { wording ->
                    ChoiceButton(
                        text = wording.label,
                        selected = settings.wording == wording,
                        spoken = "Wording, ${wording.spoken}" +
                            if (settings.wording == wording) ", selected" else "",
                        onClick = { actions.wording(wording) }
                    )
                }
            }
        }

        item {
            Text(
                "Voice and speech rate belong to TalkBack. Change them in Android's TalkBack settings.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

private fun onOff(value: Boolean): String = if (value) "on" else "off"

@Composable
private fun SettingLabel(title: String, value: String) {
    Column(modifier = Modifier.semantics { contentDescription = "$title, $value" }) {
        Text(title, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold)
        Text(
            value,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun OnOffRow(spoken: String, onClick: () -> Unit) {
    OutlinedButton(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp)
            .semantics { contentDescription = "Change. $spoken" }
    ) { Text(if (spoken.endsWith("on")) "Turn off" else "Turn on") }
}

// The Account tab ---------------------------------------------------------------

@Composable
private fun AccountTab(state: AppState, actions: ShellActions) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            "Signed in as ${state.accountLabel.ifBlank { "your Epic account" }}",
            style = MaterialTheme.typography.titleMedium
        )
        Text(state.cloudStatus, style = MaterialTheme.typography.bodyLarge)
        Text("App version ${state.appVersion}", style = MaterialTheme.typography.bodyLarge)
        Notice(state.notice)
        Button(
            onClick = actions.addShortcut,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 56.dp)
                .semantics {
                    contentDescription = "Add a home screen shortcut to switch your usual mode"
                }
        ) { Text("Add a home screen shortcut") }
        Button(
            onClick = actions.signOut,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 56.dp)
                .semantics { contentDescription = "Sign out of your Epic account" }
        ) { Text("Sign out") }
    }
}
