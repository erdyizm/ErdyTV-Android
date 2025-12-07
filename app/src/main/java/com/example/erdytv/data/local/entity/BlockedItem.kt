package com.example.erdytv.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "blocked_items")
data class BlockedItem(
    @PrimaryKey val id: String, // Name of the channel or group
    val type: String // "CHANNEL" or "GROUP"
)
