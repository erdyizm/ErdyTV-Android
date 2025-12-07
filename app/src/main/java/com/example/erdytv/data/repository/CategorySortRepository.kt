package com.example.erdytv.data.repository

import com.example.erdytv.data.local.dao.CategorySortDao
import com.example.erdytv.data.local.entity.CategorySortOrder
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class CategorySortRepository @Inject constructor(
    private val categorySortDao: CategorySortDao
) {
    fun getSortOrders(): Flow<List<CategorySortOrder>> = categorySortDao.getAllSortOrders()

    suspend fun saveSortOrders(orders: List<CategorySortOrder>) {
        categorySortDao.clearAll()
        categorySortDao.insertAll(orders)
    }
}
