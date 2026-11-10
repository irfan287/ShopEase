package com.shopease.app

import com.shopease.app.data.model.CartItem
import com.shopease.app.data.model.CouponCalculator
import com.shopease.app.data.model.CouponResult
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CouponCalculatorTest {

    private fun item(price: Double) =
        CartItem(
            productId = 1,
            title = "Item",
            thumbnail = "",
            price = price,
            mrp = price,
            quantity = 1
        )

    @Test
    fun `SHOPEASE10 gives 10 percent off`() {
        val result = CouponCalculator.apply("shopease10", subtotal = 2000.0) // lowercase also works

        assertTrue(result is CouponResult.Applied)
        assertEquals(200.0, (result as CouponResult.Applied).discount, 0.0)
    }

    @Test
    fun `SHOPEASE10 discount is capped at 500`() {
        val result =
            CouponCalculator.apply("SHOPEASE10", subtotal = 10_000.0) as CouponResult.Applied

        assertEquals(500.0, result.discount, 0.0)
    }

    @Test
    fun `FLAT100 needs an order of 999 or more`() {
        val result = CouponCalculator.apply("FLAT100", subtotal = 500.0)

        assertEquals(CouponResult.Invalid("FLAT100 is valid on orders of ₹999 or more."), result)
    }

    @Test
    fun `unknown code is invalid`() {
        val result = CouponCalculator.apply("ABC", subtotal = 2000.0)

        assertEquals(CouponResult.Invalid("This coupon code is not valid."), result)
    }

    @Test
    fun `FREESHIP removes shipping on a small order`() {
        val coupon = CouponCalculator.apply("FREESHIP", subtotal = 500.0) as CouponResult.Applied

        val summary = CouponCalculator.summarize(listOf(item(500.0)), coupon)

        assertEquals(0.0, summary.shipping, 0.0)   // normally ₹49 below ₹999
        assertEquals(90.0, summary.gst, 0.0)       // 18% of 500
        assertEquals(590.0, summary.grandTotal, 0.0)
    }

    @Test
    fun `GST is charged on the price after the discount`() {
        val coupon = CouponCalculator.apply("FLAT100", subtotal = 1000.0) as CouponResult.Applied

        val summary = CouponCalculator.summarize(listOf(item(1000.0)), coupon)

        assertEquals(100.0, summary.discount, 0.0)
        assertEquals(162.0, summary.gst, 0.0)        // 18% of 900, not of 1000
        assertEquals(0.0, summary.shipping, 0.0)     // subtotal 1000 >= 999
        assertEquals(1062.0, summary.grandTotal, 0.0) // 1000 - 100 + 162
    }
}
