package com.shopease.app.ui.cart

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.shopease.app.data.model.CartCalculator
import com.shopease.app.data.model.CartItem
import com.shopease.app.data.model.CartSummary
import com.shopease.app.data.repository.CartRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class CartUiState(
    val isLoading: Boolean = true,
    val items: List<CartItem> = emptyList(),
    val summary: CartSummary = CartSummary(itemCount = 0, totalMrp = 0.0, totalPrice = 0.0)
)

@HiltViewModel
class CartViewModel @Inject constructor(
    private val cartRepository: CartRepository
) : ViewModel() {

    // Room Flow -> UI state. Any change in the cart table updates the screen automatically.
    val uiState: StateFlow<CartUiState> = cartRepository.cartItems
        .map { items ->
            CartUiState(
                isLoading = false,
                items = items,
                summary = CartCalculator.summarize(items)
            )
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = CartUiState()
        )

    fun increaseQuantity(productId: Int) {
        viewModelScope.launch { cartRepository.increaseQuantity(productId) }
    }

    fun decreaseQuantity(productId: Int) {
        viewModelScope.launch { cartRepository.decreaseQuantity(productId) }
    }

    fun removeItem(productId: Int) {
        viewModelScope.launch { cartRepository.removeItem(productId) }
    }
}
