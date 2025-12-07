package com.example.erdytv.data.repository

import com.example.erdytv.data.local.dao.BlockedDao
import com.example.erdytv.data.local.entity.BlockedItem
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class BlockedRepository @Inject constructor(
    private val blockedDao: BlockedDao
) {
    fun getBlockedItems(): Flow<List<BlockedItem>> {
        return blockedDao.getAllBlockedItems()
    }

    suspend fun blockChannel(channelName: String) {
        blockedDao.insert(BlockedItem(id = channelName, type = "CHANNEL"))
    }

    suspend fun blockGroup(groupName: String) {
        blockedDao.insert(BlockedItem(id = groupName, type = "GROUP"))
    }

    suspend fun blockCategory(categoryName: String) {
        blockedDao.insert(BlockedItem(id = categoryName, type = "CATEGORY"))
    }

    suspend fun unblockItem(id: String) {
        blockedDao.delete(id)
    }
}
