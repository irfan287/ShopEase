package com.shopease.app.data.remote

import com.shopease.app.data.model.Product
import com.shopease.app.data.model.Review
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale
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
    val images: List<String>?,
    // Extra fields DummyJSON already sends (null-safe, with defaults for older tests)
    val sku: String? = null,
    val weight: Double? = null,
    val dimensions: DimensionsDto? = null,
    val warrantyInformation: String? = null,
    val shippingInformation: String? = null,
    val returnPolicy: String? = null,
    val minimumOrderQuantity: Int? = null,
    val reviews: List<ReviewDto>? = null
)

data class DimensionsDto(
    val width: Double?,
    val height: Double?,
    val depth: Double?
)

data class ReviewDto(
    val rating: Int?,
    val comment: String?,
    val date: String?,
    val reviewerName: String?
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
        images = images.orEmpty(),
        sku = sku.orEmpty(),
        weight = weight?.let { formatNumber(it) + " kg" }.orEmpty(),
        dimensions = dimensions?.toDisplayText().orEmpty(),
        warranty = warrantyInformation.orEmpty(),
        shipping = shippingInformation.orEmpty(),
        returnPolicy = returnPolicy.orEmpty(),
        minimumOrderQuantity = minimumOrderQuantity ?: 1,
        reviews = reviews.orEmpty().map { it.toReview() }
    )
}

// "23.17 × 14.43 × 28.01 cm"
private fun DimensionsDto.toDisplayText(): String? {
    val w = width ?: return null
    val h = height ?: return null
    val d = depth ?: return null
    return "${formatNumber(w)} × ${formatNumber(h)} × ${formatNumber(d)} cm"
}

private fun ReviewDto.toReview() = Review(
    rating = (rating ?: 0).coerceIn(0, 5),
    comment = comment.orEmpty(),
    reviewerName = reviewerName ?: "Customer",
    date = formatReviewDate(date)
)

// "2025-04-30T09:41:02.053Z" -> "30 Apr 2025"; anything unexpected -> ""
private fun formatReviewDate(raw: String?): String = runCatching {
    LocalDate.parse(raw!!.take(10))
        .format(DateTimeFormatter.ofPattern("d MMM yyyy", Locale.ENGLISH))
}.getOrDefault("")

// 4.0 -> "4", 23.17 -> "23.17"
private fun formatNumber(value: Double): String =
    if (value % 1.0 == 0.0) value.toInt().toString() else "%.2f".format(Locale.ENGLISH, value)
