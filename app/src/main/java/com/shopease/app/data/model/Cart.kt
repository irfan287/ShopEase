package com.shopease.app.data.model

data class CartItem(
    val productId: Int,
    val title: String,
    val thumbnail: String,
    val price: Double,
    val mrp: Double,
    val quantity: Int
)

data class CartSummary(
    val itemCount: Int,
    val totalMrp: Double,
    val totalPrice: Double
) {
    val savings: Double get() = totalMrp - totalPrice
}

// Business rules for the cart, kept free of Android code so they are easy to unit test.
object CartCalculator {

    const val MAX_QUANTITY_PER_ITEM = 10

    fun summarize(items: List<CartItem>): CartSummary = CartSummary(
        itemCount = items.sumOf { it.quantity },
        totalMrp = items.sumOf { it.mrp * it.quantity },
        totalPrice = items.sumOf { it.price * it.quantity }
    )
}