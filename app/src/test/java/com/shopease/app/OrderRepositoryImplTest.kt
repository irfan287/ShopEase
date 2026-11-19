package com.shopease.app

import com.shopease.app.data.local.CartDao
import com.shopease.app.data.local.CartItemEntity
import com.shopease.app.data.local.OrderDao
import com.shopease.app.data.local.SessionManager
import com.shopease.app.data.model.CheckoutDetails
import com.shopease.app.data.model.PaymentMethod
import com.shopease.app.data.model.User
import com.shopease.app.data.repository.EmptyCartException
import com.shopease.app.data.repository.NotLoggedInException
import com.shopease.app.data.repository.OrderRepositoryImpl
import com.shopease.app.notification.OrderNotifier
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class OrderRepositoryImplTest {

    private val orderDao: OrderDao = mockk(relaxed = true)
    private val cartDao: CartDao = mockk(relaxed = true)
    private val sessionManager: SessionManager = mockk(relaxed = true)
    private val orderNotifier: OrderNotifier = mockk(relaxed = true)

    // What the user chose on the Checkout screen (no coupon)
    private val details = mockk<CheckoutDetails>(relaxed = true) {
        every { coupon } returns null
        every { paymentMethod } returns PaymentMethod.entries.first()
    }

    private fun createRepository(
        loggedIn: Boolean = true,
        cart: List<CartItemEntity> = listOf(mockk<CartItemEntity>(relaxed = true))
    ): OrderRepositoryImpl {
        val user = mockk<User>(relaxed = true) { every { email } returns "irfan@test.com" }
        every { sessionManager.currentUser } returns flowOf(if (loggedIn) user else null)
        every { cartDao.observeCartItems(any()) } returns flowOf(cart)
        coEvery { orderDao.insertOrderAndClearCart(any()) } returns 42L
        return OrderRepositoryImpl(orderDao, cartDao, sessionManager, orderNotifier)
    }

    @Test
    fun `placing an order saves it and schedules the notifications`() = runTest {
        val result = createRepository().placeOrder(details)

        assertEquals(42L, result.getOrNull())
        coVerify { orderDao.insertOrderAndClearCart(any()) }
        verify { orderNotifier.scheduleStatusUpdates(42L) }
    }

    @Test
    fun `empty cart fails and nothing is saved or scheduled`() = runTest {
        val result = createRepository(cart = emptyList()).placeOrder(details)

        assertTrue(result.exceptionOrNull() is EmptyCartException)
        coVerify(exactly = 0) { orderDao.insertOrderAndClearCart(any()) }
        verify(exactly = 0) { orderNotifier.scheduleStatusUpdates(any()) }
    }

    @Test
    fun `logged out user cannot place an order`() = runTest {
        val result = createRepository(loggedIn = false).placeOrder(details)

        assertTrue(result.exceptionOrNull() is NotLoggedInException)
        verify(exactly = 0) { orderNotifier.scheduleStatusUpdates(any()) }
    }
    @Test
    fun `order is built from the logged-in user's cart only`() = runTest {
        createRepository().placeOrder(details)

        verify { cartDao.observeCartItems("irfan@test.com") }
    }
}
