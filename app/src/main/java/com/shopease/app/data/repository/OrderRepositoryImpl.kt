package com.shopease.app.data.repository

import com.shopease.app.data.local.CartDao
import com.shopease.app.data.local.OrderDao
import com.shopease.app.data.local.OrderEntity
import com.shopease.app.data.local.SessionManager
import com.shopease.app.data.local.toCartItem
import com.shopease.app.data.local.toOrder
import com.shopease.app.data.model.CartCalculator
import com.shopease.app.data.model.Order
import com.shopease.app.data.model.OrderItem
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import kotlin.coroutines.cancellation.CancellationException
import com.shopease.app.data.model.CheckoutDetails
import com.shopease.app.data.model.CouponCalculator
import com.shopease.app.data.model.toDisplayText
import com.shopease.app.notification.OrderNotifier

class OrderRepositoryImpl @Inject constructor(
    private val orderDao: OrderDao,
    private val cartDao: CartDao,
    private val sessionManager: SessionManager,
    private val orderNotifier: OrderNotifier
) : OrderRepository {

    // Switches to the new user's orders whenever the logged-in user changes
    @OptIn(ExperimentalCoroutinesApi::class)
    override val orders: Flow<List<Order>> = sessionManager.currentUser.flatMapLatest { user ->
        if (user == null) {
            flowOf(emptyList())
        } else {
            orderDao.observeOrders(user.email).map { entities -> entities.map { it.toOrder() } }
        }
    }

    override suspend fun placeOrder(): Result<Long> {
        return try {
            val user = sessionManager.currentUser.first()
                ?: return Result.failure(NotLoggedInException())
            val cartItems = cartDao.observeCartItems().first().map { it.toCartItem() }
            if (cartItems.isEmpty()) return Result.failure(EmptyCartException())

            val summary = CartCalculator.summarize(cartItems)
            val order = OrderEntity(
                userEmail = user.email,
                items = cartItems.map { item ->
                    OrderItem(
                        productId = item.productId,
                        title = item.title,
                        thumbnail = item.thumbnail,
                        price = item.price,
                        quantity = item.quantity
                    )
                },
                itemCount = summary.itemCount,
                subtotal = summary.totalPrice,
                gst = summary.gst,
                shipping = summary.shipping,
                total = summary.grandTotal,
                placedAt = System.currentTimeMillis()
            )
            Result.success(orderDao.insertOrderAndClearCart(order))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    override suspend fun placeOrder(details: CheckoutDetails): Result<Long> {
        return try {
            val user = sessionManager.currentUser.first()
                ?: return Result.failure(NotLoggedInException())
            val cartItems = cartDao.observeCartItems().first().map { it.toCartItem() }
            if (cartItems.isEmpty()) return Result.failure(EmptyCartException())

            // Same totals the user saw on the Checkout screen, including the coupon
            val summary = CouponCalculator.summarize(cartItems, details.coupon)
            val order = OrderEntity(
                userEmail = user.email,
                items = cartItems.map { item ->
                    OrderItem(
                        productId = item.productId,
                        title = item.title,
                        thumbnail = item.thumbnail,
                        price = item.price,
                        quantity = item.quantity
                    )
                },
                itemCount = summary.itemCount,
                subtotal = summary.subtotal,
                gst = summary.gst,
                shipping = summary.shipping,
                total = summary.grandTotal,
                placedAt = System.currentTimeMillis(),
                discount = summary.discount,
                couponCode = details.coupon?.code,
                deliveryAddress = details.deliveryAddress.toDisplayText(),
                billingAddress = details.billingAddress.toDisplayText(),
                paymentMethod = details.paymentMethod.label
            )
            val orderId = orderDao.insertOrderAndClearCart(order)
            // Order is saved -> schedule Placed / Shipped / Delivered notifications
            orderNotifier.scheduleStatusUpdates(orderId)
            Result.success(orderId)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
