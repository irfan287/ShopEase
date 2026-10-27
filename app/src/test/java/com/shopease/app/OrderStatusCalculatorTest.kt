package com.shopease.app

import com.shopease.app.data.model.OrderStatus
import com.shopease.app.data.model.OrderStatusCalculator
import org.junit.Assert.assertEquals
import org.junit.Test

class OrderStatusCalculatorTest {

    @Test
    fun `status moves from placed to shipped to delivered over time`() {
        val placedAt = 1_000_000L
        val oneMinute = 60_000L

        assertEquals(OrderStatus.PLACED, OrderStatusCalculator.statusAt(placedAt, placedAt))
        assertEquals(OrderStatus.PLACED, OrderStatusCalculator.statusAt(placedAt, placedAt + oneMinute))
        assertEquals(OrderStatus.SHIPPED, OrderStatusCalculator.statusAt(placedAt, placedAt + 2 * oneMinute))
        assertEquals(OrderStatus.DELIVERED, OrderStatusCalculator.statusAt(placedAt, placedAt + 5 * oneMinute))
    }
}