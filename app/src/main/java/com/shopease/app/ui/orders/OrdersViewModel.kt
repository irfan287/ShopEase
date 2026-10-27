package com.shopease.app.ui.orders

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.shopease.app.data.model.Order
import com.shopease.app.data.repository.OrderRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

data class OrdersUiState(
    val isLoading: Boolean = true,
    val orders: List<Order> = emptyList(),
    val now: Long = System.currentTimeMillis()
)

@HiltViewModel
class OrdersViewModel @Inject constructor(
    orderRepository: OrderRepository
) : ViewModel() {

    // Ticks every 15 seconds so the simulated order status moves forward on screen
    private val clock = flow {
        while (true) {
            emit(System.currentTimeMillis())
            delay(15_000)
        }
    }

    val uiState: StateFlow<OrdersUiState> = combine(orderRepository.orders, clock) { orders, now ->
        OrdersUiState(isLoading = false, orders = orders, now = now)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = OrdersUiState()
    )
}
