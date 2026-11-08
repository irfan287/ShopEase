package com.shopease.app.data.repository

import com.shopease.app.data.model.CheckoutDetails
import com.shopease.app.data.model.Order
import kotlinx.coroutines.flow.Flow

interface OrderRepository {
    // Orders of the logged-in user, newest first
    val orders: Flow<List<Order>>
    suspend fun placeOrder(): Result<Long>

    // Full checkout: chosen address, payment and coupon are saved with the order
    suspend fun placeOrder(details: CheckoutDetails): Result<Long>
}

class EmptyCartException : Exception("Your cart is empty")

class NotLoggedInException : Exception("Please sign in again")
