package com.shopease.app

import com.shopease.app.data.model.Address
import com.shopease.app.data.model.CartItem
import com.shopease.app.data.model.PaymentMethod
import com.shopease.app.data.repository.AddressRepository
import com.shopease.app.data.repository.CartRepository
import com.shopease.app.data.repository.OrderRepository
import com.shopease.app.ui.checkout.CheckoutViewModel
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class CheckoutViewModelTest {

    private val cartRepository: CartRepository = mockk(relaxed = true)
    private val addressRepository: AddressRepository = mockk(relaxed = true)
    private val orderRepository: OrderRepository = mockk(relaxed = true)

    // One default address and one cart item (fake objects)
    private val homeAddress = mockk<Address>(relaxed = true).also {
        every { it.id } returns 1
        every { it.isDefault } returns true
    }
    private val cartItem = mockk<CartItem>(relaxed = true)

    @Before
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    // uiState only updates while someone watches it, so the test watches it like the screen does
    private fun TestScope.createViewModel(
        cart: List<CartItem> = listOf(cartItem),
        addresses: List<Address> = listOf(homeAddress)
    ): CheckoutViewModel {
        every { cartRepository.cartItems } returns flowOf(cart)
        every { addressRepository.addresses } returns flowOf(addresses)
        val viewModel = CheckoutViewModel(cartRepository, addressRepository, orderRepository)
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.uiState.collect {} }
        return viewModel
    }

    @Test
    fun `empty cart cannot be ordered`() = runTest {
        val viewModel = createViewModel(cart = emptyList())

        viewModel.placeOrder()

        assertEquals("Your cart is empty.", viewModel.uiState.value.error)
        coVerify(exactly = 0) { orderRepository.placeOrder(any()) }
    }

    @Test
    fun `order needs a payment method`() = runTest {
        val viewModel = createViewModel()

        viewModel.placeOrder()   // address is picked by default, payment is not

        assertEquals("Please choose a payment method.", viewModel.uiState.value.error)
        coVerify(exactly = 0) { orderRepository.placeOrder(any()) }
    }

    @Test
    fun `valid checkout places the order and sends the new order id`() = runTest {
        coEvery { orderRepository.placeOrder(any()) } returns Result.success(7L)
        val viewModel = createViewModel()
        val placedIds = mutableListOf<Long>()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.orderPlaced.collect { placedIds += it }
        }

        viewModel.selectPaymentMethod(PaymentMethod.entries.first())
        viewModel.placeOrder()

        assertEquals(listOf(7L), placedIds)
        coVerify(exactly = 1) { orderRepository.placeOrder(any()) }
    }

    @Test
    fun `unknown coupon code shows an error`() = runTest {
        val viewModel = createViewModel()

        viewModel.onCouponInputChange("WRONG")
        viewModel.applyCoupon()

        assertTrue(viewModel.uiState.value.couponIsError)
    }
}
