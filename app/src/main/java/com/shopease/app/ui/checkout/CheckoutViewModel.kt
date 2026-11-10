package com.shopease.app.ui.checkout

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.shopease.app.data.model.Address
import com.shopease.app.data.model.CartCalculator
import com.shopease.app.data.model.CartItem
import com.shopease.app.data.model.CheckoutDetails
import com.shopease.app.data.model.CheckoutSummary
import com.shopease.app.data.model.CouponCalculator
import com.shopease.app.data.model.CouponResult
import com.shopease.app.data.model.PaymentMethod
import com.shopease.app.data.repository.AddressRepository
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

// What the user has chosen on the screen
private data class CheckoutChoices(
    val deliveryAddressId: Int? = null,
    val billingSameAsDelivery: Boolean = true,
    val billingAddressId: Int? = null,
    val couponInput: String = "",
    val couponCode: String? = null,      // the applied code, checked again whenever the cart changes
    val couponMessage: String? = null,
    val couponIsError: Boolean = false,
    val paymentMethod: PaymentMethod? = null,
    val isPlacing: Boolean = false,
    val error: String? = null
)

data class CheckoutUiState(
    val isLoading: Boolean = true,
    val items: List<CartItem> = emptyList(),
    val summary: CheckoutSummary = CheckoutSummary(0, 0.0, 0.0, 0.0, 0.0),
    val addresses: List<Address> = emptyList(),
    val deliveryAddress: Address? = null,
    val billingSameAsDelivery: Boolean = true,
    val billingAddress: Address? = null,
    val couponInput: String = "",
    val appliedCoupon: CouponResult.Applied? = null,
    val couponMessage: String? = null,
    val couponIsError: Boolean = false,
    val paymentMethod: PaymentMethod? = null,
    val isPlacing: Boolean = false,
    val error: String? = null
)

@HiltViewModel
class CheckoutViewModel @Inject constructor(
    cartRepository: CartRepository,
    addressRepository: AddressRepository,
    private val orderRepository: OrderRepository
) : ViewModel() {

    private val choices = MutableStateFlow(CheckoutChoices())

    // Cart (Room) + saved addresses (Room) + user's choices -> one screen state
    val uiState: StateFlow<CheckoutUiState> = combine(
        cartRepository.cartItems,
        addressRepository.addresses,
        choices
    ) { items, addresses, c ->
        val subtotal = CartCalculator.summarize(items).totalPrice
        val coupon =
            c.couponCode?.let { CouponCalculator.apply(it, subtotal) } as? CouponResult.Applied

        // Chosen address if it still exists, otherwise the default, otherwise the first one
        val delivery = addresses.find { it.id == c.deliveryAddressId }
            ?: addresses.firstOrNull { it.isDefault }
            ?: addresses.firstOrNull()
        val billing =
            if (c.billingSameAsDelivery) delivery else addresses.find { it.id == c.billingAddressId }

        CheckoutUiState(
            isLoading = false,
            items = items,
            summary = CouponCalculator.summarize(items, coupon),
            addresses = addresses,
            deliveryAddress = delivery,
            billingSameAsDelivery = c.billingSameAsDelivery,
            billingAddress = billing,
            couponInput = c.couponInput,
            appliedCoupon = coupon,
            // If the cart changed and the coupon no longer applies, say so
            couponMessage = if (c.couponCode != null && coupon == null) {
                "${c.couponCode} no longer applies to this cart."
            } else {
                c.couponMessage
            },
            couponIsError = c.couponIsError || (c.couponCode != null && coupon == null),
            paymentMethod = c.paymentMethod,
            isPlacing = c.isPlacing,
            error = c.error
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), CheckoutUiState())

    // One-time event with the new order id
    private val _orderPlaced = MutableSharedFlow<Long>()
    val orderPlaced: SharedFlow<Long> = _orderPlaced.asSharedFlow()

    fun selectDeliveryAddress(id: Int) =
        choices.update { it.copy(deliveryAddressId = id, error = null) }

    fun setBillingSameAsDelivery(same: Boolean) =
        choices.update { it.copy(billingSameAsDelivery = same, error = null) }

    fun selectBillingAddress(id: Int) =
        choices.update { it.copy(billingAddressId = id, error = null) }

    fun onCouponInputChange(text: String) =
        choices.update {
            it.copy(
                couponInput = text.uppercase(),
                couponMessage = null,
                couponIsError = false
            )
        }

    fun applyCoupon() {
        val subtotal = uiState.value.summary.subtotal
        when (val result = CouponCalculator.apply(choices.value.couponInput, subtotal)) {
            is CouponResult.Applied -> choices.update {
                it.copy(
                    couponCode = result.code,
                    couponMessage = result.message,
                    couponIsError = false
                )
            }

            is CouponResult.Invalid -> choices.update {
                it.copy(couponCode = null, couponMessage = result.message, couponIsError = true)
            }
        }
    }

    fun removeCoupon() = choices.update {
        it.copy(couponCode = null, couponInput = "", couponMessage = null, couponIsError = false)
    }

    fun selectPaymentMethod(method: PaymentMethod) =
        choices.update { it.copy(paymentMethod = method, error = null) }

    fun placeOrder() {
        val state = uiState.value
        if (state.isPlacing) return

        // Check everything before saving
        val error = when {
            state.items.isEmpty() -> "Your cart is empty."
            state.deliveryAddress == null -> "Please add a delivery address."
            state.billingAddress == null -> "Please choose a billing address."
            state.paymentMethod == null -> "Please choose a payment method."
            else -> null
        }
        if (error != null) {
            choices.update { it.copy(error = error) }
            return
        }

        choices.update { it.copy(isPlacing = true, error = null) }
        viewModelScope.launch {
            orderRepository.placeOrder(
                CheckoutDetails(
                    deliveryAddress = state.deliveryAddress!!,
                    billingAddress = state.billingAddress!!,
                    paymentMethod = state.paymentMethod!!,
                    coupon = state.appliedCoupon
                )
            ).onSuccess { orderId ->
                choices.update { it.copy(isPlacing = false) }
                _orderPlaced.emit(orderId)
            }.onFailure {
                choices.update {
                    it.copy(
                        isPlacing = false,
                        error = "Could not place your order. Please try again."
                    )
                }
            }
        }
    }
}
