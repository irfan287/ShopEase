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
        AddressEntity::class
    ],
    version = 6, // 5 -> 6: checkout details in orders
    exportSchema = false
)
@TypeConverters(OrderItemsConverter::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun cartDao(): CartDao
    abstract fun userDao(): UserDao
    abstract fun orderDao(): OrderDao
    abstract fun wishlistDao(): WishlistDao

    abstract fun addressDao(): AddressDao

}