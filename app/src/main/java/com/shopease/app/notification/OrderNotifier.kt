package com.shopease.app.notification

import android.content.Context
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.workDataOf
import com.shopease.app.data.model.OrderStatus
import com.shopease.app.data.model.OrderStatusCalculator
import dagger.hilt.android.qualifiers.ApplicationContext
import java.util.concurrent.TimeUnit
import javax.inject.Inject

// Interface, so the repository can be unit-tested with a fake (no real WorkManager)
interface OrderNotifier {
    fun scheduleStatusUpdates(orderId: Long)
}

// Real version: schedules 3 background jobs - now, after 2 min, after 5 min
class WorkManagerOrderNotifier @Inject constructor(
    @ApplicationContext private val context: Context
) : OrderNotifier {

    override fun scheduleStatusUpdates(orderId: Long) {
        val requests = listOf(
            OrderStatus.PLACED to 0L,
            OrderStatus.SHIPPED to OrderStatusCalculator.SHIPPED_AFTER_MILLIS,
            OrderStatus.DELIVERED to OrderStatusCalculator.DELIVERED_AFTER_MILLIS
        ).map { (status, delayMillis) ->
            OneTimeWorkRequestBuilder<OrderStatusWorker>()
                .setInitialDelay(delayMillis, TimeUnit.MILLISECONDS)
                .setInputData(
                    workDataOf(
                        OrderStatusWorker.KEY_ORDER_ID to orderId,
                        OrderStatusWorker.KEY_STATUS to status.name
                    )
                )
                .addTag("order_updates")
                .build()
        }
        WorkManager.getInstance(context).enqueue(requests)
    }
}
