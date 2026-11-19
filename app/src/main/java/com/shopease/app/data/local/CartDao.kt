package com.shopease.app.data.local

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface CartDao {

    // Flow: the UI updates automatically whenever this user's cart changes
    @Query("SELECT * FROM cart_items WHERE userEmail = :email ORDER BY addedAt ASC")
    fun observeCartItems(email: String): Flow<List<CartItemEntity>>

    @Query("SELECT * FROM cart_items WHERE userEmail = :email AND productId = :productId")
    suspend fun getItem(email: String, productId: Int): CartItemEntity?

    @Upsert
    suspend fun upsert(item: CartItemEntity)

    @Query("DELETE FROM cart_items WHERE userEmail = :email AND productId = :productId")
    suspend fun delete(email: String, productId: Int)

    @Query("DELETE FROM cart_items WHERE userEmail = :email")
    suspend fun clear(email: String)
}
