package com.shopease.app


import com.shopease.app.data.local.SessionManager
import com.shopease.app.data.local.WishlistDao
import com.shopease.app.data.model.User
import com.shopease.app.data.repository.CartRepository
import com.shopease.app.data.repository.WishlistRepositoryImpl
import com.shopease.app.data.model.Product
import io.mockk.coVerify
import io.mockk.coVerifyOrder
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Test

class WishlistRepositoryImplTest {

    private val wishlistDao: WishlistDao = mockk(relaxed = true)
    private val cartRepository: CartRepository = mockk(relaxed = true)
    private val sessionManager: SessionManager = mockk(relaxed = true)
    private val product = mockk<Product>(relaxed = true).also { every { it.id } returns 5 }



    // Logged in as irfan@test.com with an empty wishlist, or logged out
    private fun createRepository(loggedIn: Boolean = true): WishlistRepositoryImpl {
        val user = mockk<User> { every { email } returns "irfan@test.com" }
        every { sessionManager.currentUser } returns flowOf(if (loggedIn) user else null)
        every { wishlistDao.observeWishlist(any()) } returns flowOf(emptyList())
        return WishlistRepositoryImpl(wishlistDao, cartRepository, sessionManager)
    }

    @Test
    fun `toggle saves a product that is not in the wishlist`() = runTest {
        createRepository().toggle(product)

        coVerify { wishlistDao.upsert(any()) }
        coVerify(exactly = 0) { wishlistDao.delete(any(), any()) }
    }

    @Test
    fun `toggle does nothing when nobody is logged in`() = runTest {
        createRepository(loggedIn = false).toggle(product)

        coVerify(exactly = 0) { wishlistDao.upsert(any()) }
        coVerify(exactly = 0) { wishlistDao.delete(any(), any()) }
    }

    @Test
    fun `move to cart adds to cart first, then removes from wishlist`() = runTest {
        createRepository().moveToCart(product)

        coVerifyOrder {
            cartRepository.addToCart(product)
            wishlistDao.delete("irfan@test.com", 5)
        }
    }
}
