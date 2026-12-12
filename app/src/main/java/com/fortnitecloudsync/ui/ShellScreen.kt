package com.fortnitecloudsync.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import com.fortnitecloudsync.data.GameMode
import com.fortnitecloudsync.data.ModeCatalog
import com.fortnitecloudsync.data.ShellTab
import com.fortnitecloudsync.data.ShellTabs
import com.fortnitecloudsync.data.TeamSize
import com.fortnitecloudsync.eosparties.PartyInvite
import com.fortnitecloudsync.eosparties.PartyJoinRequest

/**
 * The whole app after sign-in: four bottom tabs, and every one of them starts with
 * the same spoken status line before any button.
 *
 * Nothing sits behind a drawer or a long press. The team size question, the
 * invitations and the join requests are all plain buttons with spoken labels.
 */
@Composable
fun ShellScreen(
    state: AppState,
    onSelectTab: (ShellTab) -> Unit,
    onRefreshParty: () -> Unit,
    onChooseMode: (String) -> Unit,
    onCancelModeChoice: () -> Unit,
    onChooseTeam: (String) -> Unit,
    onSearch: (String) -> Unit,
    onSearchLive: () -> Unit,
    onSwitchResult: (ModeResult) -> Unit,
    onAcceptInvite: (PartyInvite) -> Unit,
    onDeclineInvite: (PartyInvite) -> Unit,
    onAcceptRequest: (PartyJoinRequest) -> Unit,
    onDeclineRequest: (PartyJoinRequest) -> Unit,
    onJoinability: (Boolean) -> Unit,
    onEditSettings: () -> Unit,
    onBackFromSettings: () -> Unit,
    onApplySetting: (String, String) -> Unit,
    onDiscardSettings: () -> Unit,
    onSaveSettings: () -> Unit,
    onSignOut: () -> Unit,
    onAddShortcut: () -> Unit
) {
    val view = LocalView.current

    // The status line is the first thing heard when a tab opens.
    LaunchedEffect(state.shell.tab, state.statusLine) {
        if (state.statusLine.isNotBlank()) view.announceForAccessibility(state.statusLine)
    }
    // And every result, refusal or failure is said once.
    LaunchedEffect(state.noticeId) {
        if (state.notice.isNotBlank()) view.announceForAccessibility(state.notice)
    }

    if (state.shell.choosingMode != null) {
        TeamSizeDialog(
            mode = state.shell.choosingMode!!,
            onPick = onChooseTeam,
            onDismiss = onCancelModeChoice
        )
    }

    Scaffold(
        bottomBar = {
            NavigationBar {
                ShellTabs.all.forEach { tab ->
                    NavigationBarItem(
                        selected = state.shell.tab == tab,
                        onClick = { onSelectTab(tab) },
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
                    ShellTab.MODE -> ModeTab(
                        state = state,
                        onChooseMode = onChooseMode,
                        onSearch = onSearch,
                        onSearchLive = onSearchLive,
                        onSwitchResult = onSwitchResult
                    )

                    ShellTab.PARTY -> PartyTab(
                        state = state,
                        onRefresh = onRefreshParty,
                        onJoinability = onJoinability,
                        onAcceptInvite = onAcceptInvite,
                        onDeclineInvite = onDeclineInvite,
                        onAcceptRequest = onAcceptRequest,
                        onDeclineRequest = onDeclineRequest
                    )

                    ShellTab.SETTINGS -> if (state.settingsLoaded) {
                        SettingsScreen(
                            state = state,
                            onBack = onBackFromSettings,
                            onApply = onApplySetting,
                            onDiscard = onDiscardSettings,
                            onSave = onSaveSettings
                        )
                    } else {
                        SettingsTab(
                            state = state,
                            onEditSettings = onEditSettings
                        )
                    }

                    ShellTab.ACCOUNT -> AccountTab(
                        state = state,
                        onSignOut = onSignOut,
                        onAddShortcut = onAddShortcut
                    )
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

/** The one spoken line. It is the first focusable thing on every tab. */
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
private fun ModeTab(
    state: AppState,
    onChooseMode: (String) -> Unit,
    onSearch: (String) -> Unit,
    onSearchLive: () -> Unit,
    onSwitchResult: (ModeResult) -> Unit
) {
    Column(modifier = Modifier.fillMaxSize()) {
        OutlinedTextField(
            value = state.searchQuery,
            onValueChange = onSearch,
            label = { Text("Search modes") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            keyboardActions = KeyboardActions(onSearch = { onSearchLive() }),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp)
                .semantics { contentDescription = "Search modes" }
        )
        if (state.searchQuery.isNotBlank()) {
            // A button, not only the keyboard, so TalkBack can find it.
            Button(
                onClick = onSearchLive,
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
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = androidx.compose.foundation.layout.PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (state.searchResults.isEmpty() && !state.searchBusy) {
                    item {
                        Text(
                            "No mode matches \"${state.searchQuery}\".",
                            modifier = Modifier.padding(vertical = 24.dp)
                        )
                    }
                }
                items(state.searchResults, key = { it.code }) { result ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 56.dp)
                            .clickable { onSwitchResult(result) }
                            .semantics { contentDescription = result.speakable + ". Switch to this mode" },
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                    ) {
                        Text(
                            text = result.speakable,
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
            contentPadding = androidx.compose.foundation.layout.PaddingValues(16.dp),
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
                        .clickable { onChooseMode(mode.key) }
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

@Composable
private fun PartyTab(
    state: AppState,
    onRefresh: () -> Unit,
    onJoinability: (Boolean) -> Unit,
    onAcceptInvite: (PartyInvite) -> Unit,
    onDeclineInvite: (PartyInvite) -> Unit,
    onAcceptRequest: (PartyJoinRequest) -> Unit,
    onDeclineRequest: (PartyJoinRequest) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(16.dp),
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
                    onClick = onRefresh,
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
                JoinabilityButton(
                    text = "Open",
                    selected = open,
                    spoken = "Joinability Open" + if (open) ", selected" else "",
                    onClick = { onJoinability(true) }
                )
                JoinabilityButton(
                    text = "Invite only",
                    selected = state.joinability?.wire == "INVITE_ONLY",
                    spoken = "Joinability Invite only" +
                        if (state.joinability?.wire == "INVITE_ONLY") ", selected" else "",
                    onClick = { onJoinability(false) }
                )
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
            items(state.partyMembers, key = { it.name + it.role }) { member ->
                val spoken = "${member.name}, ${member.role}, ${member.platform}"
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 56.dp)
                        .semantics { contentDescription = spoken },
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(member.name, style = MaterialTheme.typography.bodyLarge)
                        Text(
                            "${member.role}, ${member.platform}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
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
                    onAccept = { onAcceptInvite(invite) },
                    onDecline = { onDeclineInvite(invite) }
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
                    onAccept = { onAcceptRequest(request) },
                    onDecline = { onDeclineRequest(request) }
                )
            }
        }
    }
}

@Composable
private fun JoinabilityButton(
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

@Composable
private fun SettingsTab(
    state: AppState,
    onEditSettings: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            "Your Fortnite settings",
            style = MaterialTheme.typography.titleMedium
        )
        Text(
            "This reads ClientSettings.Sav from your Epic account and changes it. " +
                "Nothing changes in Fortnite until you save.",
            style = MaterialTheme.typography.bodyMedium
        )
        Button(
            onClick = onEditSettings,
            enabled = !state.isLoading,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 56.dp)
                .semantics { contentDescription = "Edit my Fortnite settings" }
        ) {
            Text("Edit my Fortnite settings")
        }
        Notice(state.notice)
    }
}

@Composable
private fun AccountTab(
    state: AppState,
    onSignOut: () -> Unit,
    onAddShortcut: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Signed in as ${state.accountLabel.ifBlank { "your Epic account" }}", style = MaterialTheme.typography.titleMedium)
        Text(state.cloudStatus, style = MaterialTheme.typography.bodyLarge)
        Text("App version ${state.appVersion}", style = MaterialTheme.typography.bodyLarge)
        Notice(state.notice)
        Button(
            onClick = onAddShortcut,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 56.dp)
                .semantics {
                    contentDescription = "Add a home screen shortcut to switch your usual mode"
                }
        ) { Text("Add a home screen shortcut") }
        Button(
            onClick = onSignOut,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 56.dp)
                .semantics { contentDescription = "Sign out of your Epic account" }
        ) { Text("Sign out") }
    }
}
