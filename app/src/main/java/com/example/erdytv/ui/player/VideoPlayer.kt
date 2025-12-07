package com.example.erdytv.ui.player

import androidx.annotation.OptIn
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.material.icons.filled.Fullscreen
import androidx.media3.common.util.UnstableApi
import androidx.media3.ui.PlayerView
import com.example.erdytv.data.model.Channel

@OptIn(UnstableApi::class)
@Composable
fun VideoPlayer(
    viewModel: PlayerViewModel,
    channel: Channel,
    onFullScreenToggle: () -> Unit,
    isFullScreen: Boolean = false,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val isLive by viewModel.isLive.collectAsState()

    val player by viewModel.player.collectAsState()
    val playerError by viewModel.playerError.collectAsState()

    // Keep track of the PlayerView to control it programmatically
    var playerView: PlayerView? by remember { mutableStateOf(null) }
    var isControllerVisible by remember { mutableStateOf(false) }

    LaunchedEffect(channel) {
        viewModel.initializePlayer(channel)
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .onPreviewKeyEvent { keyEvent ->
                if (keyEvent.type == KeyEventType.KeyDown) {
                    when (keyEvent.nativeKeyEvent.keyCode) {
                        android.view.KeyEvent.KEYCODE_DPAD_CENTER,
                        android.view.KeyEvent.KEYCODE_ENTER -> {
                            if (!isControllerVisible) {
                                playerView?.showController()
                                true
                            } else {
                                false // Let system handle click if visible
                            }
                        }
                        android.view.KeyEvent.KEYCODE_DPAD_RIGHT -> {
                            if (!isControllerVisible) {
                                // Seek forward 30s without showing controller
                                player?.let { p ->
                                    p.seekTo(p.currentPosition + 30000)
                                }
                                true
                            } else {
                                false // Let system handle navigation
                            }
                        }
                        android.view.KeyEvent.KEYCODE_DPAD_LEFT -> {
                            if (!isControllerVisible) {
                                // Seek backward 15s without showing controller
                                player?.let { p ->
                                    p.seekTo((p.currentPosition - 15000).coerceAtLeast(0))
                                }
                                true
                            } else {
                                false // Let system handle navigation
                            }
                        }
                        android.view.KeyEvent.KEYCODE_BACK -> {
                             if (isControllerVisible) {
                                 playerView?.hideController()
                                 true
                             } else {
                                 false
                             }
                        }
                        else -> false
                    }
                } else {
                    false
                }
            }
            .focusable() // Make sure the Box can receive focus to handle key events
    ) {
        // Request focus when player is ready or fullscreen changes
        LaunchedEffect(isFullScreen, player) {
             // We need a FocusRequester to request focus, but for simplicity in this snippet 
             // we rely on the user navigating to it or it being the primary focusable.
             // Ideally, we should use FocusRequester.
        }

        if (player != null) {
            AndroidView(
                factory = { ctx ->
                    PlayerView(ctx).apply {
                        this.player = player
                        useController = true
                        setShowBuffering(PlayerView.SHOW_BUFFERING_ALWAYS)
                        setControllerVisibilityListener(PlayerView.ControllerVisibilityListener { visibility ->
                            isControllerVisible = visibility == android.view.View.VISIBLE
                        })
                        playerView = this
                    }
                },
                update = { view ->
                    view.player = player
                    playerView = view
                    if (isLive) {
                        view.setShowFastForwardButton(false)
                        view.setShowRewindButton(false)
                    } else {
                        view.setShowFastForwardButton(true)
                        view.setShowRewindButton(true)
                    }
                },
                modifier = Modifier.fillMaxSize()
            )
        } else {
            // Loading state for player initialization
            androidx.compose.material3.CircularProgressIndicator(
                modifier = Modifier.align(androidx.compose.ui.Alignment.Center)
            )
        }

        if (playerError != null) {
            androidx.compose.material3.Surface(
                color = androidx.compose.material3.MaterialTheme.colorScheme.errorContainer,
                modifier = Modifier.align(androidx.compose.ui.Alignment.TopCenter).padding(16.dp)
            ) {
                androidx.compose.material3.Text(
                    text = playerError!!,
                    color = androidx.compose.material3.MaterialTheme.colorScheme.onErrorContainer,
                    modifier = Modifier.padding(8.dp)
                )
            }
        }

        // Fullscreen Toggle Button - Only show if NOT in fullscreen
        if (!isFullScreen) {
            androidx.compose.material3.IconButton(
                onClick = onFullScreenToggle,
                modifier = Modifier.align(androidx.compose.ui.Alignment.TopEnd).padding(16.dp)
            ) {
                androidx.compose.material3.Icon(
                    imageVector = androidx.compose.material.icons.Icons.Default.Fullscreen,
                    contentDescription = "Toggle Fullscreen",
                    tint = androidx.compose.ui.graphics.Color.White
                )
            }
        }
    }
}
