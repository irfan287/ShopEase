package com.shopease.app.ui.home

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.shopease.app.data.repository.ProductRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val repository: ProductRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<HomeUiState>(HomeUiState.Loading)
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    init {
        loadProducts()
    }

    fun loadProducts() {
        _uiState.value = HomeUiState.Loading
        viewModelScope.launch {
            repository.getProducts()
                .onSuccess { products ->
                    Log.d(TAG, "Loaded ${products.size} products")
                    _uiState.value = HomeUiState.Success(products)
                }
                .onFailure { error ->
                    Log.e(TAG, "Failed to load products: ${error.message}", error)
                    _uiState.value = HomeUiState.Error(
                        "Could not load products. Please check your internet connection."
                    )
                }
        }
    }

    companion object {
        private const val TAG = "HomeViewModel"
    }
}