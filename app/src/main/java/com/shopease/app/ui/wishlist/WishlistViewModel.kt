package com.shopease.app.ui.wishlist

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.shopease.app.data.model.Product
import com.shopease.app.data.repository.WishlistRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class WishlistViewModel @Inject constructor(
    private val wishlistRepository: WishlistRepository
) : ViewModel() {

    // null while loading, then the saved products (newest first)
    val items: StateFlow<List<Product>?> = wishlistRepository.wishlist
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    // One-time messages for a snackbar, e.g. "Moved to cart"
    private val _messages = MutableSharedFlow<String>()
    val messages: SharedFlow<String> = _messages.asSharedFlow()

    fun remove(product: Product) {
        viewModelScope.launch {
            wishlistRepository.remove(product.id)
            _messages.emit("Removed from wishlist")
        }
    }

    fun moveToCart(product: Product) {
        viewModelScope.launch {
            wishlistRepository.moveToCart(product)
            _messages.emit("Moved to cart")
        }
    }
}
