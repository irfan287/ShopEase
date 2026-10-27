package com.shopease.app.data.model

data class OrderItem(
    val productId: Int,
    val title: String,
    val thumbnail: String,
    val price: Double,
    val quantity: Int
)

data class Order(
    val orderId: Long,
    val items: List<OrderItem>,
    val itemCount: Int,
    val subtotal: Double,
    val gst: Double,
    val shipping: Double,
    val total: Double,
    val placedAt: Long
)

enum class OrderStatus(val label: String) {
    PLACED("Placed"),
    SHIPPED("Shipped"),
    DELIVERED("Delivered")
}

// Simulated delivery: there is no backend, so the status moves forward with time.
object OrderStatusCalculator {

    const val SHIPPED_AFTER_MILLIS = 2 * 60 * 1000L
    const val DELIVERED_AFTER_MILLIS = 5 * 60 * 1000L

    fun statusAt(placedAt: Long, now: Long): OrderStatus {
        val elapsed = now - placedAt
        return when {
            elapsed >= DELIVERED_AFTER_MILLIS -> OrderStatus.DELIVERED
            elapsed >= SHIPPED_AFTER_MILLIS -> OrderStatus.SHIPPED
            else -> OrderStatus.PLACED
        }
    }
}
