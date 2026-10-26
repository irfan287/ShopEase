package com.shopease.app.data.local

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(
    entities = [CartItemEntity::class, UserEntity::class],
    version = 2,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun cartDao(): CartDao
    abstract fun userDao(): UserDao
}