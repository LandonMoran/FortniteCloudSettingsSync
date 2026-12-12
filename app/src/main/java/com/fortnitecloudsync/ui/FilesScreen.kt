package com.fortnitecloudsync.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.ExitToApp
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.BottomAppBar
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Divider
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.fortnitecloudsync.data.model.CloudFile

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FilesScreen(
    state: AppState,
    onRefresh: () -> Unit,
    onFilterToggle: (Boolean) -> Unit,
    onSelectFile: (CloudFile?) -> Unit,
    onDownload: (CloudFile) -> Unit,
    onDownloadAll: () -> Unit,
    onUpload: () -> Unit,
    onEditSettings: (String) -> Unit,
    onDelete: (CloudFile) -> Unit,
    onLogout: () -> Unit,
    formatSize: (Long) -> String,
    formatDate: (String?) -> String
) {
    var showDeleteDialog by remember { mutableStateOf(false) }
    var showSettingsDialog by remember { mutableStateOf(false) }
    val logListState = rememberLazyListState()
    // The account's settings files: ClientSettings.Sav plus the one a console keeps.
    val settingsFiles = state.cloudFiles.filter { MainViewModel.isSettingsFile(it.uniqueFilename) }

    LaunchedEffect(state.statusMessages.size) {
        if (state.statusMessages.isNotEmpty()) {
            logListState.animateScrollToItem(state.statusMessages.size - 1)
        }
    }

    if (showSettingsDialog) {
        SettingsFilePickerDialog(
            files = settingsFiles,
            onEdit = { name ->
                showSettingsDialog = false
                onEditSettings(name)
            },
            onClose = { showSettingsDialog = false }
        )
    }

    val selected = state.selectedFile
    if (showDeleteDialog && selected != null) {
        DeleteFileDialog(
            file = selected,
            onDelete = {
                showDeleteDialog = false
                onDelete(selected)
            },
            onClose = { showDeleteDialog = false }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Your files. From your Epic account.") },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary,
                    actionIconContentColor = MaterialTheme.colorScheme.onPrimary
                ),
                actions = {
                    if (settingsFiles.isNotEmpty()) {
                        IconButton(
                            onClick = {
                                if (settingsFiles.size == 1) {
                                    onEditSettings(settingsFiles.first().uniqueFilename)
                                } else {
                                    showSettingsDialog = true
                                }
                            }
                        ) {
                            Icon(Icons.Default.Settings, contentDescription = "Edit a settings file")
                        }
                    }
                    if (state.isLoading) {
                        CircularProgressIndicator(
                            modifier = Modifier
                                .size(24.dp)
                                .padding(end = 16.dp),
                            color = MaterialTheme.colorScheme.onPrimary,
                            strokeWidth = 2.dp
                        )
                    } else {
                        IconButton(onClick = onRefresh) {
                            Icon(Icons.Default.Refresh, contentDescription = "Refresh your file list")
                        }
                    }
                    IconButton(onClick = onLogout) {
                        Icon(Icons.Default.ExitToApp, contentDescription = "Sign out of Epic")
                    }
                }
            )
        },
        bottomBar = {
            BottomAppBar(
                actions = {
                    IconButton(
                        onClick = onDownloadAll,
                        enabled = state.cloudFiles.isNotEmpty() && !state.isLoading
                    ) {
                        Icon(
                            Icons.Default.CloudDownload,
                            contentDescription = "Download every file to this phone"
                        )
                    }
                    IconButton(
                        onClick = { state.selectedFile?.let { showDeleteDialog = true } },
                        enabled = state.selectedFile != null && !state.isLoading
                    ) {
                        Icon(
                            Icons.Default.Delete,
                            contentDescription = "Delete the selected file. Asks first.",
                            tint = if (state.selectedFile != null) MaterialTheme.colorScheme.error
                            else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                floatingActionButton = {
                    FloatingActionButton(onClick = { if (!state.isLoading) onUpload() }) {
                        Icon(Icons.Default.CloudUpload, contentDescription = "Upload settings files")
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Spacer(Modifier.height(8.dp))

            HideRestrictedRow(
                filterRestricted = state.filterRestricted,
                onToggle = onFilterToggle
            )

            Divider()

            // File count header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${state.cloudFiles.size} " +
                        "file${if (state.cloudFiles.size != 1) "s" else ""} in your Epic account",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                state.selectedFile?.let {
                    Text(
                        text = "Selected file: ${it.uniqueFilename}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f).padding(start = 8.dp)
                    )
                }
            }

            // Files list
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                if (state.cloudFiles.isEmpty() && !state.isLoading) {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(32.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(
                                    Icons.Default.CloudDownload,
                                    contentDescription = null,
                                    modifier = Modifier.size(48.dp),
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Spacer(Modifier.height(8.dp))
                                Text(
                                    "No files in your Epic account.",
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
                items(state.cloudFiles, key = { it.uniqueFilename }) { file ->
                    val isSelected = state.selectedFile == file
                    FileRow(
                        file = file,
                        isSelected = isSelected,
                        formatSize = formatSize,
                        formatDate = formatDate,
                        onClick = { onSelectFile(if (isSelected) null else file) },
                        onDownload = onDownload
                    )
                }
            }

            Divider()

            ActivityLogCard(messages = state.statusMessages, listState = logListState)

            Spacer(Modifier.height(4.dp))
        }
    }
}
