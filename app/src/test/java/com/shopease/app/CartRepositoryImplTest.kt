package com.shopease.app

import com.shopease.app.data.local.CartDao
import com.shopease.app.data.local.CartItemEntity
import com.shopease.app.data.local.SessionManager
import com.shopease.app.data.model.CartCalculator
import com.shopease.app.data.model.Product
import com.shopease.app.data.model.User
import com.shopease.app.data.repository.CartRepositoryImpl
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CartRepositoryImplTest {

    // Fakes: no real database or DataStore
    private val cartDao: CartDao = mockk(relaxed = true)
    private val sessionManager: SessionManager = mockk(relaxed = true)
    private val product = mockk<Product>(relaxed = true) { every { id } returns 7 }

    // The repository reads currentUser when it is created, so set it first
    private fun createRepository(loggedInEmail: String?): CartRepositoryImpl {
        val user = loggedInEmail?.let { mail -> mockk<User>(relaxed = true) { every { email } returns mail } }
        every { sessionManager.currentUser } returns flowOf(user)
        return CartRepositoryImpl(cartDao, sessionManager)
    }

    @Test
    fun `cart is read only for the logged-in user`() = runTest {
        every { cartDao.observeCartItems("a@test.com") } returns flowOf(listOf(mockk(relaxed = true)))

        val items = createRepository("a@test.com").cartItems.first()

        assertEquals(1, items.size)
        verify(exactly = 0) { cartDao.observeCartItems("b@test.com") }
    }

    @Test
    fun `another user does not see this user's cart`() = runTest {
        every { cartDao.observeCartItems("a@test.com") } returns flowOf(listOf(mockk(relaxed = true)))
        every { cartDao.observeCartItems("b@test.com") } returns flowOf(emptyList())

        val items = createRepository("b@test.com").cartItems.first()

        assertTrue(items.isEmpty())
    }

    @Test
    fun `logged out user sees an empty cart`() = runTest {
        val items = createRepository(null).cartItems.first()

        assertTrue(items.isEmpty())
        verify(exactly = 0) { cartDao.observeCartItems(any()) }
    }

    @Test
    fun `adding to cart while logged out saves nothing`() = runTest {
        createRepository(null).addToCart(product)

        coVerify(exactly = 0) { cartDao.upsert(any()) }
    }

    @Test
    fun `new item is saved under the user's email with quantity 1`() = runTest {
        coEvery { cartDao.getItem("a@test.com", 7) } returns null

        createRepository("a@test.com").addToCart(product)

        coVerify {
            cartDao.upsert(match { it.userEmail == "a@test.com" && it.productId == 7 && it.quantity == 1 })
        }
    }

    @Test
    fun `quantity does not go above the maximum`() = runTest {
        val full = mockk<CartItemEntity>(relaxed = true) {
            every { quantity } returns CartCalculator.MAX_QUANTITY_PER_ITEM
        }
        coEvery { cartDao.getItem("a@test.com", 7) } returns full

        createRepository("a@test.com").addToCart(product)

        coVerify(exactly = 0) { cartDao.upsert(any()) }
    }
}
