package com.shopease.app.data.remote

import com.shopease.app.data.model.Product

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

fun ProductDto.toProduct(): Product = Product(
    id = id,
    title = title.orEmpty(),
    description = description.orEmpty(),
    category = category.orEmpty(),
    price = price ?: 0.0,
    discountPercentage = discountPercentage ?: 0.0,
    rating = rating ?: 0.0,
    stock = stock ?: 0,
    brand = brand ?: "Generic",
    thumbnail = thumbnail.orEmpty(),
    images = images.orEmpty()
)
