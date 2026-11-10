package com.shopease.app.ui.navigation

sealed class Screen(val route: String) {
    data object Login : Screen("login")
    data object SignUp : Screen("sign_up")
    data object Home : Screen("home")
    data object ProductDetail : Screen("product_detail/{productId}") {
        fun createRoute(productId: Int) = "product_detail/$productId"
    }

    data object Cart : Screen("cart")
    data object Orders : Screen("orders")
    data object Assistant : Screen("assistant")
    data object Profile : Screen("profile")
    data object AccountDetails : Screen("account_details")
    data object Wishlist : Screen("wishlist")

    data object Addresses : Screen("addresses")
    data object AddressForm : Screen("address_form/{addressId}") {
        fun createRoute(addressId: Int = 0) = "address_form/$addressId"   // 0 = new address

    }

    data object Checkout : Screen("checkout")
}