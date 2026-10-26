package com.shopease.app.ui.cart

import androidx.compose.runtime.Composable
import com.shopease.app.ui.components.PlaceholderScreen

@Composable
fun CartScreen(
    onBackClick: () -> Unit,
    onCheckoutClick: () -> Unit
) {
    PlaceholderScreen(
        title = "My Cart",
        description = "Your cart will appear here. This feature is coming soon.",
        onBackClick = onBackClick,
        actions = listOf("Checkout" to onCheckoutClick)
    )
}