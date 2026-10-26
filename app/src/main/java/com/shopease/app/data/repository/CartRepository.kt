package com.shopease.app.data.repository

import com.shopease.app.data.model.CartItem
import com.shopease.app.data.model.Product
import kotlinx.coroutines.flow.Flow

interface CartRepository {
    val cartItems: Flow<List<CartItem>>
    suspend fun addToCart(product: Product)
    suspend fun increaseQuantity(productId: Int)
    suspend fun decreaseQuantity(productId: Int)
    suspend fun removeItem(productId: Int)
    suspend fun clearCart()
}
