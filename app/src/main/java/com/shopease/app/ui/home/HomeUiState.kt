package com.shopease.app.ui.home

import com.shopease.app.data.model.Product

sealed interface HomeUiState {
    data object Loading : HomeUiState

    data class Success(
        val products: List<Product>,
        val categories: List<String>,
        val selectedCategory: String?,
        val searchQuery: String
    ) : HomeUiState

    data class Error(val message: String) : HomeUiState
}