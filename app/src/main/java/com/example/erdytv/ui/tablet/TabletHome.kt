package com.example.erdytv.ui.tablet

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.IconButton
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.erdytv.data.model.Channel
import com.example.erdytv.domain.model.ChannelItem
import com.example.erdytv.ui.main.MainViewModel
import com.example.erdytv.ui.player.PlayerViewModel
import com.example.erdytv.ui.player.VideoPlayer
import com.example.erdytv.ui.settings.SettingsScreen
import com.example.erdytv.ui.common.SystemBarsVisibility
import com.example.erdytv.ui.common.AppBackground
import com.example.erdytv.ui.common.ChannelCard
import androidx.compose.ui.graphics.Color

@Composable
fun TabletHome(
    mainViewModel: MainViewModel = hiltViewModel(),
    playerViewModel: PlayerViewModel = hiltViewModel()
) {
    var selectedItem by remember { mutableIntStateOf(0) }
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
            selectedItem = 1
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
    SystemBarsVisibility(visible = !isFullScreen)

    if (isFullScreen && selectedChannel != null) {
        VideoPlayer(
            viewModel = playerViewModel,
            channel = selectedChannel!!,
            onFullScreenToggle = { isFullScreen = false }
        )
    } else {
        AppBackground {
            Row(modifier = Modifier.fillMaxSize()) {
                NavigationRail(
                    containerColor = Color.Transparent, // Transparent to show background
                    contentColor = MaterialTheme.colorScheme.onSurface,
                    header = {
                        IconButton(onClick = { selectedItem = 1 }) {
                            Icon(Icons.Default.Settings, contentDescription = "Settings", tint = MaterialTheme.colorScheme.primary)
                        }
                    }
                ) {
                    // Categories List (Scrollable)
                    androidx.compose.foundation.lazy.LazyColumn(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.fillMaxHeight()
                    ) {
                        items(categories) { category ->
                            NavigationRailItem(
                                icon = { Icon(Icons.Default.Home, contentDescription = category.name) },
                                label = { Text(category.name, maxLines = 1) },
                                selected = selectedCategory == category && selectedItem == 0,
                                onClick = { 
                                    selectedItem = 0
                                    mainViewModel.selectCategory(category) 
                                },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = MaterialTheme.colorScheme.primary,
                                    selectedTextColor = MaterialTheme.colorScheme.primary,
                                    indicatorColor = MaterialTheme.colorScheme.primaryContainer
                                )
                            )
                        }
                    }
                }

                // Content Area
                Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
                     if (selectedItem == 0) {
                         Row {
                             // Channel List
                             Column(modifier = Modifier.width(300.dp).fillMaxHeight()) {
                                 // Search Bar
                                 val searchQuery by mainViewModel.searchQuery.collectAsState()
                                 OutlinedTextField(
                                     value = searchQuery,
                                     onValueChange = { mainViewModel.setSearchQuery(it) },
                                     placeholder = { Text("Search Channels") },
                                     modifier = Modifier
                                         .fillMaxWidth()
                                         .padding(8.dp),
                                     leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                                     singleLine = true,
                                     colors = OutlinedTextFieldDefaults.colors(
                                         focusedBorderColor = MaterialTheme.colorScheme.primary,
                                         unfocusedBorderColor = MaterialTheme.colorScheme.outline
                                     )
                                 )

                                 // Header with Category Name and Block Option
                                 if (searchQuery.isEmpty()) {
                                     Row(
                                         modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 4.dp),
                                         horizontalArrangement = Arrangement.SpaceBetween,
                                         verticalAlignment = Alignment.CenterVertically
                                     ) {
                                         Text(
                                             text = selectedCategory?.name ?: "Channels",
                                             style = MaterialTheme.typography.titleMedium,
                                             modifier = Modifier.weight(1f),
                                             color = MaterialTheme.colorScheme.onSurface
                                         )
                                         
                                         if (selectedCategory != null) {
                                             var showMenu by remember { mutableStateOf(false) }
                                             Box {
                                                 IconButton(onClick = { showMenu = true }) {
                                                     Icon(Icons.Default.MoreVert, contentDescription = "Category Options", tint = MaterialTheme.colorScheme.onSurface)
                                                 }
                                                 DropdownMenu(
                                                     expanded = showMenu,
                                                     onDismissRequest = { showMenu = false }
                                                 ) {
                                                     DropdownMenuItem(
                                                         text = { Text("Block Category") },
                                                         onClick = {
                                                             mainViewModel.blockCategory(selectedCategory!!)
                                                             showMenu = false
                                                         }
                                                     )
                                                 }
                                             }
                                         }
                                     }
                                 }

                                 Box(modifier = Modifier.weight(1f)) {
                                     if (isLoading) {
                                         CircularProgressIndicator(modifier = Modifier.align(Alignment.Center), color = MaterialTheme.colorScheme.primary)
                                     } else if (error != null) {
                                         Text(
                                             text = "Error: $error",
                                             color = MaterialTheme.colorScheme.error,
                                             modifier = Modifier.align(Alignment.Center).padding(16.dp)
                                         )
                                     } else {
                                         LazyColumn(modifier = Modifier.fillMaxSize()) {
                                             items(channelItems) { channelItem ->
                                                 ChannelListItem(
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
                         SettingsScreen(
                             onBack = { selectedItem = 0 },
                             uiMessage = uiMessage,
                             onClearMessage = { mainViewModel.clearUiMessage() }
                         )
                     }
                }
            }
        }
    }
}

@Composable
fun ChannelListItem(
    item: ChannelItem, 
    onChannelClick: (Channel) -> Unit,
    onBlockChannel: (Channel) -> Unit,
    onBlockGroup: (String) -> Unit
) {
    when (item) {
        is ChannelItem.ChannelModel -> {
            var showMenu by remember { mutableStateOf(false) }
            Box {
                ChannelCard(
                    title = item.channel.name,
                    isGroup = false,
                    onClick = { onChannelClick(item.channel) }
                )
                // Overlay for menu (simplified for now, ideally integrated into card or long press)
                IconButton(
                    onClick = { showMenu = true },
                    modifier = Modifier.align(Alignment.CenterEnd).padding(end = 8.dp)
                ) {
                    Icon(Icons.Default.MoreVert, contentDescription = "More", tint = MaterialTheme.colorScheme.onSurface)
                }
                DropdownMenu(
                    expanded = showMenu,
                    onDismissRequest = { showMenu = false }
                ) {
                    DropdownMenuItem(
                        text = { Text("Block Channel") },
                        onClick = {
                            onBlockChannel(item.channel)
                            showMenu = false
                        }
                    )
                }
            }
        }
        is ChannelItem.GroupModel -> {
            var expanded by remember { mutableStateOf(false) }
            var showMenu by remember { mutableStateOf(false) }
            Column {
                Box {
                    ChannelCard(
                        title = item.name,
                        isGroup = true,
                        onClick = { expanded = !expanded }
                    )
                     IconButton(
                        onClick = { showMenu = true },
                        modifier = Modifier.align(Alignment.CenterEnd).padding(end = 8.dp)
                    ) {
                        Icon(Icons.Default.MoreVert, contentDescription = "More", tint = MaterialTheme.colorScheme.onSurface)
                    }
                    DropdownMenu(
                        expanded = showMenu,
                        onDismissRequest = { showMenu = false }
                    ) {
                        DropdownMenuItem(
                            text = { Text("Block Group") },
                            onClick = {
                                onBlockGroup(item.name)
                                showMenu = false
                            }
                        )
                    }
                }
                if (expanded) {
                    Column(modifier = Modifier.padding(start = 16.dp)) {
                        item.items.forEach { subItem ->
                            ChannelListItem(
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
