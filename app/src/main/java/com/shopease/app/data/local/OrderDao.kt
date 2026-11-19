package com.shopease.app.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
abstract class OrderDao {

    @Insert
    abstract suspend fun insert(order: OrderEntity): Long

    @Query("DELETE FROM cart_items WHERE userEmail = :email")
    abstract suspend fun clearCart(email: String)

    // Newest orders first, only for the given user
    @Query("SELECT * FROM orders WHERE userEmail = :email ORDER BY placedAt DESC")
    abstract fun observeOrders(email: String): Flow<List<OrderEntity>>

    // Saves the order and empties the cart in one transaction: both happen, or neither does
    @Transaction
    open suspend fun insertOrderAndClearCart(order: OrderEntity): Long {
        val orderId = insert(order)
        clearCart(order.userEmail) // only this user's cart
        return orderId
    }
    }
