package com.example.erdytv.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.example.erdytv.data.local.dao.BlockedDao
import com.example.erdytv.data.local.dao.CategorySortDao
import com.example.erdytv.data.local.entity.BlockedItem
import com.example.erdytv.data.local.entity.CategorySortOrder

@Database(entities = [BlockedItem::class, CategorySortOrder::class], version = 2, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun blockedDao(): BlockedDao
    abstract fun categorySortDao(): CategorySortDao
}
