package com.shopease.app.ui.home

import androidx.compose.runtime.Composable
import com.shopease.app.ui.components.PlaceholderScreen

@Composable
fun HomeScreen(
    onProductClick: (Int) -> Unit,
    onCartClick: () -> Unit,
    onOrdersClick: () -> Unit,
    onAssistantClick: () -> Unit
) {
    PlaceholderScreen(
        title = "Home",
        description = "Products list Day 5 mein API se aayegi.",
        actions = listOf(
            "Open Sample Product (id = 1)" to { onProductClick(1) },
            "Go to Cart" to onCartClick,
            "My Orders" to onOrdersClick,
            "AI Shopping Assistant" to onAssistantClick
        )
    )
}