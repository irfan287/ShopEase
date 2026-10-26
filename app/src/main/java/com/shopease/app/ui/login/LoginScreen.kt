package com.shopease.app.ui.login

import androidx.compose.runtime.Composable
import com.shopease.app.ui.components.PlaceholderScreen

@Composable
fun LoginScreen(onLoginClick: () -> Unit) {
    PlaceholderScreen(
        title = "ShopEase",
        description = "Welcome to ShopEase. Sign in to Start Shopping.",
        actions = listOf("Login" to onLoginClick)
    )
}