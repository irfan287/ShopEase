package com.shopease.app

import android.app.Application
import com.shopease.app.notification.OrderNotifications
import dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp
class ShopEaseApp : Application() {

    override fun onCreate() {
        super.onCreate()
        // The "Order updates" channel must exist before any notification is shown
        OrderNotifications.createChannel(this)
    }
}
