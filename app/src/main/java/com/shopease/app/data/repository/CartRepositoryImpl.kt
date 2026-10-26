package com.shopease.app.data.repository

import com.shopease.app.data.local.CartDao
import com.shopease.app.data.local.CartItemEntity
import com.shopease.app.data.local.toCartItem
import com.shopease.app.data.model.CartCalculator
import com.shopease.app.data.model.CartItem
import com.shopease.app.data.model.Product
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class CartRepositoryImpl @Inject constructor(
    private val cartDao: CartDao
) : CartRepository {

    override val cartItems: Flow<List<CartItem>> =
        cartDao.observeCartItems().map { entities -> entities.map { it.toCartItem() } }

    override suspend fun addToCart(product: Product) {
        val existing = cartDao.getItem(product.id)
        if (existing == null) {
            cartDao.upsert(
                CartItemEntity(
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
        val item = cartDao.getItem(productId) ?: return
        if (item.quantity < CartCalculator.MAX_QUANTITY_PER_ITEM) {
            cartDao.upsert(item.copy(quantity = item.quantity + 1))
        }
    }

    override suspend fun decreaseQuantity(productId: Int) {
        val item = cartDao.getItem(productId) ?: return
        if (item.quantity <= 1) {
            cartDao.delete(productId)
        } else {
            cartDao.upsert(item.copy(quantity = item.quantity - 1))
        }
    }

    override suspend fun removeItem(productId: Int) {
        cartDao.delete(productId)
    }

    override suspend fun clearCart() {
        cartDao.clear()
    }
}