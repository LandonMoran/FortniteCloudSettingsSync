package com.fortnitecloudsync.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.fortnitecloudsync.data.ProgressActions
import com.fortnitecloudsync.data.ProgressUiState
import com.fortnitecloudsync.data.QuestLine

/**
 * The Progress tab: the level, the XP, the account level, the season, and every
 * quest.
 *
 * The XP is the number Epic keeps inside the current level. There is no line
 * about the next level, because Epic publishes no such number.
 */
@Composable
fun ProgressTab(state: ProgressUiState, actions: ProgressActions) {
    val view = LocalView.current

    LaunchedEffect(Unit) { actions.load() }
    LaunchedEffect(state.noticeId) {
        if (state.notice.isNotBlank()) view.announceForAccessibility(state.notice)
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    if (state.busy) "Reading your progress." else "Progress",
                    style = MaterialTheme.typography.titleSmall,
                    modifier = Modifier
                        .weight(1f)
                        .semantics { heading() }
                )
                OutlinedButton(
                    onClick = actions.refresh,
                    enabled = !state.busy,
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .semantics { contentDescription = "Refresh your progress" }
                ) {
                    Icon(Icons.Filled.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.size(6.dp))
                    Text("Refresh")
                }
            }
        }

        item { Notice(state.notice) }

        item { StatLine(state.levelText) }
        item { StatLine(state.xpText) }
        item { StatLine(state.accountLevelText) }
        item { StatLine(state.seasonText) }
        item { StatLine(state.winsText) }

        if (state.loaded && state.quests.isNotEmpty()) {
            item {
                Divider(modifier = Modifier.padding(vertical = 4.dp))
                Text(
                    "Quests",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.semantics { heading() }
                )
            }
            items(state.quests, key = { it.templateId }) { quest ->
                QuestRow(quest, actions)
            }
        }
    }
}

@Composable
private fun StatLine(text: String) {
    if (text.isBlank()) return
    Text(
        text = text,
        style = MaterialTheme.typography.bodyLarge,
        modifier = Modifier.semantics { contentDescription = text }
    )
}

@Composable
private fun QuestRow(quest: QuestLine, actions: ProgressActions) {
    // The words are read the first time this row is shown.
    LaunchedEffect(quest.templateId) { actions.questText(quest.templateId) }
    val spoken = quest.label + ", " + quest.progressText + if (quest.claimed) ", claimed" else ""
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 64.dp)
            .clickable { actions.openQuest(quest.templateId) }
            .semantics { contentDescription = "$spoken. Read this quest." },
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(quest.label, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold)
            Text(
                quest.progressText + if (quest.claimed) ", claimed" else "",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
