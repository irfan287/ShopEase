package com.shopease.app.data.local

import androidx.room.Entity
import com.shopease.app.data.model.CartItem

// Composite key: the same product can be in two users' carts, once per user
@Entity(tableName = "cart_items", primaryKeys = ["userEmail", "productId"])
data class CartItemEntity(
    val userEmail: String,
    val productId: Int,
    val title: String,
    val thumbnail: String,
    val price: Double,
    val mrp: Double,
    val quantity: Int,
    val addedAt: Long = System.currentTimeMillis()
)

fun CartItemEntity.toCartItem(): CartItem = CartItem(
    productId = productId,
    title = title,
    thumbnail = thumbnail,
    price = price,
    mrp = mrp,
    quantity = quantity
)
