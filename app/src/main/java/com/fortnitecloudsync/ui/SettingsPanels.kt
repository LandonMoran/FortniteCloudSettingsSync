package com.fortnitecloudsync.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.fortnitecloudsync.data.AppSettings
import com.fortnitecloudsync.data.ResultDetail
import com.fortnitecloudsync.data.Wording

@Composable
internal fun SettingsRoot(state: AppState, actions: ShellActions) {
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
