package com.shopease.app.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.shopease.app.ui.address.AddressFormScreen
import com.shopease.app.ui.address.AddressListScreen
import com.shopease.app.ui.assistant.AssistantScreen
import com.shopease.app.ui.cart.CartScreen
import com.shopease.app.ui.checkout.CheckoutScreen
import com.shopease.app.ui.detail.ProductDetailScreen
import com.shopease.app.ui.home.HomeScreen
import com.shopease.app.ui.login.LoginScreen
import com.shopease.app.ui.login.LoginViewModel
import com.shopease.app.ui.orders.OrdersScreen
import com.shopease.app.ui.profile.AccountDetailsScreen
import com.shopease.app.ui.profile.ProfileScreen
import com.shopease.app.ui.signup.SignUpScreen
import com.shopease.app.ui.wishlist.WishlistScreen

@Composable
fun AppNavGraph(
    startDestination: String,
    openOrders: Boolean = false
    ) {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = startDestination,
    ) {
        composable(Screen.Login.route) { backStackEntry ->
            // Sign Up puts the new email into this entry's SavedStateHandle
            val registeredEmail by backStackEntry.savedStateHandle
                .getStateFlow<String?>(LoginViewModel.KEY_REGISTERED_EMAIL, null)
                .collectAsStateWithLifecycle()

            LoginScreen(
                registeredEmail = registeredEmail,
                onRegisteredEmailHandled = {
                    backStackEntry.savedStateHandle[LoginViewModel.KEY_REGISTERED_EMAIL] = null
                },
                onLoginSuccess = {
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.Login.route) { inclusive = true }
                    }
                },
                onSignUpClick = { navController.navigate(Screen.SignUp.route) }
            )
        }

        composable(Screen.SignUp.route) {
            SignUpScreen(
                onBackClick = { navController.popBackStack() },
                onSignUpSuccess = { email ->
                    // Hand the new email back to the Login screen, then return to it
                    navController.previousBackStackEntry
                        ?.savedStateHandle
                        ?.set(LoginViewModel.KEY_REGISTERED_EMAIL, email)
                    navController.popBackStack()
                }
            )
        }

        composable(Screen.Home.route) {
            HomeScreen(
                onProductClick = { id ->
                    navController.navigate(Screen.ProductDetail.createRoute(id))
                },
                onCartClick = { navController.navigate(Screen.Cart.route) },
                onProfileClick = { navController.navigate(Screen.Profile.route) },
                onAssistantClick = { navController.navigate(Screen.Assistant.route) }
            )
        }

        composable(
            route = Screen.ProductDetail.route,
            arguments = listOf(navArgument("productId") { type = NavType.IntType })
        ) {
            ProductDetailScreen(
                onBackClick = { navController.popBackStack() },
                onAddToCartClick = { navController.navigate(Screen.Cart.route) },
                onProductClick = { id -> navController.navigate(Screen.ProductDetail.createRoute(id)) },
            )
        }

        composable(Screen.Cart.route) {
            CartScreen(
                onBackClick = { navController.popBackStack() },
                onCheckoutClick = { navController.navigate(Screen.Checkout.route) },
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
            AssistantScreen(
                onBackClick = { navController.popBackStack() },
                onProductClick = { productId ->
                    navController.navigate(Screen.ProductDetail.createRoute(productId))
                }
            )
        }

        composable(Screen.Profile.route) {
            ProfileScreen(
                onBackClick = { navController.popBackStack() },
                onAccountDetailsClick = { navController.navigate(Screen.AccountDetails.route) },
                onOrderHistoryClick = { navController.navigate(Screen.Orders.route) },
                onWishlistClick = { navController.navigate(Screen.Wishlist.route) },
                onAddressesClick = { navController.navigate(Screen.Addresses.route) },
                onLoggedOut = {
                    navController.navigate(Screen.Login.route) {
                        // Clear the whole back stack so Back cannot return to Home
                        popUpTo(navController.graph.id) { inclusive = true }
                    }
                }
            )
        }

        composable(Screen.AccountDetails.route) {
            AccountDetailsScreen(onBackClick = { navController.popBackStack() })
        }
        composable(Screen.Wishlist.route) {
            WishlistScreen(
                onBackClick = { navController.popBackStack() },
                onProductClick = { id ->
                    navController.navigate(Screen.ProductDetail.createRoute(id))
                }
            )
        }
        composable(Screen.Addresses.route) {
            AddressListScreen(
                onBackClick = { navController.popBackStack() },
                onAddClick = { navController.navigate(Screen.AddressForm.createRoute()) },
                onEditClick = { id -> navController.navigate(Screen.AddressForm.createRoute(id)) }
            )
        }

        composable(
            route = Screen.AddressForm.route,
            arguments = listOf(navArgument("addressId") { type = NavType.IntType })
        ) {
            AddressFormScreen(
                onBackClick = { navController.popBackStack() },
                onSaved = { navController.popBackStack() }
            )
        }
        composable(Screen.Checkout.route) {
            CheckoutScreen(
                onBackClick = { navController.popBackStack() },
                onAddAddressClick = { navController.navigate(Screen.AddressForm.createRoute()) },
                onOrderPlaced = {
                    navController.navigate(Screen.Orders.route) {
                        // Cart and Checkout leave the back stack: Back from My Orders goes Home
                        popUpTo(Screen.Cart.route) { inclusive = true }
                    }
                }
            )
        }
    }
    // Notification tap -> go straight to My Orders (only when logged in)
    LaunchedEffect(openOrders) {
        if (openOrders && startDestination != Screen.Login.route) {
            navController.navigate(Screen.Orders.route) { launchSingleTop = true }
        }
    }
}
