package com.shopease.app.ui.assistant

import androidx.compose.runtime.Composable
import com.shopease.app.ui.components.PlaceholderScreen

@Composable
fun AssistantScreen(onBackClick: () -> Unit) {
    PlaceholderScreen(
        title = "AI Shopping Assistant",
        description = "This feature is coming soon",
        onBackClick = onBackClick
    )
}