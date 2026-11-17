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

    @Test
    fun `short keyword men does not match womens products`() {
        val mensWatch = product(6, "Rolex Cellini", "mens-watches", 6_97_067.0, 4.97)
        val womensBag = product(7, "Leather Bag", "womens-bags", 10_622.0, 4.92)

        val result = LocalRecommender.recommend("best for men", listOf(mensWatch, womensBag))

        assertEquals(listOf(mensWatch), result) // the women's bag must not appear
    }

    @Test
    fun `specific keyword ranks above short keyword`() {
        val perfume = product(8, "Calvin Klein CK One", "fragrances", 4_169.0, 4.37)
        val mensWatch = product(9, "Rolex Cellini", "mens-watches", 6_97_067.0, 4.97)

        val result =
            LocalRecommender.recommend("Best fragrance for men", listOf(mensWatch, perfume))

        assertEquals(
            listOf(perfume, mensWatch),
            result
        ) // fragrance first, even with a lower rating
    }
    @Test
    fun `phone does not return earphones or chargers`() {
        val earphones = product(10, "Beats Flex Wireless Earphones", "mobile-accessories", 4_006.0, 4.24)
        val charger = product(11, "Apple iPhone Charger", "mobile-accessories", 1_384.0, 4.15)

        val result = LocalRecommender.recommend(
            "Suggest a phone under ₹20,000",
            catalogue + earphones + charger
        )

        assertEquals(listOf(realme, vivo), result) // same question as the live bug on 16/11
    }

    @Test
    fun `accessory search still works when no category matches`() {
        val charger = product(11, "Apple iPhone Charger", "mobile-accessories", 1_384.0, 4.15)

        val result = LocalRecommender.recommend("charger", catalogue + charger)

        assertEquals(listOf(charger), result)
    }
}
