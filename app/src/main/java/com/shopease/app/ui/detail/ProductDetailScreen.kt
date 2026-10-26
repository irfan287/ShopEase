package com.shopease.app.ui.detail

import androidx.compose.runtime.Composable
import com.shopease.app.ui.components.PlaceholderScreen

@Composable
fun ProductDetailScreen(
    productId: Int,
    onBackClick: () -> Unit,
    onAddToCartClick: () -> Unit
) {
    PlaceholderScreen(
        title = "Product Details",
        description = "Products details are coming soon.",
        onBackClick = onBackClick,
        actions = listOf("Add to Cart" to onAddToCartClick)
    )
}