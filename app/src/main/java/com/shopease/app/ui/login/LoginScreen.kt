package com.shopease.app.ui.login

import androidx.compose.runtime.Composable
import com.shopease.app.ui.components.PlaceholderScreen

@Composable
fun LoginScreen(onLoginClick: () -> Unit) {
    PlaceholderScreen(
        title = "ShopEase",
        description = "Welcome to ShopEase. Login form Day 6 mein aayega.",
        actions = listOf("Login" to onLoginClick)
    )
}