package com.example.skillswap.ui.model

data class UiState<T>(
    val loading: Boolean = false,
    val data: T? = null,
    val message: String = ""
)
