package com.shopease.app.ui.orders

import androidx.compose.runtime.Composable
import com.shopease.app.ui.components.PlaceholderScreen

@Composable
fun OrdersScreen(
    onBackClick: () -> Unit,
    onContinueShoppingClick: () -> Unit
) {
    PlaceholderScreen(
        title = "My Orders",
        description = "Order history Day 8 mein aayegi.",
        onBackClick = onBackClick,
        actions = listOf("Continue Shopping" to onContinueShoppingClick)
    )
}