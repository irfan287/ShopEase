package com.shopease.app

import com.shopease.app.data.model.Product
import com.shopease.app.data.repository.LocalRecommender
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class LocalRecommenderTest {

    // A small fake catalogue, so the test never needs the internet
    private fun product(id: Int, title: String, category: String, price: Double, rating: Double) =
        Product(
            id = id,
            title = title,
            description = "",
            category = category,
            price = price,
            mrp = price,
            discountPercentage = 0.0,
            rating = rating,
            stock = 10,
            brand = "",
            thumbnail = "",
            images = emptyList()
        )

    private val realme = product(1, "Realme C35", "smartphones", 10_799.0, 4.2)
    private val vivo = product(2, "Vivo S1", "smartphones", 19_088.0, 3.5)
    private val iphone = product(3, "iPhone 13 Pro", "smartphones", 84_738.0, 4.8)
    private val huawei = product(4, "Huawei Matebook X Pro", "laptops", 1_07_837.0, 4.98)
    private val lenovo = product(5, "Lenovo Yoga 920", "laptops", 87_375.0, 2.86)

    private val catalogue = listOf(realme, vivo, iphone, huawei, lenovo)

    @Test
    fun `phone under 20000 returns only cheaper phones, best rated first`() {
        val result = LocalRecommender.recommend("Suggest a phone under ₹20,000", catalogue)

        assertEquals(listOf(realme, vivo), result) // iPhone is too expensive
    }

    @Test
    fun `price written with k is understood as thousands`() {
        val result = LocalRecommender.recommend("phone under 20k", catalogue)

        assertEquals(listOf(realme, vivo), result)
    }

    @Test
    fun `question with no matching product returns nothing`() {
        val result = LocalRecommender.recommend("hello", catalogue)

        assertTrue(result.isEmpty())
    }

    @Test
    fun `plural word matches category and higher rating comes first`() {
        val result = LocalRecommender.recommend("laptops", catalogue)

        assertEquals(listOf(huawei, lenovo), result)
    }
}
