package com.shopease.app.notification

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.shopease.app.data.model.OrderStatus

// Runs in the background (even if the app is closed) and shows one status notification
class OrderStatusWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        val orderId = inputData.getLong(KEY_ORDER_ID, -1L)
        val status = inputData.getString(KEY_STATUS)
            ?.let { name -> OrderStatus.entries.firstOrNull { it.name == name } }

        if (orderId < 0 || status == null) return Result.failure()

        OrderNotifications.show(applicationContext, orderId, status)
        return Result.success()
    }

    companion object {
        const val KEY_ORDER_ID = "order_id"
        const val KEY_STATUS = "status"
    }
}
