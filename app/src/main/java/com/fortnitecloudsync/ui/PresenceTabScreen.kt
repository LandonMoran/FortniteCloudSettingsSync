package com.fortnitecloudsync.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.fortnitecloudsync.data.PresenceController
import com.fortnitecloudsync.data.PresenceUiState

/**
 * The Presence tab: players left, big and first, then the mode, then whether the
 * record says he is in a match, then one Refresh control.
 *
 * It is read-only. It reads what Epic published for this account, and it shows no
 * number Epic did not send.
 */
@Composable
internal fun PresenceTab(state: PresenceUiState) {
    val line = state.sentence ?: "No players-left number"
    val place = if (state.inMatch) "In a match" else "Not in a match"

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            "Presence",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.semantics { heading() }
        )

        // The count is the first thing on the tab, and it is the biggest text.
        Text(
            line,
            style = MaterialTheme.typography.displaySmall,
            fontSize = 40.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier
                .fillMaxWidth()
                .semantics {
                    heading()
                    contentDescription = if (state.sentence != null) {
                        "Players left: $line"
                    } else {
                        "No players-left number from Epic for your match"
                    }
                }
        )

        Text(
            "Mode: ${state.mode}",
            style = MaterialTheme.typography.bodyLarge,
            modifier = Modifier.semantics { contentDescription = "Mode: ${state.mode}" }
        )

        Text(
            place,
            style = MaterialTheme.typography.bodyLarge,
            modifier = Modifier.semantics { contentDescription = place }
        )

        if (state.busy) {
            Text(
                "Checking.",
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.semantics { contentDescription = "Checking." }
            )
        } else if (!state.checked) {
            Text(
                "Not checked yet. The tab reads every 15 seconds in a match.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        OutlinedButton(
            onClick = { PresenceController.refresh() },
            enabled = !state.busy,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 56.dp)
                .semantics { contentDescription = "Refresh presence. Read players left now." }
        ) { Text(if (state.busy) "Refreshing" else "Refresh") }

        Text(
            "This tab only reads. It does not change your account.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.semantics {
                contentDescription = "This tab only reads. It does not change your account."
            }
        )
    }
}
