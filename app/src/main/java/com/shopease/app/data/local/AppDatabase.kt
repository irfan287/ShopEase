package com.shopease.app.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters

@Database(
    entities = [
        CartItemEntity::class,
        UserEntity::class,
        OrderEntity::class,
        WishlistEntity::class
    ],
    version = 4, // 3 -> 4: wishlist table added
    exportSchema = false
)
@TypeConverters(OrderItemsConverter::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun cartDao(): CartDao
    abstract fun userDao(): UserDao
    abstract fun orderDao(): OrderDao
    abstract fun wishlistDao(): WishlistDao
}