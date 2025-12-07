package com.example.erdytv.ui.settings

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.foundation.clickable
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.tv.foundation.lazy.list.TvLazyColumn
import androidx.tv.foundation.lazy.list.items
import com.example.erdytv.data.local.entity.BlockedItem
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.tv.material3.*
import androidx.compose.material3.CircularProgressIndicator
import com.example.erdytv.ui.common.AppBackground

@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
fun TvSettingsScreen(
    viewModel: SettingsViewModel = hiltViewModel(),
    onBack: () -> Unit = {},
    uiMessage: String? = null,
    onClearMessage: () -> Unit = {}
) {
    val playlistUrl by viewModel.playlistUrl.collectAsState()
    val bufferingDuration by viewModel.bufferingDuration.collectAsState()
    val blockedItems by viewModel.blockedItems.collectAsState()
    var urlInput by remember { mutableStateOf(playlistUrl) }

    // Update input when playlistUrl changes from DataStore
    LaunchedEffect(playlistUrl) {
        urlInput = playlistUrl
    }

    if (uiMessage != null) {
        androidx.compose.material3.AlertDialog(
            onDismissRequest = onClearMessage,
            title = { Text("Notice") },
            text = { Text(uiMessage) },
            confirmButton = {
                androidx.compose.material3.Button(onClick = onClearMessage) {
                    Text("OK")
                }
            }
        )
    }

    AppBackground {
        Row(modifier = Modifier.fillMaxSize()) {
            // Left Column: Settings
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .padding(32.dp),
                verticalArrangement = Arrangement.Center
            ) {
                Text("Settings", style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.onSurface)
                Spacer(modifier = Modifier.height(24.dp))
                
                // Back Button
                Button(onClick = onBack) {
                    Text("Back to Home")
                }
                
                Spacer(modifier = Modifier.height(24.dp))

                Text("Playlist URL", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                Spacer(modifier = Modifier.height(8.dp))
                
                // Note: TextField is not fully optimized for TV D-Pad in standard Compose, 
                // but we use standard Material3 TextField here. 
                // In a real TV app, we might need a custom keyboard or input dialog.
                androidx.compose.material3.OutlinedTextField(
                    value = urlInput,
                    onValueChange = { urlInput = it },
                    label = { Text("M3U URL") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    colors = androidx.compose.material3.OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = com.example.erdytv.ui.theme.TextGrey,
                        focusedLabelColor = MaterialTheme.colorScheme.primary,
                        unfocusedLabelColor = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                )
                
                Spacer(modifier = Modifier.height(16.dp))
                
                Button(onClick = { viewModel.savePlaylistUrl(urlInput) }) {
                    Text("Save URL")
                }

                Spacer(modifier = Modifier.height(32.dp))

                Text("Buffering Duration", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                Spacer(modifier = Modifier.height(16.dp))
                
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    val options = listOf(300, 1000, 1500, 3000, 5000)
                    options.forEach { duration ->
                        Button(
                            onClick = { viewModel.saveBufferingDuration(duration) },
                            colors = ButtonDefaults.colors(
                                containerColor = if (bufferingDuration == duration) 
                                    MaterialTheme.colorScheme.primary 
                                else MaterialTheme.colorScheme.surfaceVariant
                            )
                        ) {
                            com.example.erdytv.ui.common.AutoResizingText("${duration}ms")
                        }
                    }
                }
            }
            
            // Right Column: Blocked Items
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .padding(32.dp)
            ) {
                Text("Blocked Items", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                Spacer(modifier = Modifier.height(16.dp))
                
                var showManageCategories by remember { mutableStateOf(false) }
                Button(onClick = { showManageCategories = true }) {
                    com.example.erdytv.ui.common.AutoResizingText("Manage Categories")
                }
                
                if (showManageCategories) {
                    TvManageCategoriesDialog(
                        viewModel = viewModel,
                        onDismiss = { showManageCategories = false }
                    )
                }
                
                Spacer(modifier = Modifier.height(16.dp))
                
                if (blockedItems.isEmpty()) {
                    Text("No blocked items.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                } else {
                    TvLazyColumn(modifier = Modifier.weight(1f)) {
                        items(blockedItems) { item ->
                            ListItem(
                                selected = false,
                                onClick = {},
                                headlineContent = { Text(item.id, color = MaterialTheme.colorScheme.onSurface) },
                                supportingContent = { Text(item.type, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant) },
                                trailingContent = {
                                    Button(onClick = { viewModel.unblockItem(item.id) }) {
                                        Text("Unblock")
                                    }
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
fun TvManageCategoriesDialog(
    viewModel: SettingsViewModel,
    onDismiss: () -> Unit
) {
    val allCategories by viewModel.allCategories.collectAsState()
    val blockedItems by viewModel.blockedItems.collectAsState()
    var isReorderMode by remember { mutableStateOf(false) }
    
    val blockedCategoryNames = remember(blockedItems) {
        blockedItems.filter { it.type == "CATEGORY" }.map { it.id }.toSet()
    }

    androidx.compose.material3.AlertDialog(
        onDismissRequest = onDismiss,
        title = { 
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Manage Categories")
                androidx.compose.material3.TextButton(onClick = { isReorderMode = !isReorderMode }) {
                    Text(if (isReorderMode) "Done Sorting" else "Reorder")
                }
            }
        },
        text = {
            Column(modifier = Modifier.heightIn(max = 300.dp)) {
                Text(
                    if (isReorderMode) "Use buttons to reorder." else "Uncheck to block.", 
                    style = MaterialTheme.typography.bodyMedium
                )
                Spacer(modifier = Modifier.height(8.dp))
                
                val isLoading by viewModel.isLoading.collectAsState()
                
                if (isLoading) {
                    Box(modifier = Modifier.fillMaxWidth().height(150.dp), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }
                } else {
                    // Use standard LazyColumn for Dialog content
                    androidx.compose.foundation.lazy.LazyColumn {
                        itemsIndexed(allCategories) { index, categoryName ->
                            val isBlocked = blockedCategoryNames.contains(categoryName)
                            val isVisible = !isBlocked
                            
                            androidx.compose.material3.ListItem(
                                headlineContent = { Text(categoryName) },
                                leadingContent = {
                                    if (!isReorderMode) {
                                        androidx.compose.material3.Checkbox(
                                            checked = isVisible,
                                            onCheckedChange = { checked ->
                                                viewModel.toggleCategoryBlock(categoryName, !checked)
                                            }
                                        )
                                    }
                                },
                                trailingContent = {
                                    if (isReorderMode) {
                                        Row {
                                            androidx.compose.material3.IconButton(
                                                onClick = { viewModel.moveCategory(index, index - 1) },
                                                enabled = index > 0
                                            ) {
                                                Icon(Icons.Default.KeyboardArrowUp, contentDescription = "Up")
                                            }
                                            androidx.compose.material3.IconButton(
                                                onClick = { viewModel.moveCategory(index, index + 1) },
                                                enabled = index < allCategories.size - 1
                                            ) {
                                                Icon(Icons.Default.KeyboardArrowDown, contentDescription = "Down")
                                            }
                                        }
                                    }
                                },
                                modifier = Modifier.clickable(enabled = !isReorderMode) { 
                                    viewModel.toggleCategoryBlock(categoryName, !isVisible) 
                                }
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = onDismiss) {
                Text("Done")
            }
        }
    )
}
