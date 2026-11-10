package com.shopease.app

import com.shopease.app.data.model.OrderStatus
import com.shopease.app.notification.OrderNotifications
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class OrderNotificationsTest {

    @Test
    fun `order number is padded to five digits`() {
        assertEquals("SE00002", OrderNotifications.orderNumber(2L))
        assertEquals("SE12345", OrderNotifications.orderNumber(12345L))
    }

    @Test
    fun `shipped notification has the right title and order number`() {
        val text = OrderNotifications.message("SE00002", OrderStatus.SHIPPED)

        assertEquals("Order shipped", OrderNotifications.title(OrderStatus.SHIPPED))
        assertTrue(text.contains("#SE00002"))
        assertTrue(text.contains("shipped"))
    }
}