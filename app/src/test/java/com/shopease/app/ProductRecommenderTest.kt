package com.shopease.app

import com.shopease.app.data.model.Product
import com.shopease.app.data.model.ProductRecommender
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ProductRecommenderTest {

    private fun product(id: Int, category: String, rating: Double, stock: Int = 10) =
        Product(
            id = id,
            title = "Product $id",
            description = "",
            category = category,
            price = 1000.0,
            mrp = 1000.0,
            discountPercentage = 0.0,
            rating = rating,
            stock = stock,
            brand = "",
            thumbnail = "",
            images = emptyList()
        )

    private val laptopA = product(1, "laptops", 4.5)
    private val laptopB = product(2, "laptops", 4.9)
    private val phone = product(3, "smartphones", 4.8)
    private val watch = product(4, "mens-watches", 5.0, stock = 0) // out of stock

    private val catalogue = listOf(laptopA, laptopB, phone, watch)

    @Test
    fun `new user gets top-rated products that are in stock`() {
        val result = ProductRecommender.recommend(catalogue, interestIds = emptySet())

        assertEquals(listOf(laptopB, phone, laptopA), result) // watch is out of stock
    }

    @Test
    fun `user who liked a laptop gets other laptops, not the same one`() {
        val result = ProductRecommender.recommend(catalogue, interestIds = setOf(laptopA.id))

        assertEquals(listOf(laptopB), result)
        assertTrue(laptopA !in result)
    }

    @Test
    fun `category the user likes most comes first`() {
        val laptopC = product(5, "laptops", 4.0)
        val phone2 = product(6, "smartphones", 4.7)
        val all = listOf(laptopA, laptopB, laptopC, phone, phone2)

        // two laptops and one phone saved -> laptops rank above phones
        val result =
            ProductRecommender.recommend(all, interestIds = setOf(laptopA.id, laptopB.id, phone.id))

        assertEquals(listOf(laptopC, phone2), result)
    }
}
