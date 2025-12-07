package com.example.erdytv.domain.model

sealed class LoadingStatus {
    object Idle : LoadingStatus()
    object Connecting : LoadingStatus()
    data class Parsing(val progress: Int, val total: Int) : LoadingStatus()
    data class Success(val categories: List<com.example.erdytv.data.model.Category>) : LoadingStatus()
    data class Error(val message: String) : LoadingStatus()
}
