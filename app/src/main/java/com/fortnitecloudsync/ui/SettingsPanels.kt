package com.fortnitecloudsync.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.fortnitecloudsync.data.AppSettings
import com.fortnitecloudsync.data.CountdownSetting
import com.fortnitecloudsync.data.ResultDetail
import com.fortnitecloudsync.data.Wording

/**
 * The Settings tab: the countdown switch, the game's own settings, the app's
 * settings, the usual mode and the account.
 *
 * Mode and account keep their screens, so nothing was lost when the tab bar
 * changed. They open here, with a Back button, and they never cover another tab.
 */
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
    var extra by remember { mutableStateOf("") }
    when {
        extra == MODE_SCREEN && state.settingsPane == SettingsPane.CHOICE ->
            SettingsSubScreen("Your mode", onBack = { extra = "" }) { ModeTab(state, actions) }

        extra == ACCOUNT_SCREEN && state.settingsPane == SettingsPane.CHOICE ->
            SettingsSubScreen("Account", onBack = { extra = "" }) { AccountTab(state, actions) }

        else -> when (state.settingsPane) {
            SettingsPane.APP -> AppSettingsTab(state, actions)
            SettingsPane.FORTNITE -> FortniteSettingsTab(state, actions)
            SettingsPane.CHOICE -> SettingsChoiceTab(
                actions = actions,
                onMode = { extra = MODE_SCREEN },
                onAccount = { extra = ACCOUNT_SCREEN }
            )
        }
    }
}

private const val MODE_SCREEN = "mode"
private const val ACCOUNT_SCREEN = "account"

@Composable
private fun SettingsSubScreen(title: String, onBack: () -> Unit, content: @Composable () -> Unit) {
    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            TextButton(
                onClick = onBack,
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .semantics { contentDescription = "Back to settings" }
            ) { Text("Back") }
            Spacer(Modifier.padding(horizontal = 4.dp))
            Text(
                title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier
                    .padding(start = 8.dp)
                    .semantics { heading() }
            )
        }
        content()
    }
}

@Composable
private fun SettingsChoiceTab(
    actions: ShellActions,
    onMode: () -> Unit,
    onAccount: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            "Settings",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.semantics { heading() }
        )

        CountdownSwitch()

        Text(
            "Fortnite settings changes the game's own settings. App settings changes " +
                "how this app speaks and behaves. Your mode switches the mode you use. " +
                "Account shows your sign-in and the way out.",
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
        Button(
            onClick = onMode,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 64.dp)
                .semantics { contentDescription = "Your mode. Choose the mode you play." }
        ) { Text("Your mode") }
        Button(
            onClick = onAccount,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 64.dp)
                .semantics { contentDescription = "Account. Your sign-in, version and sign out." }
        ) { Text("Account") }
    }
}

/**
 * The one countdown switch, on by default. The switch says its state in words, so
 * TalkBack reads "on" or "off" with the name.
 */
@Composable
private fun CountdownSwitch() {
    val context = LocalContext.current
    var on by remember { mutableStateOf(CountdownSetting.isOn(context)) }
    val stateWord = if (on) "on" else "off"

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                "Countdown speech",
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                "Say how many players are left in your match, at fixed counts.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                stateWord,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Switch(
            checked = on,
            onCheckedChange = { checked ->
                on = checked
                CountdownSetting.setOn(context, checked)
            },
            modifier = Modifier
                .heightIn(min = 48.dp)
                .semantics {
                    contentDescription = "Countdown speech"
                    stateDescription = stateWord
                }
        )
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
            modifier = Modifier.semantics { contentDescription = "Back to the settings list" }
        ) { Text("Back") }
        Text(
            "Fortnite settings",
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.semantics { heading() }
        )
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
                modifier = Modifier.semantics { contentDescription = "Back to the settings list" }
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
