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

    private val WORD_SPLIT = Regex("[^a-z0-9]+")

    // Keywords this short must match a whole word: "men" should match "mens", not "womens"
    private const val SHORT_KEYWORD_LENGTH = 3

    fun recommend(question: String, catalogue: List<Product>, limit: Int = 4): List<Product> {
        val text = question.lowercase()

        // 1. Price limit, if the user gave one
        val maxPrice = PRICE_REGEX.find(text)?.let { match ->
            val number = match.groupValues[1].replace(",", "").toDoubleOrNull()
            if (number != null && match.groupValues[2].isNotEmpty()) number * 1000 else number
        }

        // 2. Useful keywords ("phones" -> "phone", so it matches "smartphones")
        val keywords = toWords(text.replace(PRICE_REGEX, " "))
            .filter { it.length > 2 && it !in STOP_WORDS }
        if (keywords.isEmpty()) return emptyList()

        // 3. Score each product by how many keywords match its name, brand or category.
        //    Longer keywords are more specific ("fragrance" beats "men"), so they count more.
        val scored = catalogue
            .filter { maxPrice == null || it.price <= maxPrice }
            .map { product ->
                val words = toWords("${product.title} ${product.brand} ${product.category}")
                val categoryWords = toWords(product.category)
                ScoredProduct(
                    product = product,
                    score = keywords.filter { matches(it, words) }.sumOf { it.length },
                    matchesCategory = keywords.any { matches(it, categoryWords) }
                )
            }
            .filter { it.score > 0 }

        // 4. If the question names a category ("phone" -> smartphones), keep only that category,
        //    so "phone" doesn't also bring earphones or an iPhone charger
        val candidates = scored.filter { it.matchesCategory }.ifEmpty { scored }

        // 5. Best matches first, then higher rating
        return candidates
            .sortedWith(
                compareByDescending<ScoredProduct> { it.score }
                    .thenByDescending { it.product.rating }
            )
            .take(limit)
            .map { it.product }
    }

    // Lower-case words without a plural "s": "Womens-Bags" -> ["women", "bag"]
    private fun toWords(text: String): List<String> =
        text.lowercase()
            .split(WORD_SPLIT)
            .filter { it.isNotBlank() }
            .map { it.removeSuffix("s") }

    // Short keyword: the whole word must match. Longer keyword: can be part of a word.
    private fun matches(keyword: String, words: List<String>): Boolean =
        if (keyword.length <= SHORT_KEYWORD_LENGTH) {
            words.any { it == keyword }
        } else {
            words.any { it.contains(keyword) }
        }

    // A product with its match score, and whether a keyword matched its category
    private data class ScoredProduct(
        val product: Product,
        val score: Int,
        val matchesCategory: Boolean
    )
}