package com.shopease.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.shopease.app.notification.OrderNotifications
import com.shopease.app.ui.navigation.AppNavGraph
import com.shopease.app.ui.theme.ShopEaseTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    private val viewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        // Must be called before super.onCreate()
        val splashScreen = installSplashScreen()
        super.onCreate(savedInstanceState)
        // Keep the logo on screen until we know whether to open Login or Home,
        // so a logged-in user never sees the Login screen flash
        splashScreen.setKeepOnScreenCondition { viewModel.startDestination.value == null }
        enableEdgeToEdge()
        // Opened by tapping an order notification? (fresh start only, not on rotation)
        val openOrders = savedInstanceState == null &&
                intent.getBooleanExtra(OrderNotifications.EXTRA_OPEN_ORDERS, false)
        setContent {
            ShopEaseTheme {
                val startDestination by viewModel.startDestination.collectAsStateWithLifecycle()
                val destination = startDestination
                if (destination == null) {
                    // Short wait while the saved session is read
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }
                } else {
                    AppNavGraph(startDestination = destination, openOrders = openOrders)
                }
            }
        }
    }
}