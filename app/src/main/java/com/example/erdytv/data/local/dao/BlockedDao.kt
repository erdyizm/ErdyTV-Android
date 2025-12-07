package com.example.erdytv.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.erdytv.data.local.entity.BlockedItem
import kotlinx.coroutines.flow.Flow

@Dao
interface BlockedDao {
    @Query("SELECT * FROM blocked_items")
    fun getAllBlockedItems(): Flow<List<BlockedItem>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(item: BlockedItem)

    @Query("DELETE FROM blocked_items WHERE id = :id")
    suspend fun delete(id: String)
}
