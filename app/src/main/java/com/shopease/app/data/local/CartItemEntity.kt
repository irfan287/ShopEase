package com.shopease.app.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.shopease.app.data.model.CartItem

@Entity(tableName = "cart_items")
data class CartItemEntity(
    @PrimaryKey val productId: Int,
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
