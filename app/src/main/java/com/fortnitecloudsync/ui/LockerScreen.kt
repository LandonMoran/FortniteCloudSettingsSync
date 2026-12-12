package com.fortnitecloudsync.ui

import androidx.compose.foundation.clickable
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
import androidx.compose.ui.unit.dp
import com.fortnitecloudsync.data.LockerActions
import com.fortnitecloudsync.data.LockerItemLine
import com.fortnitecloudsync.data.LockerUiState

/** One spoken result line, the same shape as the shell's. */
@Composable
private fun LockerNotice(text: String) {
    if (text.isBlank()) return
    Text(
        text = text,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.tertiary,
        modifier = Modifier
            .fillMaxWidth()
            .semantics { contentDescription = text }
    )
}

/**
 * The Locker tab: nine slot groups, then one slot at a time.
 *
 * Every row is a plain button with a spoken label. A cosmetic is not
 * destructive, so equipping asks nothing. The names are the game's own file
 * names in plain words, and one line says so.
 */
@Composable
fun LockerTab(state: LockerUiState, actions: LockerActions) {
    val view = LocalView.current

    // Read the group and the presets the first time the tab is shown.
    LaunchedEffect(Unit) { actions.load() }

    LaunchedEffect(state.noticeId) {
        if (state.notice.isNotBlank()) view.announceForAccessibility(state.notice)
    }

    if (state.stylesFor != null) {
        StyleSection(state, actions)
        return
    }

    val kind = state.openKey
    if (kind == null) {
        LockerRoot(state, actions)
    } else {
        SlotScreen(state, actions)
    }
}

@Composable
private fun LockerRoot(state: LockerUiState, actions: LockerActions) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    if (state.busy) "Reading your locker." else "Your locker",
                    style = MaterialTheme.typography.titleSmall,
                    modifier = Modifier.weight(1f)
                )
                OutlinedButton(
                    onClick = actions.refresh,
                    enabled = !state.busy,
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .semantics { contentDescription = "Refresh your locker" }
                ) {
                    Icon(Icons.Filled.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.size(6.dp))
                    Text("Refresh")
                }
            }
        }
        item { LockerNotice(state.notice) }
        item {
            Text(
                "Names are the game's file names, said as words.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        items(state.slots, key = { it.key }) { slot ->
            val line = "${slot.label}: ${slot.equipped}"
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 64.dp)
                    .clickable { actions.openSlot(slot.key) }
                    .semantics { contentDescription = "$line. Open ${slot.label}." },
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(slot.label, style = MaterialTheme.typography.titleMedium)
                    Text(
                        slot.equipped,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        if (state.presets.isNotEmpty()) {
            item {
                Divider(modifier = Modifier.padding(vertical = 4.dp))
                Text(
                    "Saved presets",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.semantics { heading() }
                )
            }
            items(state.presets, key = { "preset-" + it.index }) { preset ->
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                    Text(
                        preset.name,
                        style = MaterialTheme.typography.bodyLarge,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedButton(
                        onClick = { actions.usePreset(preset.index) },
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .semantics { contentDescription = "Use this preset. ${preset.name}" }
                    ) { Text("Use this preset") }
                }
            }
        }
    }
}

@Composable
private fun SlotScreen(state: LockerUiState, actions: LockerActions) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item {
            TextButton(
                onClick = actions.closeSlot,
                modifier = Modifier.semantics { contentDescription = "Back to all slots" }
            ) { Text("Back to all slots") }
        }
        item {
            Text(
                state.openLabel,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.semantics { heading() }
            )
        }
        item {
            Text(
                "Currently: ${state.openEquipped}",
                style = MaterialTheme.typography.bodyLarge,
                modifier = Modifier.semantics { contentDescription = "Currently: ${state.openEquipped}" }
            )
        }

        if (state.rows.isNotEmpty()) {
            item {
                Text(
                    "Pick a row, then pick an item for it.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            items(state.rows.indices.toList(), key = { "row-" + it }) { index ->
                val label = state.rows[index]
                val selected = state.row == index
                val modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 56.dp)
                    .semantics {
                        contentDescription = label + if (selected) ", selected" else ""
                    }
                if (selected) {
                    Button(onClick = { actions.pickRow(index) }, modifier = modifier) { Text(label) }
                } else {
                    OutlinedButton(onClick = { actions.pickRow(index) }, modifier = modifier) { Text(label) }
                }
            }
        }

        item {
            OutlinedTextField(
                value = state.query,
                onValueChange = actions.query,
                label = { Text("Search what you own") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .semantics { contentDescription = "Search what you own" }
            )
        }
        item { LockerNotice(state.notice) }

        if (state.itemsBusy) {
            item { Text("Reading what you own. This can take a moment.", style = MaterialTheme.typography.bodyMedium) }
        }
        if (state.archivedCount > 0) {
            item {
                OutlinedButton(
                    onClick = actions.unarchiveAll,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 56.dp)
                        .semantics {
                            contentDescription = "Unarchive all ${state.archivedCount} archived items"
                        }
                ) { Text("Unarchive all ${state.archivedCount} archived items") }
            }
        }
        if (!state.itemsBusy && state.items.isEmpty() && state.query.isNotBlank()) {
            item {
                Text(
                    "Nothing you own matches \"${state.query}\".",
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        items(state.items, key = { it.templateId }) { item ->
            ItemRow(item, actions)
        }
    }
}

@Composable
private fun ItemRow(item: LockerItemLine, actions: LockerActions) {
    val spoken = item.name + if (item.archived) ", archived" else ""
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .semantics { contentDescription = spoken },
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(
                if (item.archived) "${item.name}, archived" else item.name,
                style = MaterialTheme.typography.bodyLarge
            )
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = { actions.equip(item.templateId) },
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .semantics { contentDescription = "Equip ${item.name}" }
                ) { Text("Equip") }
                if (item.hasStyles) {
                    OutlinedButton(
                        onClick = { actions.openStyles(item.templateId) },
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .semantics { contentDescription = "Styles for ${item.name}" }
                    ) { Text("Styles") }
                }
                if (item.archived) {
                    OutlinedButton(
                        onClick = { actions.unarchive(item.templateId) },
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .semantics { contentDescription = "Unarchive ${item.name}" }
                    ) { Text("Unarchive") }
                }
            }
        }
    }
}

/** The style choices for one item. One plain button per owned style tag. */
@Composable
private fun StyleSection(state: LockerUiState, actions: LockerActions) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item {
            TextButton(
                onClick = actions.closeStyles,
                modifier = Modifier.semantics { contentDescription = "Back to the item list" }
            ) { Text("Back to the item list") }
        }
        item {
            Text(
                "Styles for ${state.stylesForName}",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.semantics {
                    heading()
                    liveRegion = LiveRegionMode.Polite
                }
            )
        }
        items(state.styles, key = { it.channel + "|" + it.tag }) { style ->
            val label = "${style.channel}: ${style.tag}" + if (style.selected) ", on" else ""
            val modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 56.dp)
                .semantics { contentDescription = label }
            if (style.selected) {
                Button(onClick = { actions.chooseStyle(style.channel, style.tag) }, modifier = modifier) {
                    Text(label)
                }
            } else {
                OutlinedButton(onClick = { actions.chooseStyle(style.channel, style.tag) }, modifier = modifier) {
                    Text(label)
                }
            }
        }
    }
}
