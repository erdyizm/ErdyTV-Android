package com.example.erdytv.ui.main

import android.content.Context
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.erdytv.data.repository.PlaylistRepository
import com.example.erdytv.data.repository.BlockedRepository
import com.example.erdytv.domain.logic.ChannelGrouper
import com.example.erdytv.data.model.Category
import com.example.erdytv.data.model.Channel
import com.example.erdytv.domain.model.ChannelItem
import com.example.erdytv.data.dataStore
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import javax.inject.Inject
import com.example.erdytv.data.repository.CategorySortRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

@HiltViewModel
class MainViewModel @Inject constructor(
    private val repository: PlaylistRepository,
    private val blockedRepository: BlockedRepository,
    private val categorySortRepository: CategorySortRepository,
    @ApplicationContext private val context: Context
) : ViewModel() {

    private val PLAYLIST_URL_KEY = stringPreferencesKey("playlist_url")

    // Raw data
    private val _rawCategories = MutableStateFlow<List<Category>>(emptyList())
    
    // UI State
    private val _selectedCategory = MutableStateFlow<Category?>(null)
    val selectedCategory: StateFlow<Category?> = _selectedCategory.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _loadingStatus = MutableStateFlow<com.example.erdytv.domain.model.LoadingStatus>(com.example.erdytv.domain.model.LoadingStatus.Idle)
    val loadingStatus: StateFlow<com.example.erdytv.domain.model.LoadingStatus> = _loadingStatus.asStateFlow()

    val isLoading: StateFlow<Boolean> = _loadingStatus.map { 
        it is com.example.erdytv.domain.model.LoadingStatus.Connecting || it is com.example.erdytv.domain.model.LoadingStatus.Parsing 
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    // Derived State: Categories (Filtered & Sorted)
    val categories: StateFlow<List<Category>> = combine(
        _rawCategories,
        blockedRepository.getBlockedItems(),
        categorySortRepository.getSortOrders()
    ) { raw, blockedList, sortOrders ->
        val blockedIds = blockedList.map { it.id }.toSet()
        val sortMap = sortOrders.associate { it.categoryName to it.sortIndex }

        raw.filter { !blockedIds.contains(it.name) }
            .sortedWith { a, b ->
                val indexA = sortMap[a.name] ?: Int.MAX_VALUE
                val indexB = sortMap[b.name] ?: Int.MAX_VALUE
                if (indexA != indexB) {
                    indexA.compareTo(indexB)
                } else {
                    a.name.compareTo(b.name)
                }
            }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Derived State: Channel Items (Filtered & Grouped)
    val channelItems: StateFlow<List<ChannelItem>> = combine(
        _selectedCategory,
        _searchQuery,
        blockedRepository.getBlockedItems(),
        categories // Depend on processed categories to ensure consistency
    ) { selected, query, blockedList, currentCategories ->
        val blockedIds = blockedList.map { it.id }.toSet()

        val channelsToGroup = if (query.isNotEmpty()) {
            // Global Search (search in ALL current visible categories)
            currentCategories.flatMap { it.channels }
                .filter { channel ->
                    !blockedIds.contains(channel.name) && 
                    channel.name.contains(query, ignoreCase = true)
                }
        } else {
            // Category Filter
            selected?.channels?.filter { channel ->
                !blockedIds.contains(channel.name)
            } ?: emptyList()
        }
        
        val grouped = ChannelGrouper.groupChannels(channelsToGroup)
        
        // Filter out blocked groups
        grouped.filter { item ->
            when (item) {
                is ChannelItem.GroupModel -> !blockedIds.contains(item.name)
                else -> true
            }
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _uiMessage = MutableStateFlow<String?>(null)
    val uiMessage: StateFlow<String?> = _uiMessage.asStateFlow()

    init {
        viewModelScope.launch {
            context.dataStore.data.map { preferences ->
                preferences[PLAYLIST_URL_KEY]
            }.collect { url ->
                if (url.isNullOrEmpty()) {
                    _uiMessage.value = "Please enter a URL"
                } else {
                    loadPlaylist(url)
                }
            }
        }
        
        // Auto-select first category if selection is invalid or empty
        viewModelScope.launch {
            categories.collect { list ->
                val current = _selectedCategory.value
                if (list.isNotEmpty()) {
                    if (current == null || !list.contains(current)) {
                        _selectedCategory.value = list.first()
                    }
                } else {
                    _selectedCategory.value = null
                }
            }
        }
    }

    fun loadPlaylist(url: String) {
        viewModelScope.launch {
            _error.value = null
            
            repository.fetchPlaylist(url).collect { status ->
                _loadingStatus.value = status
                if (status is com.example.erdytv.domain.model.LoadingStatus.Success) {
                    _rawCategories.value = status.categories
                } else if (status is com.example.erdytv.domain.model.LoadingStatus.Error) {
                    _error.value = status.message
                    _uiMessage.value = "There is an issue on URL please check"
                }
            }
        }
    }

    fun clearUiMessage() {
        _uiMessage.value = null
    }

    fun selectCategory(category: Category) {
        _selectedCategory.value = category
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun blockChannel(channel: Channel) {
        viewModelScope.launch {
            blockedRepository.blockChannel(channel.name)
        }
    }

    fun blockGroup(groupName: String) {
        viewModelScope.launch {
            blockedRepository.blockGroup(groupName)
        }
    }

    fun blockCategory(category: Category) {
        viewModelScope.launch {
            blockedRepository.blockCategory(category.name)
        }
    }
}
