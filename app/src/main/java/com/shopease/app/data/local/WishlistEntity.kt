package com.shopease.app.data.local

import androidx.room.Entity
import com.shopease.app.data.model.Product

// One saved product for one user. The pair (userEmail, productId) is the key,
// so every user has their own wishlist and a product can't be saved twice.
@Entity(tableName = "wishlist", primaryKeys = ["userEmail", "productId"])
data class WishlistEntity(
    val userEmail: String,
    val productId: Int,
    val title: String,
    val brand: String,
    val category: String,
    val price: Double,
    val mrp: Double,
    val discountPercentage: Double,
    val rating: Double,
    val stock: Int,
    val thumbnail: String,
    val addedAt: Long
)

// Saved details are enough to show the product card even without internet
fun WishlistEntity.toProduct() = Product(
    id = productId,
    title = title,
    description = "",
    category = category,
    price = price,
    mrp = mrp,
    discountPercentage = discountPercentage,
    rating = rating,
    stock = stock,
    brand = brand,
    thumbnail = thumbnail,
    images = listOf(thumbnail)
)

fun Product.toWishlistEntity(userEmail: String) = WishlistEntity(
    userEmail = userEmail,
    productId = id,
    title = title,
    brand = brand,
    category = category,
    price = price,
    mrp = mrp,
    discountPercentage = discountPercentage,
    rating = rating,
    stock = stock,
    thumbnail = thumbnail,
    addedAt = System.currentTimeMillis()
)
