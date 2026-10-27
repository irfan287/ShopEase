package com.shopease.app.ui.home

import com.shopease.app.data.model.Product

enum class SortOption(val label: String, val shortLabel: String) {
    RELEVANCE("Relevance", "Sort"),
    PRICE_LOW_TO_HIGH("Price: Low to High", "Price ↑"),
    PRICE_HIGH_TO_LOW("Price: High to Low", "Price ↓"),
    RATING("Customer Rating", "Rating"),
    DISCOUNT("Discount", "Discount")
}

// Relevance keeps the existing order (featured categories first)
fun List<Product>.applySort(option: SortOption): List<Product> = when (option) {
    SortOption.RELEVANCE -> this
    SortOption.PRICE_LOW_TO_HIGH -> sortedBy { it.price }
    SortOption.PRICE_HIGH_TO_LOW -> sortedByDescending { it.price }
    SortOption.RATING -> sortedByDescending { it.rating }
    SortOption.DISCOUNT -> sortedByDescending { it.discountPercentage }
}
