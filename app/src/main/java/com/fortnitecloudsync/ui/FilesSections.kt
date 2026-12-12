package com.fortnitecloudsync.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** The one switch on the Files tab: hide the restricted files, or list them all. */
@Composable
internal fun HideRestrictedRow(
    filterRestricted: Boolean,
    onToggle: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .semantics {
                contentDescription = "Hide restricted files, " +
                    (if (filterRestricted) {
                        "on. Switch and UUID files are hidden."
                    } else {
                        "off. Every file is listed."
                    })
            },
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column {
            Text("Hide restricted files", style = MaterialTheme.typography.bodyMedium)
            Text(
                if (filterRestricted) {
                    "On. Switch and UUID files are hidden."
                } else {
                    "Off. Every file is listed."
                },
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Switch(
            checked = filterRestricted,
            onCheckedChange = onToggle
        )
    }
}

/** The read-only activity log at the bottom of the Files tab, with its copy button. */
@Composable
internal fun ActivityLogCard(
    messages: List<String>,
    listState: LazyListState
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(150.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Column(modifier = Modifier.padding(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "Activity log. Newest last.",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold
                )
                CopyLogButton(messages = messages)
            }
            Spacer(Modifier.height(4.dp))
            LazyColumn(
                state = listState,
                modifier = Modifier.weight(1f)
            ) {
                items(messages) { message ->
                    Text(
                        text = message,
                        fontFamily = FontFamily.Monospace,
                        fontSize = 10.sp,
                        color = when {
                            message.contains("❌") || message.contains("error", ignoreCase = true) -> MaterialTheme.colorScheme.error
                            message.contains("✅") || message.contains("succeeded") || message.contains("successful") -> MaterialTheme.colorScheme.primary
                            message.contains("⬇️") || message.contains("⬆️") || message.contains("🗑️") -> MaterialTheme.colorScheme.tertiary
                            else -> MaterialTheme.colorScheme.onSurfaceVariant
                        },
                        lineHeight = 14.sp
                    )
                }
            }
        }
    }
}
