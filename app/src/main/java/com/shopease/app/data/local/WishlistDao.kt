package com.shopease.app.data.local

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface WishlistDao {

    // Only this user's saved products, newest first
    @Query("SELECT * FROM wishlist WHERE userEmail = :email ORDER BY addedAt DESC")
    fun observeWishlist(email: String): Flow<List<WishlistEntity>>

    @Upsert
    suspend fun upsert(item: WishlistEntity)

    @Query("DELETE FROM wishlist WHERE userEmail = :email AND productId = :productId")
    suspend fun delete(email: String, productId: Int)
}