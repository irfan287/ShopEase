package com.shopease.app.notification

import android.Manifest
import android.annotation.SuppressLint
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.shopease.app.MainActivity
import com.shopease.app.R
import com.shopease.app.data.model.OrderStatus

// Builds and shows the "Order placed / shipped / delivered" notifications
object OrderNotifications {

    const val CHANNEL_ID = "order_updates"
    const val EXTRA_OPEN_ORDERS = "open_orders"

    // Android 8+ needs a channel before any notification can be shown
    fun createChannel(context: Context) {
        val channel = NotificationChannel(
            CHANNEL_ID,
            "Order updates",
            NotificationManager.IMPORTANCE_DEFAULT
        ).apply {
            description = "Placed, shipped and delivered updates for your orders"
        }
        context.getSystemService(NotificationManager::class.java)
            .createNotificationChannel(channel)
    }

    // 2 -> "SE00002" (same number the My Orders screen shows)
    fun orderNumber(orderId: Long): String = "SE" + orderId.toString().padStart(5, '0')

    fun title(status: OrderStatus): String = when (status) {
        OrderStatus.PLACED -> "Order placed"
        OrderStatus.SHIPPED -> "Order shipped"
        OrderStatus.DELIVERED -> "Order delivered"
    }

    fun message(orderNumber: String, status: OrderStatus): String = when (status) {
        OrderStatus.PLACED -> "Your order #$orderNumber has been placed. We'll let you know when it ships."
        OrderStatus.SHIPPED -> "Good news! Your order #$orderNumber has been shipped."
        OrderStatus.DELIVERED -> "Your order #$orderNumber has been delivered. Enjoy your purchase!"
    }

    @SuppressLint("MissingPermission") // permission is checked at the top
    fun show(context: Context, orderId: Long, status: OrderStatus) {
        // Android 13+: user denied the permission -> silently skip, app keeps working
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS)
            != PackageManager.PERMISSION_GRANTED
        ) return

        // Tap -> open MainActivity, which then navigates to My Orders
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            putExtra(EXTRA_OPEN_ORDERS, true)
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            orderId.toInt(),
            intent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        val text = message(orderNumber(orderId), status)
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(title(status))
            .setContentText(text)
            .setStyle(NotificationCompat.BigTextStyle().bigText(text))
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .build()

        // Same id per order -> "shipped" replaces "placed" instead of stacking
        NotificationManagerCompat.from(context).notify(orderId.toInt(), notification)
    }
}
