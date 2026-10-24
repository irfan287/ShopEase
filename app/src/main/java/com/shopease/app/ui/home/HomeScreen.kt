package com.shopease.app.ui.home

import androidx.compose.runtime.Composable
import androidx.hilt.navigation.compose.hiltViewModel
import com.shopease.app.ui.components.PlaceholderScreen

@Composable
fun HomeScreen(
    onProductClick: (Int) -> Unit,
    onCartClick: () -> Unit,
    onOrdersClick: () -> Unit,
    onAssistantClick: () -> Unit,
    viewModel: HomeViewModel = hiltViewModel()
) {
    PlaceholderScreen(
        title = "Home",
        description = "Products API se load ho rahe hain (Logcat check karo).",
        actions = listOf(
            "Open Sample Product (id = 1)" to { onProductClick(1) },
            "Go to Cart" to onCartClick,
            "My Orders" to onOrdersClick,
            "AI Shopping Assistant" to onAssistantClick
        )
    )
}