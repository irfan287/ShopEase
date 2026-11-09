package com.shopease.app.data.model

// "Recommended for you": products from the categories the user already likes
// (wishlist, cart, past orders). Plain Kotlin, so it is easy to unit test.
object ProductRecommender {

    fun recommend(catalogue: List<Product>, interestIds: Set<Int>, limit: Int = 10): List<Product> {
        val topRated = catalogue
            .filter { it.id !in interestIds && it.stock > 0 }
            .sortedByDescending { it.rating }
            .take(limit)

        // How many times each category appears in what the user saved, added or bought
        val byId = catalogue.associateBy { it.id }
        val categoryScore = interestIds
            .mapNotNull { byId[it]?.category }
            .groupingBy { it }
            .eachCount()
        if (categoryScore.isEmpty()) return topRated   // new user: show the best-rated products

        return catalogue
            .filter { it.category in categoryScore && it.id !in interestIds && it.stock > 0 }
            .sortedWith(
                compareByDescending<Product> { categoryScore[it.category] ?: 0 }
                    .thenByDescending { it.rating }
            )
            .take(limit)
            .ifEmpty { topRated }
    }
}
