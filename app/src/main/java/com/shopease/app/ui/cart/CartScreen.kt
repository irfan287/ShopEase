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
        description = "Cart items Day 7 mein Room database se aayenge.",
        onBackClick = onBackClick,
        actions = listOf("Checkout" to onCheckoutClick)
    )
}