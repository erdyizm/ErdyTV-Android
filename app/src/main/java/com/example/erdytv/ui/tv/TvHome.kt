package com.example.erdytv.ui.tv

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Settings
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.tv.foundation.lazy.list.TvLazyColumn
import androidx.tv.foundation.lazy.list.items
import androidx.tv.material3.*
import androidx.compose.material3.CircularProgressIndicator
import com.example.erdytv.data.model.Channel
import com.example.erdytv.domain.model.ChannelItem
import com.example.erdytv.ui.main.MainViewModel
import com.example.erdytv.ui.player.PlayerViewModel
import com.example.erdytv.ui.player.VideoPlayer
import com.example.erdytv.ui.settings.TvSettingsScreen
import com.example.erdytv.ui.common.SystemBarsVisibility
import com.example.erdytv.ui.common.AppBackground
import com.example.erdytv.ui.common.TvChannelCard

@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
fun TvHome(
    mainViewModel: MainViewModel = hiltViewModel(),
    playerViewModel: PlayerViewModel = hiltViewModel()
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    var selectedChannel by remember { mutableStateOf<Channel?>(null) }
    val categories by mainViewModel.categories.collectAsState()
    val selectedCategory by mainViewModel.selectedCategory.collectAsState()

    val channelItems by mainViewModel.channelItems.collectAsState()
    val isLoading by mainViewModel.isLoading.collectAsState()
    val error by mainViewModel.error.collectAsState()
    val uiMessage by mainViewModel.uiMessage.collectAsState()

    // Redirect to Settings if there is a UI message (e.g. empty URL or error)
    LaunchedEffect(uiMessage) {
        if (uiMessage != null) {
            selectedTab = 1
        }
    }

    // Load dummy playlist for demo if empty
    LaunchedEffect(Unit) {
        if (categories.isEmpty()) {
             // In a real app, this would come from settings or user input
        }
    }

    var isFullScreen by remember { mutableStateOf(false) }

    // Hide system bars when in full screen
    // FocusRequester for the player to capture key events in fullscreen
    val playerFocusRequester = remember { androidx.compose.ui.focus.FocusRequester() }

    // Back Handler
    var showExitDialog by remember { mutableStateOf(false) }
    val context = androidx.compose.ui.platform.LocalContext.current
    
    androidx.activity.compose.BackHandler(enabled = true) {
        if (isFullScreen) {
            isFullScreen = false
        } else {
            showExitDialog = true
        }
    }

    if (showExitDialog) {
        androidx.compose.material3.AlertDialog(
            onDismissRequest = { showExitDialog = false },
            title = { Text("Exit App") },
            text = { Text("Are you sure you want to exit ErdyTV?") },
            confirmButton = {
                androidx.compose.material3.TextButton(
                    onClick = {
                        showExitDialog = false
                        (context as? android.app.Activity)?.finish()
                    }
                ) {
                    Text("Yes")
                }
            },
            dismissButton = {
                androidx.compose.material3.TextButton(onClick = { showExitDialog = false }) {
                    Text("No")
                }
            }
        )
    }

    // Hide system bars when in full screen
    SystemBarsVisibility(visible = !isFullScreen)

    if (isFullScreen && selectedChannel != null) {
        // Request focus when entering fullscreen
        LaunchedEffect(Unit) {
            playerFocusRequester.requestFocus()
        }

        VideoPlayer(
            viewModel = playerViewModel,
            channel = selectedChannel!!,
            onFullScreenToggle = { isFullScreen = false },
            isFullScreen = true,
            modifier = Modifier.focusRequester(playerFocusRequester)
        )
    } else {
        AppBackground {
            Row(modifier = Modifier.fillMaxSize()) {
                // Simple Navigation Drawer for TV
                Column(modifier = Modifier.width(200.dp).fillMaxHeight().padding(16.dp)) {
                    Text("ErdyTV", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onSurface)
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    DrawerItem(
                        text = "Settings",
                        isSelected = selectedTab == 1,
                        onClick = { selectedTab = 1 }
                    )
                    
                    DrawerItem(
                        text = "Search",
                        isSelected = selectedTab == 2,
                        onClick = { selectedTab = 2 }
                    )
                    
                    Spacer(modifier = Modifier.height(16.dp))
                    Text("Categories", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                    
                    // Categories List
                    TvLazyColumn(modifier = Modifier.weight(1f)) {
                        items(categories) { category ->
                            var showBlockDialog by remember { mutableStateOf(false) }
                            
                            if (showBlockDialog) {
                                androidx.compose.material3.AlertDialog(
                                    onDismissRequest = { showBlockDialog = false },
                                    title = { Text("Block Category") },
                                    text = { Text("Are you sure you want to block category '${category.name}'?") },
                                    confirmButton = {
                                        androidx.compose.material3.TextButton(
                                            onClick = {
                                                mainViewModel.blockCategory(category)
                                                showBlockDialog = false
                                            }
                                        ) {
                                            Text("Block")
                                        }
                                    },
                                    dismissButton = {
                                        androidx.compose.material3.TextButton(onClick = { showBlockDialog = false }) {
                                            Text("Cancel")
                                        }
                                    }
                                )
                            }

                            DrawerItem(
                                text = category.name,
                                isSelected = selectedCategory == category && selectedTab == 0,
                                onClick = { 
                                    selectedTab = 0
                                    mainViewModel.selectCategory(category) 
                                },
                                onLongClick = { showBlockDialog = true }
                            )
                        }
                    }
                }

                // Content
                Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
                    if (selectedTab == 0 || selectedTab == 2) {
                        Row {
                            // Channel List
                        Box(modifier = Modifier.width(300.dp).fillMaxHeight()) {
                            if (isLoading) {
                                CircularProgressIndicator(modifier = Modifier.align(Alignment.Center), color = MaterialTheme.colorScheme.primary)
                            } else if (error != null) {
                                Text(
                                    text = "Error: $error",
                                    color = MaterialTheme.colorScheme.error,
                                    modifier = Modifier.align(Alignment.Center).padding(16.dp)
                                )
                            } else {
                                Column {
                                    if (selectedTab == 2) {
                                        val searchQuery by mainViewModel.searchQuery.collectAsState()
                                        // Note: Using standard TextField for simplicity. 
                                        // In real TV app, consider a dedicated search screen or keyboard handling.
                                        androidx.compose.material3.OutlinedTextField(
                                            value = searchQuery,
                                            onValueChange = { mainViewModel.setSearchQuery(it) },
                                            placeholder = { Text("Search...") },
                                            modifier = Modifier.fillMaxWidth().padding(8.dp),
                                            singleLine = true,
                                            colors = androidx.compose.material3.OutlinedTextFieldDefaults.colors(
                                                focusedBorderColor = MaterialTheme.colorScheme.primary,
                                                unfocusedBorderColor = com.example.erdytv.ui.theme.TextGrey
                                            )
                                        )
                                    }
                                    
                                    TvLazyColumn(modifier = Modifier.fillMaxSize()) {
                                        items(channelItems) { channelItem ->
                                            TvChannelListItem(
                                                item = channelItem, 
                                                onChannelClick = { selectedChannel = it },
                                                onBlockChannel = { mainViewModel.blockChannel(it) },
                                                onBlockGroup = { mainViewModel.blockGroup(it) }
                                            )
                                        }
                                    }
                                }
                            }
                        }

                            // Player Area
                            Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
                                if (selectedChannel != null) {
                                    VideoPlayer(
                                        viewModel = playerViewModel,
                                        channel = selectedChannel!!,
                                        onFullScreenToggle = { isFullScreen = true }
                                    )
                                } else {
                                    Text("Select a channel", modifier = Modifier.align(Alignment.Center), color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        }
                    } else {
                        TvSettingsScreen(
                            onBack = { selectedTab = 0 },
                            uiMessage = uiMessage,
                            onClearMessage = { mainViewModel.clearUiMessage() }
                        )
                    }
                }
            }
        }
    }
}
@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
fun DrawerItem(
    text: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    onLongClick: (() -> Unit)? = null
) {
    Surface(
        onClick = onClick,
        onLongClick = onLongClick,
        colors = ClickableSurfaceDefaults.colors(
            containerColor = if (isSelected) MaterialTheme.colorScheme.surfaceVariant else Color.Transparent,
            focusedContainerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.2f),
            pressedContainerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.4f)
        ),
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
    ) {
        Text(
            text = text,
            modifier = Modifier.padding(12.dp),
            style = if (isSelected) MaterialTheme.typography.titleMedium else MaterialTheme.typography.bodyMedium,
            color = if (isSelected) MaterialTheme.colorScheme.onSurface else com.example.erdytv.ui.theme.TextGrey
        )
    }
}

