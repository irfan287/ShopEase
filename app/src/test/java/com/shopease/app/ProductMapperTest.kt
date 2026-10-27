package com.shopease.app

import com.shopease.app.data.remote.ProductDto
import com.shopease.app.data.remote.toProduct
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ProductMapperTest {

    @Test
    fun `price is converted to INR and discount is applied`() {
        val dto = ProductDto(
            id = 1, title = "Phone", description = "A phone", category = "smartphones",
            price = 10.0, discountPercentage = 10.0, rating = 4.5, stock = 5,
            brand = "Brand", thumbnail = "thumb.png", images = listOf("a.png")
        )

        val product = dto.toProduct()

        // 10 USD x 85 = 850 INR MRP; 10% off = 765 INR selling price
        assertEquals(850.0, product.mrp, 0.001)
        assertEquals(765.0, product.price, 0.001)
    }

    @Test
    fun `missing fields from the API get safe defaults`() {
        val dto = ProductDto(
            id = 2, title = null, description = null, category = null,
            price = null, discountPercentage = null, rating = null, stock = null,
            brand = null, thumbnail = null, images = null
        )

        val product = dto.toProduct()

        assertEquals("", product.title)
        assertEquals("Generic", product.brand)
        assertEquals(0.0, product.price, 0.001)
        assertTrue(product.images.isEmpty())
    }
}