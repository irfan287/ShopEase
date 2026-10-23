package com.shopease.app.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.shopease.app.ui.assistant.AssistantScreen
import com.shopease.app.ui.cart.CartScreen
import com.shopease.app.ui.detail.ProductDetailScreen
import com.shopease.app.ui.home.HomeScreen
import com.shopease.app.ui.login.LoginScreen
import com.shopease.app.ui.orders.OrdersScreen

@Composable
fun AppNavGraph() {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = Screen.Login.route
    ) {
        composable(Screen.Login.route) {
            LoginScreen(
                onLoginClick = {
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.Login.route) { inclusive = true }
                    }
                }
            )
        }

        composable(Screen.Home.route) {
            HomeScreen(
                onProductClick = { id ->
                    navController.navigate(Screen.ProductDetail.createRoute(id))
                },
                onCartClick = { navController.navigate(Screen.Cart.route) },
                onOrdersClick = { navController.navigate(Screen.Orders.route) },
                onAssistantClick = { navController.navigate(Screen.Assistant.route) }
            )
        }

        composable(
            route = Screen.ProductDetail.route,
            arguments = listOf(navArgument("productId") { type = NavType.IntType })
        ) { backStackEntry ->
            val productId = backStackEntry.arguments?.getInt("productId") ?: 0
            ProductDetailScreen(
                productId = productId,
                onBackClick = { navController.popBackStack() },
                onAddToCartClick = { navController.navigate(Screen.Cart.route) }
            )
        }

        composable(Screen.Cart.route) {
            CartScreen(
                onBackClick = { navController.popBackStack() },
                onCheckoutClick = {
                    navController.navigate(Screen.Orders.route) {
                        popUpTo(Screen.Home.route)
                    }
                }
            )
        }

        composable(Screen.Orders.route) {
            OrdersScreen(
                onBackClick = { navController.popBackStack() },
                onContinueShoppingClick = {
                    navController.popBackStack(Screen.Home.route, inclusive = false)
                }
            )
        }

        composable(Screen.Assistant.route) {
            AssistantScreen(onBackClick = { navController.popBackStack() })
        }
    }
}