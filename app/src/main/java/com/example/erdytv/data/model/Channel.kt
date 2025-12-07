package com.example.erdytv.data.model

import java.util.UUID

data class Channel(
    val id: UUID = UUID.randomUUID(),
    val name: String,
    val logoURL: String?,
    val streamURL: String,
    val group: String,
    val isLive: Boolean = true // Default, will be calculated by Parser
)
