package com.shopease.app.data.model

data class Product(
    val id: Int,
    val title: String,
    val description: String,
    val category: String,
    val price: Double,
    val mrp: Double,
    val discountPercentage: Double,
    val rating: Double,
    val stock: Int,
    val brand: String,
    val thumbnail: String,
    val images: List<String>,
    // Extra details for the Product Detail screen. Defaults keep older code and tests working.
    val sku: String = "",
    val weight: String = "",
    val dimensions: String = "",
    val warranty: String = "",
    val shipping: String = "",
    val returnPolicy: String = "",
    val minimumOrderQuantity: Int = 1,
    val reviews: List<Review> = emptyList()
)

// One customer review from the API
data class Review(
    val rating: Int,
    val comment: String,
    val reviewerName: String,
    val date: String
)
