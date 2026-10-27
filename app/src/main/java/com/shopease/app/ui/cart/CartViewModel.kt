package com.shopease.app.ui.cart

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.shopease.app.data.model.CartCalculator
import com.shopease.app.data.model.CartItem
import com.shopease.app.data.model.CartSummary
import com.shopease.app.data.repository.CartRepository
import com.shopease.app.data.repository.OrderRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class CartUiState(
    val isLoading: Boolean = true,
    val items: List<CartItem> = emptyList(),
    val summary: CartSummary = CartSummary(itemCount = 0, totalMrp = 0.0, totalPrice = 0.0),
    val isPlacingOrder: Boolean = false,
    val orderError: String? = null
)

private data class OrderPlacementState(
    val isPlacing: Boolean = false,
    val error: String? = null
)

@HiltViewModel
class CartViewModel @Inject constructor(
    private val cartRepository: CartRepository,
    private val orderRepository: OrderRepository
) : ViewModel() {

    private val placementState = MutableStateFlow(OrderPlacementState())

    // Cart items from Room + order placement state -> one UI state
    val uiState: StateFlow<CartUiState> = combine(
        cartRepository.cartItems,
        placementState
    ) { items, placement ->
        CartUiState(
            isLoading = false,
            items = items,
            summary = CartCalculator.summarize(items),
            isPlacingOrder = placement.isPlacing,
            orderError = placement.error
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = CartUiState()
    )

    // One-time event carrying the new order id
    private val _orderPlaced = MutableSharedFlow<Long>()
    val orderPlaced: SharedFlow<Long> = _orderPlaced.asSharedFlow()

    fun placeOrder() {
        if (placementState.value.isPlacing) return
        placementState.value = OrderPlacementState(isPlacing = true)
        viewModelScope.launch {
            orderRepository.placeOrder()
                .onSuccess { orderId ->
                    placementState.value = OrderPlacementState()
                    _orderPlaced.emit(orderId)
                }
                .onFailure {
                    placementState.value = OrderPlacementState(
                        error = "Could not place your order. Please try again."
                    )
                }
        }
    }

    fun clearOrderError() {
        placementState.update { it.copy(error = null) }
    }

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
