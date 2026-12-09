package com.fortnitecloudsync.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Divider
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.fortnitecloudsync.data.model.FortniteSetting
import java.util.Locale
import kotlin.math.exp
import kotlin.math.ln

/**
 * Fortnite's own settings menu, read from the account's ClientSettings.Sav.
 *
 * Settings are grouped in the game's tabs and sections. Tapping one opens its
 * choices; every change stays in a draft until "Save to Fortnite" uploads it to
 * Epic's cloud storage, so nothing changes for the player before they confirm.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    state: AppState,
    onBack: () -> Unit,
    onApply: (String, String) -> Unit,
    onDiscard: () -> Unit,
    onSave: () -> Unit
) {
    var search by remember { mutableStateOf("") }
    var chosenTab by remember { mutableStateOf("") }
    var editing by remember { mutableStateOf<FortniteSetting?>(null) }
    var showSaveDialog by remember { mutableStateOf(false) }

    val tabs = state.settingsTabs
    val activeTab = tabs.firstOrNull { it.name == chosenTab } ?: tabs.firstOrNull()
    val query = search.trim()
    val results = remember(query, tabs) {
        if (query.isBlank()) {
            emptyList()
        } else {
            tabs.flatMap { tab ->
                tab.groups.flatMap { group -> group.settings.map { setting -> tab.name to setting } }
            }.filter { (tabName, setting) ->
                setting.label.contains(query, ignoreCase = true) ||
                    setting.description.contains(query, ignoreCase = true) ||
                    tabName.contains(query, ignoreCase = true)
            }
        }
    }

    editing?.let { setting ->
        when (setting.kind) {
            "choice" -> ChoiceSettingDialog(
                setting = setting,
                onApply = onApply,
                onDismiss = { editing = null }
            )

            "number" -> NumberSettingDialog(
                setting = setting,
                onApply = onApply,
                onDismiss = { editing = null }
            )

            else -> TextSettingDialog(setting = setting, onDismiss = { editing = null })
        }
    }

    if (showSaveDialog) {
        AlertDialog(
            onDismissRequest = { showSaveDialog = false },
            title = { Text("Save to Fortnite") },
            text = {
                Text(
                    "Save your changes to your Epic account? Close Fortnite first: while it runs, " +
                        "it uploads its own settings over yours. Fortnite uses these settings the next " +
                        "time it starts."
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showSaveDialog = false
                        onSave()
                    }
                ) { Text("Save") }
            },
            dismissButton = {
                TextButton(onClick = { showSaveDialog = false }) { Text("Cancel") }
            }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Fortnite settings") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back to files")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary,
                    navigationIconContentColor = MaterialTheme.colorScheme.onPrimary,
                    actionIconContentColor = MaterialTheme.colorScheme.onPrimary
                ),
                actions = {
                    if (state.isLoading) {
                        CircularProgressIndicator(
                            modifier = Modifier
                                .size(24.dp)
                                .padding(end = 16.dp),
                            color = MaterialTheme.colorScheme.onPrimary,
                            strokeWidth = 2.dp
                        )
                    }
                }
            )
        },
        bottomBar = {
            Surface(color = MaterialTheme.colorScheme.surface) {
                Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp)) {
                    Divider()
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = state.settingsStatus.ifBlank { "No unsaved changes." },
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 3,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(Modifier.height(4.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        TextButton(
                            onClick = onDiscard,
                            enabled = state.settingsChanges.isNotEmpty() && !state.isLoading
                        ) { Text("Discard changes") }
                        Spacer(Modifier.weight(1f))
                        Button(
                            onClick = { showSaveDialog = true },
                            enabled = state.settingsChanges.isNotEmpty() && !state.isLoading
                        ) { Text("Save to Fortnite") }
                    }
                }
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Spacer(Modifier.height(4.dp))

            OutlinedTextField(
                value = search,
                onValueChange = { search = it },
                label = { Text("Search settings") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .semantics { contentDescription = "Search settings" }
            )

            if (query.isBlank()) {
                LazyRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(tabs, key = { it.name }) { tab ->
                        FilterChip(
                            selected = tab.name == activeTab?.name,
                            onClick = { chosenTab = tab.name },
                            label = { Text(tab.name) },
                            modifier = Modifier.semantics { contentDescription = "Tab: ${tab.name}" }
                        )
                    }
                }
            }

            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                if (query.isBlank()) {
                    val tab = activeTab
                    if (tab == null) {
                        item {
                            Text(
                                "No settings loaded.",
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(vertical = 24.dp)
                            )
                        }
                    } else {
                        tab.groups.forEach { group ->
                            item(key = "heading-${group.heading}") {
                                SectionHeading(group.heading)
                            }
                            items(group.settings, key = { "${group.heading}/${it.id}" }) { setting ->
                                SettingRow(setting = setting, tabName = null) { editing = setting }
                            }
                        }
                    }
                } else if (results.isEmpty()) {
                    item {
                        Text(
                            "No settings match \"$query\".",
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(vertical = 24.dp)
                        )
                    }
                } else {
                    items(results, key = { it.second.id }) { result ->
                        SettingRow(setting = result.second, tabName = result.first) { editing = result.second }
                    }
                }
            }

            Spacer(Modifier.height(4.dp))
        }
    }
}

@Composable
private fun SectionHeading(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleSmall,
        fontWeight = FontWeight.SemiBold,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(top = 8.dp)
    )
}

@Composable
private fun SettingRow(
    setting: FortniteSetting,
    tabName: String?,
    onClick: () -> Unit
) {
    val valueText = when (setting.kind) {
        "choice" -> setting.choices.firstOrNull { it.value == setting.value }?.label ?: setting.value
        else -> if (setting.value.isBlank()) "Game default" else setting.value
    }
    val spoken = buildString {
        append(setting.label)
        append(", ")
        append(valueText)
        if (setting.changed) append(", changed")
        if (tabName != null) {
            append(", ")
            append(tabName)
        }
    }
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .clickable(onClick = onClick)
            .semantics { contentDescription = spoken },
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = setting.label,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = if (setting.changed) FontWeight.SemiBold else FontWeight.Normal,
                    modifier = Modifier.weight(1f)
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = if (setting.changed) "$valueText (changed)" else valueText,
                    style = MaterialTheme.typography.labelMedium,
                    color = if (setting.changed) MaterialTheme.colorScheme.tertiary
                    else MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            if (setting.showDescription && setting.description.isNotBlank()) {
                Text(
                    text = setting.description,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun ChoiceSettingDialog(
    setting: FortniteSetting,
    onApply: (String, String) -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(setting.label) },
        text = {
            Column {
                if (setting.showDescription && setting.description.isNotBlank()) {
                    Text(
                        text = setting.description,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(8.dp))
                }
                LazyColumn(modifier = Modifier.heightIn(max = 360.dp)) {
                    items(setting.choices, key = { it.value }) { choice ->
                        val selected = choice.value == setting.value
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .clickable {
                                    onApply(setting.id, choice.value)
                                    onDismiss()
                                }
                                .semantics {
                                    contentDescription = choice.label + if (selected) ", selected" else ""
                                },
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = selected,
                                onClick = {
                                    onApply(setting.id, choice.value)
                                    onDismiss()
                                }
                            )
                            Text(
                                text = choice.label,
                                style = MaterialTheme.typography.bodyMedium,
                                modifier = Modifier.padding(start = 8.dp)
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Close") }
        }
    )
}

@Composable
private fun NumberSettingDialog(
    setting: FortniteSetting,
    onApply: (String, String) -> Unit,
    onDismiss: () -> Unit
) {
    var text by remember(setting.id, setting.value) { mutableStateOf(setting.value) }
    // The game's own range for this number, as FA11y keeps it: mouse sensitivity runs from
    // 0.01 to 1000 percent in steps of 0.1, a volume from 0 to 100 in steps of 1. Numbers
    // with no real range (most of them) keep the plain box.
    val span = setting.max - setting.min
    val hasSlider = setting.min.isFinite() && setting.max.isFinite() &&
        span > 0 && span <= 1_000_000 && setting.step > 0
    // A range that wide is unreadable on a straight line, so it gets a curve: each equal
    // move of the slider changes the value by the same factor, and the low values keep room.
    val curved = hasSlider && setting.min > 0 && setting.max / setting.min >= 100
    fun format(value: Double): String =
        String.format(Locale.US, "%.${setting.decimals.coerceIn(0, 6)}f", value)
    fun snap(value: Double): Double {
        val stepped = setting.min + Math.round((value - setting.min) / setting.step) * setting.step
        return stepped.coerceIn(setting.min, setting.max)
    }
    fun position(value: Double): Float {
        val held = value.coerceIn(setting.min, setting.max)
        return if (curved) {
            (ln(held / setting.min) / ln(setting.max / setting.min)).toFloat()
        } else {
            ((held - setting.min) / span).toFloat()
        }
    }
    fun valueAt(at: Float): Double {
        val share = at.coerceIn(0f, 1f).toDouble()
        return if (curved) {
            setting.min * exp(share * ln(setting.max / setting.min))
        } else {
            setting.min + share * span
        }
    }
    var current by remember(setting.id, setting.value) {
        mutableStateOf(
            text.trim().toDoubleOrNull()
                ?: setting.gameDefault?.trim()?.toDoubleOrNull()
                ?: setting.min
        )
    }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(setting.label) },
        text = {
            Column {
                if (setting.showDescription && setting.description.isNotBlank()) {
                    Text(
                        text = setting.description,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(8.dp))
                }
                if (hasSlider) {
                    // Straight ranges step evenly; a curved one moves freely and then lands
                    // on the game's own steps.
                    val stops = if (!curved) (span / setting.step).toInt() - 1 else 0
                    Slider(
                        value = position(current),
                        onValueChange = { at ->
                            current = snap(valueAt(at))
                            text = format(current)
                        },
                        valueRange = 0f..1f,
                        steps = stops.coerceIn(0, 1000),
                        modifier = Modifier
                            .fillMaxWidth()
                            .semantics {
                                contentDescription =
                                    "${setting.label} slider, from ${format(setting.min)} to " +
                                        "${format(setting.max)}, now ${format(current)}"
                            }
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = format(setting.min),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = format(setting.max),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                }
                OutlinedTextField(
                    value = text,
                    onValueChange = { typed ->
                        text = typed
                        if (hasSlider) {
                            typed.trim().toDoubleOrNull()?.let { current = it.coerceIn(setting.min, setting.max) }
                        }
                    },
                    label = { Text(if (hasSlider) "Value (${format(setting.min)} to ${format(setting.max)})" else "Value") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = if (setting.decimals > 0) KeyboardType.Decimal else KeyboardType.Number
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .semantics { contentDescription = "${setting.label} value" }
                )
                if (setting.gameDefault != null) {
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "Game default: ${setting.gameDefault}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                TextButton(
                    onClick = {
                        onApply(setting.id, "default")
                        onDismiss()
                    }
                ) { Text("Use game default") }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    onApply(setting.id, text.trim().ifBlank { "default" })
                    onDismiss()
                }
            ) { Text("Set") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
private fun TextSettingDialog(
    setting: FortniteSetting,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(setting.label) },
        text = {
            Column {
                Text(
                    text = setting.value.ifBlank { "Not set." },
                    style = MaterialTheme.typography.bodyMedium
                )
                if (setting.showDescription && setting.description.isNotBlank()) {
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = setting.description,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Spacer(Modifier.height(8.dp))
                Text(
                    text = "This setting can't be edited here.",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Close") }
        }
    )
}
