package com.fortnitecloudsync.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp

@Composable
internal fun AccountTab(state: AppState, actions: ShellActions) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            "Signed in as ${state.accountLabel.ifBlank { "your Epic account" }}",
            style = MaterialTheme.typography.titleMedium
        )
        Text(state.cloudStatus, style = MaterialTheme.typography.bodyLarge)
        Text("App version ${state.appVersion}", style = MaterialTheme.typography.bodyLarge)
        Notice(state.notice)
        Button(
            onClick = actions.addShortcut,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 56.dp)
                .semantics {
                    contentDescription = "Add a home screen shortcut to switch your usual mode"
                }
        ) { Text("Add a home screen shortcut") }
        Button(
            onClick = actions.signOut,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 56.dp)
                .semantics { contentDescription = "Sign out of your Epic account" }
        ) { Text("Sign out") }
    }
}
