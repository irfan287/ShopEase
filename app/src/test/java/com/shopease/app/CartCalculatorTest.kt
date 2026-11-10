package com.shopease.app

import com.shopease.app.data.model.CartCalculator
import com.shopease.app.data.model.CartItem
import org.junit.Assert.assertEquals
import org.junit.Test

class CartCalculatorTest {

    @Test
    fun `summary adds up quantity, MRP, price, savings and grand total`() {
        val items = listOf(
            CartItem(
                productId = 1,
                title = "A",
                thumbnail = "",
                price = 100.0,
                mrp = 120.0,
                quantity = 2
            ),
            CartItem(
                productId = 2,
                title = "B",
                thumbnail = "",
                price = 50.0,
                mrp = 50.0,
                quantity = 1
            )
        )

        val summary = CartCalculator.summarize(items)

        assertEquals(3, summary.itemCount)
        assertEquals(290.0, summary.totalMrp, 0.001)
        assertEquals(250.0, summary.totalPrice, 0.001)
        assertEquals(40.0, summary.savings, 0.001)
        // 250 + GST 45 + shipping 49 (below 999)
        assertEquals(344.0, summary.grandTotal, 0.001)
    }

    @Test
    fun `GST is 18 percent rounded to the nearest rupee`() {
        assertEquals(13.0, CartCalculator.gstOn(72.0), 0.001)
        assertEquals(15253.0, CartCalculator.gstOn(84738.0), 0.001)
    }

    @Test
    fun `shipping is 49 below 999 and free from 999`() {
        assertEquals(49.0, CartCalculator.shippingFor(500.0, 1), 0.001)
        assertEquals(0.0, CartCalculator.shippingFor(999.0, 1), 0.001)
        assertEquals(0.0, CartCalculator.shippingFor(0.0, 0), 0.001)
    }
}
