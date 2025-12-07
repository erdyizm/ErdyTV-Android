package com.example.erdytv.ui.settings

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.foundation.clickable
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import com.example.erdytv.data.local.entity.BlockedItem
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.erdytv.ui.common.AppBackground

@Composable
fun SettingsScreen(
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
        AlertDialog(
            onDismissRequest = onClearMessage,
            title = { Text("Notice") },
            text = { Text(uiMessage) },
            confirmButton = {
                Button(onClick = onClearMessage) {
                    Text("OK")
                }
            }
        )
    }

    AppBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
        ) {
            // Header with Back Button
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) {
                    Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = MaterialTheme.colorScheme.onSurface)
                }
                Spacer(modifier = Modifier.width(8.dp))
                Text("Settings", style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.onSurface)
            }
            
            Spacer(modifier = Modifier.height(24.dp))

            // Playlist URL Section
            Text("Playlist URL", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(
                value = urlInput,
                onValueChange = { urlInput = it },
                label = { Text("M3U URL") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                    focusedLabelColor = MaterialTheme.colorScheme.primary,
                    unfocusedLabelColor = MaterialTheme.colorScheme.onSurfaceVariant
                )
            )
            Spacer(modifier = Modifier.height(16.dp))
            Button(
                onClick = { viewModel.savePlaylistUrl(urlInput) },
                modifier = Modifier.align(Alignment.End)
            ) {
                Text("Save URL")
            }

            Spacer(modifier = Modifier.height(24.dp))
            Divider(color = MaterialTheme.colorScheme.outlineVariant)
            Spacer(modifier = Modifier.height(24.dp))

            // Buffering Settings
            Text("Buffering Duration (ms)", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
            Spacer(modifier = Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                val options = listOf(300, 1000, 1500, 3000, 5000)
                options.forEach { duration ->
                    FilterChip(
                        selected = bufferingDuration == duration,
                        onClick = { viewModel.saveBufferingDuration(duration) },
                        label = { com.example.erdytv.ui.common.AutoResizingText("${duration}ms") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
            Divider(color = MaterialTheme.colorScheme.outlineVariant)
            Spacer(modifier = Modifier.height(24.dp))

            // Blocked Items Section
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Blocked Items", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                
                var showManageCategories by remember { mutableStateOf(false) }
                Button(onClick = { showManageCategories = true }) {
                    com.example.erdytv.ui.common.AutoResizingText("Manage Categories")
                }
                
                if (showManageCategories) {
                    ManageCategoriesDialog(
                        viewModel = viewModel,
                        onDismiss = { showManageCategories = false }
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(8.dp))
            
            if (blockedItems.isEmpty()) {
                Text("No blocked items.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            } else {
                LazyColumn(modifier = Modifier.weight(1f)) {
                    items(blockedItems) { item ->
                        ListItem(
                            headlineContent = { Text(item.id, color = MaterialTheme.colorScheme.onSurface) },
                            supportingContent = { Text(item.type, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant) },
                            trailingContent = {
                                Button(onClick = { viewModel.unblockItem(item.id) }) {
                                    Text("Unblock")
                                }
                            },
                            colors = ListItemDefaults.colors(containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.5f))
                        )
                        Divider(color = MaterialTheme.colorScheme.outlineVariant)
                    }
                }
            }
        }
    }
}

@Composable
fun ManageCategoriesDialog(
    viewModel: SettingsViewModel,
    onDismiss: () -> Unit
) {
    val allCategories by viewModel.allCategories.collectAsState()
    val blockedItems by viewModel.blockedItems.collectAsState()
    var isReorderMode by remember { mutableStateOf(false) }
    
    // Calculate blocked category names for easy lookup
    val blockedCategoryNames = remember(blockedItems) {
        blockedItems.filter { it.type == "CATEGORY" }.map { it.id }.toSet()
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { 
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Manage Categories")
                TextButton(onClick = { isReorderMode = !isReorderMode }) {
                    Text(if (isReorderMode) "Done Sorting" else "Reorder")
                }
            }
        },
        text = {
            Column(modifier = Modifier.heightIn(max = 400.dp)) {
                Text(
                    if (isReorderMode) "Use arrows to reorder." else "Uncheck to block a category.", 
                    style = MaterialTheme.typography.bodyMedium
                )
                Spacer(modifier = Modifier.height(8.dp))
                Divider()
                
                val isLoading by viewModel.isLoading.collectAsState()
                
                if (isLoading) {
                    Box(modifier = Modifier.fillMaxWidth().height(200.dp), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }
                } else {
                    LazyColumn {
                        itemsIndexed(allCategories) { index, categoryName ->
                            val isBlocked = blockedCategoryNames.contains(categoryName)
                            val isVisible = !isBlocked
                            
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable(enabled = !isReorderMode) { 
                                        viewModel.toggleCategoryBlock(categoryName, !isBlocked) 
                                    }
                                    .padding(vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                if (isReorderMode) {
                                    // Reorder Controls
                                    IconButton(
                                        onClick = { viewModel.moveCategory(index, index - 1) },
                                        enabled = index > 0
                                    ) {
                                        Icon(Icons.Default.KeyboardArrowUp, contentDescription = "Move Up")
                                    }
                                    IconButton(
                                        onClick = { viewModel.moveCategory(index, index + 1) },
                                        enabled = index < allCategories.size - 1
                                    ) {
                                        Icon(Icons.Default.KeyboardArrowDown, contentDescription = "Move Down")
                                    }
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(categoryName)
                                } else {
                                    // Block/Unblock Controls
                                    Checkbox(
                                        checked = isVisible,
                                        onCheckedChange = { checked ->
                                            viewModel.toggleCategoryBlock(categoryName, !checked)
                                        }
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(categoryName)
                                }
                            }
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
