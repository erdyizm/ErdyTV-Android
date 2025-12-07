package com.example.erdytv.ui.player

import android.app.Application
import android.content.Context
import androidx.annotation.OptIn
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.datasource.DefaultHttpDataSource
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.LoadControl
import androidx.media3.exoplayer.DefaultLoadControl
import androidx.media3.exoplayer.hls.HlsMediaSource
import androidx.media3.exoplayer.source.DefaultMediaSourceFactory
import com.example.erdytv.data.model.Channel
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import javax.inject.Inject

import androidx.media3.common.PlaybackException
import com.example.erdytv.data.dataStore

@HiltViewModel
class PlayerViewModel @Inject constructor(
    @ApplicationContext private val context: Context
) : ViewModel() {

    private val _player = MutableStateFlow<ExoPlayer?>(null)
    val player: StateFlow<ExoPlayer?> = _player.asStateFlow()

    private val _isLive = MutableStateFlow(false)
    val isLive: StateFlow<Boolean> = _isLive.asStateFlow()

    private val _playerError = MutableStateFlow<String?>(null)
    val playerError: StateFlow<String?> = _playerError.asStateFlow()

    private val BUFFERING_DURATION_KEY = intPreferencesKey("buffering_duration")

    init {
        // Pre-load settings or initialize with default
    }

    private var currentChannel: Channel? = null

    @OptIn(UnstableApi::class) 
    fun initializePlayer(channel: Channel) {
        if (currentChannel == channel && _player.value != null) return

        releasePlayer()
        currentChannel = channel
        _isLive.value = channel.isLive
        _playerError.value = null

        viewModelScope.launch {
            // Read buffering setting, default to 1500ms
            val bufferingMs = context.dataStore.data.map { preferences ->
                preferences[BUFFERING_DURATION_KEY] ?: 1500
            }.collect { duration ->
                setupExoPlayer(duration, channel)
            }
        }
    }
    
    @OptIn(UnstableApi::class)
    private fun setupExoPlayer(bufferingMs: Int, channel: Channel) {
        if (_player.value != null) return // Already initialized with this setting

        val loadControl: LoadControl = DefaultLoadControl.Builder()
            .setBufferDurationsMs(
                bufferingMs, // Min buffer
                50000,       // Max buffer
                bufferingMs, // Buffer for playback
                bufferingMs  // Buffer for rebuffer
            )
            .build()

        _player.value = ExoPlayer.Builder(context)
            .setLoadControl(loadControl)
            .build()
            .apply {
                addListener(object : Player.Listener {
                    override fun onPlayerError(error: PlaybackException) {
                        _playerError.value = "Playback Error: ${error.message} (${error.errorCodeName})"
                    }
                })
                val mediaItem = MediaItem.fromUri(channel.streamURL)
                setMediaItem(mediaItem)
                prepare()
                playWhenReady = true
            }
    }

    fun releasePlayer() {
        _player.value?.release()
        _player.value = null
    }

    override fun onCleared() {
        super.onCleared()
        releasePlayer()
    }
}
