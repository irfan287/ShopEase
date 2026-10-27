package com.shopease.app.data.model

import kotlin.math.round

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
    val gst: Double get() = CartCalculator.gstOn(totalPrice)
    val shipping: Double get() = CartCalculator.shippingFor(totalPrice, itemCount)
    val grandTotal: Double get() = totalPrice + gst + shipping
}

// Business rules for the cart, kept free of Android code so they are easy to unit test.
object CartCalculator {

    const val MAX_QUANTITY_PER_ITEM = 10
    const val GST_RATE = 0.18
    const val FREE_SHIPPING_THRESHOLD = 999.0
    const val SHIPPING_FEE = 49.0

    fun summarize(items: List<CartItem>): CartSummary = CartSummary(
        itemCount = items.sumOf { it.quantity },
        totalMrp = items.sumOf { it.mrp * it.quantity },
        totalPrice = items.sumOf { it.price * it.quantity }
    )

    // 18% GST on the discounted price, rounded to the nearest rupee
    fun gstOn(amount: Double): Double = round(amount * GST_RATE)

    // Free shipping from ₹999; otherwise a flat ₹49
    fun shippingFor(subtotal: Double, itemCount: Int): Double = when {
        itemCount == 0 -> 0.0
        subtotal >= FREE_SHIPPING_THRESHOLD -> 0.0
        else -> SHIPPING_FEE
    }
}
