package com.fortnitecloudsync.ui

import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp

@Composable
internal fun PartyTab(state: AppState, actions: ShellActions) {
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

        // How many players are left in his own match. The number comes from the one
        // prop Epic sends (`Event_PlayersAlive`) and from nowhere else: no party size
        // and no total player count stand in for it.
        item { PlayersLeftSection() }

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
internal fun AnswerRow(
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
