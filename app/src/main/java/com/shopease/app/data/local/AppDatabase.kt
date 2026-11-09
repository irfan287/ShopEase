package com.shopease.app.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters

@Database(
    entities = [
        CartItemEntity::class,
        UserEntity::class,
        OrderEntity::class,
        WishlistEntity::class,
        AddressEntity::class,
        ChatMessageEntity::class
    ],
    version = 7, // 6 -> 7: AI chat history
    exportSchema = false
)
@TypeConverters(OrderItemsConverter::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun cartDao(): CartDao
    abstract fun userDao(): UserDao
    abstract fun orderDao(): OrderDao
    abstract fun wishlistDao(): WishlistDao
    abstract fun addressDao(): AddressDao
    abstract fun chatDao(): ChatDao
}
