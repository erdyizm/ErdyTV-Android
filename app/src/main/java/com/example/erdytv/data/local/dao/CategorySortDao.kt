package com.example.erdytv.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.erdytv.data.local.entity.CategorySortOrder
import kotlinx.coroutines.flow.Flow

@Dao
interface CategorySortDao {
    @Query("SELECT * FROM category_sort_order ORDER BY sortIndex ASC")
    fun getAllSortOrders(): Flow<List<CategorySortOrder>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(orders: List<CategorySortOrder>)
    
    @Query("DELETE FROM category_sort_order")
    suspend fun clearAll()
}
