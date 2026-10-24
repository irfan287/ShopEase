package com.shopease.app.ui.home

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.shopease.app.data.repository.ProductRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val repository: ProductRepository
) : ViewModel() {

    init {
        loadProducts()
    }

    private fun loadProducts() {
        viewModelScope.launch {
            repository.getProducts()
                .onSuccess { products ->
                    Log.d(TAG, "Loaded ${products.size} products. First: ${products.firstOrNull()?.title}")
                }
                .onFailure { error ->
                    Log.e(TAG, "Failed to load products: ${error.message}", error)
                }
        }
    }

    companion object {
        private const val TAG = "HomeViewModel"
    }
}
