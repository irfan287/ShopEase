package com.shopease.app.data.repository

import com.shopease.app.data.model.Product

// Fallback when the AI is unavailable: a simple keyword + price search over our own catalogue.
object LocalRecommender {

    // Words that don't help to find a product
    private val STOP_WORDS = setOf(
        "suggest", "show", "the", "for", "under", "below", "less", "than", "best", "good",
        "with", "and", "want", "need", "buy", "some", "any", "please", "idea", "ideas",
        "price", "cheap", "budget", "what", "which", "are", "you", "can", "give", "recommend"
    )

    // "under ₹20,000", "below 2000", "within 20k", "upto Rs 5000"
    private val PRICE_REGEX = Regex(
        """(?:under|below|less than|within|upto|up to)\s*(?:₹|rs\.?|inr)?\s*([\d,]+)\s*(k)?""",
        RegexOption.IGNORE_CASE
    )

    fun recommend(question: String, catalogue: List<Product>, limit: Int = 4): List<Product> {
        val text = question.lowercase()

        // 1. Price limit, if the user gave one
        val maxPrice = PRICE_REGEX.find(text)?.let { match ->
            val number = match.groupValues[1].replace(",", "").toDoubleOrNull()
            if (number != null && match.groupValues[2].isNotEmpty()) number * 1000 else number
        }

        // 2. Useful keywords ("phones" -> "phone", so it matches "smartphones")
        val keywords = text.replace(PRICE_REGEX, " ")
            .split(Regex("[^a-z0-9]+"))
            .filter { it.length > 2 && it !in STOP_WORDS }
            .map { it.removeSuffix("s") }
        if (keywords.isEmpty()) return emptyList()

        // 3. Score each product by how many keywords match its name, brand or category,
        //    then the best matches first, higher rating first
        return catalogue
            .filter { maxPrice == null || it.price <= maxPrice }
            .map { product ->
                val searchable = "${product.title} ${product.brand} ${product.category}".lowercase()
                product to keywords.count { searchable.contains(it) }
            }
            .filter { (_, score) -> score > 0 }
            .sortedWith(
                compareByDescending<Pair<Product, Int>> { it.second }
                    .thenByDescending { it.first.rating }
            )
            .take(limit)
            .map { it.first }
    }
}
