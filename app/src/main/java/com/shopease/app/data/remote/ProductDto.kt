package com.shopease.app.data.remote

import com.shopease.app.data.model.Product
import kotlin.math.round

// DummyJSON returns prices in USD. We show them in INR using a fixed rate.
private const val USD_TO_INR = 85.0

data class ProductsResponse(
    val products: List<ProductDto>?,
    val total: Int?,
    val skip: Int?,
    val limit: Int?
)

data class ProductDto(
    val id: Int,
    val title: String?,
    val description: String?,
    val category: String?,
    val price: Double?,
    val discountPercentage: Double?,
    val rating: Double?,
    val stock: Int?,
    val brand: String?,
    val thumbnail: String?,
    val images: List<String>?
)

data class CategoryDto(
    val slug: String?,
    val name: String?
)

fun ProductDto.toProduct(): Product {
    val discount = discountPercentage ?: 0.0
    val mrpInInr = (price ?: 0.0) * USD_TO_INR
    val sellingPriceInInr = mrpInInr * (1 - discount / 100)

    return Product(
        id = id,
        title = title.orEmpty(),
        description = description.orEmpty(),
        category = category.orEmpty(),
        price = round(sellingPriceInInr),
        mrp = round(mrpInInr),
        discountPercentage = discount,
        rating = rating ?: 0.0,
        stock = stock ?: 0,
        brand = brand ?: "Generic",
        thumbnail = thumbnail.orEmpty(),
        images = images.orEmpty()
    )
}