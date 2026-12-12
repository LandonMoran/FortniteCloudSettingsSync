package com.fortnitecloudsync.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

// The three list sections of the Party tab. Each one is a LazyListScope
// extension, so the rows stay lazy and PartyTab keeps the dialogs.

internal fun LazyListScope.partyMembersSection(
    state: AppState,
    actions: ShellActions,
    onKick: (PartyMemberLine) -> Unit
) {
    item {
        Divider(modifier = Modifier.padding(vertical = 4.dp))
        Text(
            "Players in your party. ${state.partyMembers.size}.",
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.SemiBold
        )
    }
    if (state.partyMembers.isEmpty()) {
        item {
            Text(
                "No players in the party.",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(vertical = 8.dp)
            )
        }
    } else {
        items(state.partyMembers, key = { it.accountId }) { member ->
            val spoken = "${member.name}. ${member.role}. ${member.platform}."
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
                                            contentDescription =
                                                "Make ${member.name} the party leader"
                                        }
                                ) { Text("Make ${member.name} the leader") }
                            }
                            if (canKick) {
                                OutlinedButton(
                                    onClick = { onKick(member) },
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .semantics {
                                            contentDescription =
                                                "Kick ${member.name} from the party. Asks first."
                                        }
                                ) { Text("Kick ${member.name}") }
                            }
                        }
                    }
                }
            }
        }
    }
}

internal fun LazyListScope.partyInvitesSection(state: AppState, actions: ShellActions) {
    if (state.invites.isNotEmpty()) {
        item {
            Divider(modifier = Modifier.padding(vertical = 4.dp))
            Text(
                "Invitations to you. ${state.invites.size}.",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold
            )
        }
        items(state.invites, key = { "invite-" + it.partyId + it.inviterId }) { invite ->
            val name = invite.inviterName.ifBlank { "a player" }
            AnswerRow(
                spoken = "Invitation from $name",
                text = "Invitation from $name",
                acceptLabel = "Join $name's party",
                declineLabel = "Decline the invitation from $name",
                onAccept = { actions.acceptInvite(invite) },
                onDecline = { actions.declineInvite(invite) }
            )
        }
    }
}

internal fun LazyListScope.partyJoinRequestsSection(state: AppState, actions: ShellActions) {
    if (state.joinRequests.isNotEmpty()) {
        item {
            Divider(modifier = Modifier.padding(vertical = 4.dp))
            Text(
                "Requests to join you. ${state.joinRequests.size}.",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold
            )
        }
        items(state.joinRequests, key = { "request-" + it.requesterId }) { request ->
            val name = request.requesterName.ifBlank { "a player" }
            AnswerRow(
                spoken = "$name asks to join your party",
                text = "$name asks to join your party",
                acceptLabel = "Let $name join your party",
                declineLabel = "Turn down $name's request to join",
                onAccept = { actions.acceptRequest(request) },
                onDecline = { actions.declineRequest(request) }
            )
        }
    }
}
