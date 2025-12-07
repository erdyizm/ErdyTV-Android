package com.example.erdytv.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "category_sort_order")
data class CategorySortOrder(
    @PrimaryKey val categoryName: String,
    val sortIndex: Int
)