@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
fun TvChannelListItem(
    item: ChannelItem, 
    onChannelClick: (Channel) -> Unit,
    onBlockChannel: (Channel) -> Unit,
    onBlockGroup: (String) -> Unit
) {
    var showDialog by remember { mutableStateOf(false) }

    if (showDialog) {
        androidx.compose.material3.AlertDialog(
            onDismissRequest = { showDialog = false },
            title = { Text("Block Item") },
            text = { Text("Are you sure you want to block '${if (item is ChannelItem.ChannelModel) item.channel.name else (item as ChannelItem.GroupModel).name}'?") },
            confirmButton = {
                androidx.compose.material3.TextButton(
                    onClick = {
                        if (item is ChannelItem.ChannelModel) {
                            onBlockChannel(item.channel)
                        } else if (item is ChannelItem.GroupModel) {
                            onBlockGroup(item.name)
                        }
                        showDialog = false
                    }
                ) {
                    Text("Block")
                }
            },
            dismissButton = {
                androidx.compose.material3.TextButton(onClick = { showDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    when (item) {
        is ChannelItem.ChannelModel -> {
            TvChannelCard(
                title = item.channel.name,
                isGroup = false,
                onClick = { onChannelClick(item.channel) },
                onLongClick = { showDialog = true }
            )
        }
        is ChannelItem.GroupModel -> {
            var expanded by remember { mutableStateOf(false) }
            Column {
                TvChannelCard(
                    title = item.name,
                    isGroup = true,
                    onClick = { expanded = !expanded },
                    onLongClick = { showDialog = true }
                )
                if (expanded) {
                    Column(modifier = Modifier.padding(start = 16.dp)) {
                        item.items.forEach { subItem ->
                            TvChannelListItem(
                                item = subItem, 
                                onChannelClick = onChannelClick,
                                onBlockChannel = onBlockChannel,
                                onBlockGroup = onBlockGroup
                            )
                        }
                    }
                }
            }
        }
    }
}
