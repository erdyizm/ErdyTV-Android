package com.example.erdytv.data.repository

import com.example.erdytv.data.model.Category
import com.example.erdytv.data.parser.M3UParser
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.net.URL
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.flowOn

@Singleton
class PlaylistRepository @Inject constructor() {

    fun fetchPlaylist(url: String): kotlinx.coroutines.flow.Flow<com.example.erdytv.domain.model.LoadingStatus> = kotlinx.coroutines.flow.channelFlow {
        send(com.example.erdytv.domain.model.LoadingStatus.Connecting)
        try {
            val content = URL(url).readText()
            
            // Initial parsing state
            send(com.example.erdytv.domain.model.LoadingStatus.Parsing(0, 0))
            
            val categories = M3UParser.parse(content) { progress, total ->
                trySend(com.example.erdytv.domain.model.LoadingStatus.Parsing(progress, total))
            }
            
            send(com.example.erdytv.domain.model.LoadingStatus.Success(categories))
        } catch (e: Exception) {
            send(com.example.erdytv.domain.model.LoadingStatus.Error(e.message ?: "Unknown error"))
        }
    }.flowOn(Dispatchers.IO)
}
