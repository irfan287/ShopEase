package com.shopease.app.data.repository

import com.shopease.app.data.local.CartDao
import com.shopease.app.data.local.CartItemEntity
import com.shopease.app.data.local.SessionManager
import com.shopease.app.data.local.toCartItem
import com.shopease.app.data.model.CartCalculator
import com.shopease.app.data.model.CartItem
import com.shopease.app.data.model.Product
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class CartRepositoryImpl @Inject constructor(
    private val cartDao: CartDao,
    private val sessionManager: SessionManager
) : CartRepository {

    // Switches to the new user's cart whenever the logged-in user changes (same pattern as the wishlist)
    @OptIn(ExperimentalCoroutinesApi::class)
    override val cartItems: Flow<List<CartItem>> = sessionManager.currentUser.flatMapLatest { user ->
        if (user == null) {
            flowOf(emptyList())
        } else {
            cartDao.observeCartItems(user.email).map { entities -> entities.map { it.toCartItem() } }
        }
    }

    override suspend fun addToCart(product: Product) {
        val email = currentEmail() ?: return // logged out: nothing to save
        val existing = cartDao.getItem(email, product.id)
        if (existing == null) {
            cartDao.upsert(
                CartItemEntity(
                    userEmail = email,
                    productId = product.id,
                    title = product.title,
                    thumbnail = product.thumbnail,
                    price = product.price,
                    mrp = product.mrp,
                    quantity = 1
                )
            )
        } else if (existing.quantity < CartCalculator.MAX_QUANTITY_PER_ITEM) {
            // Same product added again: increase quantity instead of adding a duplicate row
            cartDao.upsert(existing.copy(quantity = existing.quantity + 1))
        }
    }

    override suspend fun increaseQuantity(productId: Int) {
        val email = currentEmail() ?: return
        val item = cartDao.getItem(email, productId) ?: return
        if (item.quantity < CartCalculator.MAX_QUANTITY_PER_ITEM) {
            cartDao.upsert(item.copy(quantity = item.quantity + 1))
        }
    }

    override suspend fun decreaseQuantity(productId: Int) {
        val email = currentEmail() ?: return
        val item = cartDao.getItem(email, productId) ?: return
        if (item.quantity <= 1) {
            cartDao.delete(email, productId)
        } else {
            cartDao.upsert(item.copy(quantity = item.quantity - 1))
        }
    }

    override suspend fun removeItem(productId: Int) {
        val email = currentEmail() ?: return
        cartDao.delete(email, productId)
    }

    override suspend fun clearCart() {
        val email = currentEmail() ?: return
        cartDao.clear(email)
    }

    private suspend fun currentEmail(): String? = sessionManager.currentUser.first()?.email
}