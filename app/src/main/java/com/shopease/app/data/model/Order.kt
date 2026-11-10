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
    val placedAt: Long,
    // Checkout details (empty for older orders)
    val discount: Double = 0.0,
    val couponCode: String? = null,
    val deliveryAddress: String = "",
    val billingAddress: String = "",
    val paymentMethod: String = ""
)

// One step of the order timeline: Placed, Shipped or Delivered
data class TimelineStep(
    val status: OrderStatus,
    val time: Long,        // when it happened, or when it is expected
    val isDone: Boolean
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

    // All three steps with their times; steps up to the current status are done
    fun timeline(placedAt: Long, current: OrderStatus): List<TimelineStep> = listOf(
        TimelineStep(OrderStatus.PLACED, placedAt, isDone = true),
        TimelineStep(
            OrderStatus.SHIPPED,
            placedAt + SHIPPED_AFTER_MILLIS,
            isDone = current.ordinal >= OrderStatus.SHIPPED.ordinal
        ),
        TimelineStep(
            OrderStatus.DELIVERED,
            placedAt + DELIVERED_AFTER_MILLIS,
            isDone = current == OrderStatus.DELIVERED
        )
    )
}
