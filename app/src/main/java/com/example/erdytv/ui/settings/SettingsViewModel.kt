package com.example.erdytv.ui.settings

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import javax.inject.Inject
import androidx.datastore.preferences.core.intPreferencesKey
import com.example.erdytv.data.local.entity.BlockedItem
import com.example.erdytv.data.repository.BlockedRepository
import com.example.erdytv.data.repository.PlaylistRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn

import com.example.erdytv.data.dataStore

import com.example.erdytv.data.local.entity.CategorySortOrder
import com.example.erdytv.data.repository.CategorySortRepository
import kotlinx.coroutines.flow.firstOrNull

@HiltViewModel
class SettingsViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    private val blockedRepository: BlockedRepository,
    private val playlistRepository: PlaylistRepository,
    private val categorySortRepository: CategorySortRepository
) : ViewModel() {

    private val PLAYLIST_URL_KEY = stringPreferencesKey("playlist_url")
    private val BUFFERING_DURATION_KEY = intPreferencesKey("buffering_duration")

    private val _playlistUrl = MutableStateFlow("")
    val playlistUrl: StateFlow<String> = _playlistUrl.asStateFlow()

    private val _bufferingDuration = MutableStateFlow(1500)
    val bufferingDuration: StateFlow<Int> = _bufferingDuration.asStateFlow()

    // Blocked Items
    val blockedItems: StateFlow<List<BlockedItem>> = blockedRepository.getBlockedItems()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // All Categories for Management
    private val _allCategories = MutableStateFlow<List<String>>(emptyList())
    val allCategories: StateFlow<List<String>> = _allCategories.asStateFlow()

    init {
        viewModelScope.launch {
            context.dataStore.data.map { preferences ->
                preferences[PLAYLIST_URL_KEY]
            }.collect { url ->
                _playlistUrl.value = url ?: ""
                if (!url.isNullOrEmpty()) {
                    loadCategories(url)
                }
            }
        }
        viewModelScope.launch {
            context.dataStore.data.map { preferences ->
                preferences[BUFFERING_DURATION_KEY] ?: 1500
            }.collect { duration ->
                _bufferingDuration.value = duration
            }
        }
    }

    fun savePlaylistUrl(url: String) {
        viewModelScope.launch {
            context.dataStore.edit { preferences ->
                preferences[PLAYLIST_URL_KEY] = url
            }
        }
    }

    fun saveBufferingDuration(duration: Int) {
        viewModelScope.launch {
            context.dataStore.edit { preferences ->
                preferences[BUFFERING_DURATION_KEY] = duration
            }
        }
    }

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private fun loadCategories(url: String) {
        viewModelScope.launch {
            val sortOrders = categorySortRepository.getSortOrders().firstOrNull() ?: emptyList()
            val sortMap = sortOrders.associate { it.categoryName to it.sortIndex }

            playlistRepository.fetchPlaylist(url).collect { status ->
                when (status) {
                    is com.example.erdytv.domain.model.LoadingStatus.Connecting,
                    is com.example.erdytv.domain.model.LoadingStatus.Parsing -> {
                        _isLoading.value = true
                    }
                    is com.example.erdytv.domain.model.LoadingStatus.Success -> {
                        val sortedCategories = status.categories.map { it.name }.sortedWith { a, b ->
                            val indexA = sortMap[a] ?: Int.MAX_VALUE
                            val indexB = sortMap[b] ?: Int.MAX_VALUE
                            if (indexA != indexB) {
                                indexA.compareTo(indexB)
                            } else {
                                a.compareTo(b)
                            }
                        }
                        _allCategories.value = sortedCategories
                        _isLoading.value = false
                    }
                    is com.example.erdytv.domain.model.LoadingStatus.Error -> {
                        _isLoading.value = false
                        // Optionally handle error
                    }
                    else -> {
                        _isLoading.value = false
                    }
                }
            }
        }
    }

    fun toggleCategoryBlock(categoryName: String, isBlocked: Boolean) {
        viewModelScope.launch {
            if (isBlocked) {
                blockedRepository.blockCategory(categoryName)
            } else {
                blockedRepository.unblockItem(categoryName)
            }
        }
    }

    fun unblockItem(id: String) {
        viewModelScope.launch {
            blockedRepository.unblockItem(id)
        }
    }

    fun moveCategory(fromIndex: Int, toIndex: Int) {
        val currentList = _allCategories.value.toMutableList()
        if (fromIndex in currentList.indices && toIndex in currentList.indices) {
            val item = currentList.removeAt(fromIndex)
            currentList.add(toIndex, item)
            _allCategories.value = currentList
            
            // Save new order
            viewModelScope.launch {
                val orders = currentList.mapIndexed { index, name ->
                    CategorySortOrder(name, index)
                }
                categorySortRepository.saveSortOrders(orders)
            }
        }
    }
}
