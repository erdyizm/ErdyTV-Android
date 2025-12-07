package com.example.erdytv.data.model

import java.util.UUID

data class Category(
    val id: UUID = UUID.randomUUID(),
    val name: String,
    val channels: List<Channel>
)
