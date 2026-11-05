package com.shopease.app.data.repository

import com.shopease.app.data.local.SessionManager
import com.shopease.app.data.local.WishlistDao
import com.shopease.app.data.local.toProduct
import com.shopease.app.data.local.toWishlistEntity
import com.shopease.app.data.model.Product
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import javax.inject.Inject

interface WishlistRepository {
    val wishlist: Flow<List<Product>>      // the logged-in user's saved products
    val wishlistIds: Flow<Set<Int>>        // just the ids, to colour the heart
    suspend fun toggle(product: Product)   // add if missing, remove if saved
    suspend fun remove(productId: Int)
    suspend fun moveToCart(product: Product)
}

class WishlistRepositoryImpl @Inject constructor(
    private val wishlistDao: WishlistDao,
    private val cartRepository: CartRepository,
    private val sessionManager: SessionManager
) : WishlistRepository {

    // Switches to the new user's wishlist whenever the logged-in user changes
    @OptIn(ExperimentalCoroutinesApi::class)
    override val wishlist: Flow<List<Product>> = sessionManager.currentUser.flatMapLatest { user ->
        if (user == null) {
            flowOf(emptyList())
        } else {
            wishlistDao.observeWishlist(user.email).map { items -> items.map { it.toProduct() } }
        }
    }

    override val wishlistIds: Flow<Set<Int>> =
        wishlist.map { products -> products.map { it.id }.toSet() }

    override suspend fun toggle(product: Product) {
        val email = currentEmail() ?: return
        if (product.id in wishlistIds.first()) {
            wishlistDao.delete(email, product.id)
        } else {
            wishlistDao.upsert(product.toWishlistEntity(email))
        }
    }

    override suspend fun remove(productId: Int) {
        val email = currentEmail() ?: return
        wishlistDao.delete(email, productId)
    }

    // Adds the product to the cart, then takes it off the wishlist
    override suspend fun moveToCart(product: Product) {
        cartRepository.addToCart(product)
        remove(product.id)
    }

    private suspend fun currentEmail(): String? = sessionManager.currentUser.first()?.email
}