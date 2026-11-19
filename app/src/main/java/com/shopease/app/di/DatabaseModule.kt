package com.shopease.app.di

import android.content.Context
import androidx.room.Room
import com.shopease.app.data.local.AddressDao
import com.shopease.app.data.local.AppDatabase
import com.shopease.app.data.local.CartDao
import com.shopease.app.data.local.ChatDao
import com.shopease.app.data.local.OrderDao
import com.shopease.app.data.local.UserDao
import com.shopease.app.data.local.WishlistDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): AppDatabase {
        return Room.databaseBuilder(context, AppDatabase::class.java, "shopease.db")
            // Development only: rebuilds the database when its version changes
            .addMigrations(AppDatabase.MIGRATION_7_8) // keeps users and orders when the cart table changes
            .fallbackToDestructiveMigration(dropAllTables = true)
            .build()
    }

    @Provides
    fun provideCartDao(database: AppDatabase): CartDao = database.cartDao()

    @Provides
    fun provideUserDao(database: AppDatabase): UserDao = database.userDao()

    @Provides
    fun provideOrderDao(database: AppDatabase): OrderDao = database.orderDao()

    @Provides
    fun provideWishlistDao(database: AppDatabase): WishlistDao = database.wishlistDao()

    @Provides
    fun provideAddressDao(database: AppDatabase): AddressDao = database.addressDao()

    @Provides
    fun provideChatDao(database: AppDatabase): ChatDao = database.chatDao()

}
