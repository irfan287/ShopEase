package com.shopease.app.di

import android.content.Context
import androidx.room.Room
import com.shopease.app.data.local.AppDatabase
import com.shopease.app.data.local.CartDao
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
            .fallbackToDestructiveMigration(dropAllTables = true)
            .build()
    }

    @Provides
    fun provideCartDao(database: AppDatabase): CartDao = database.cartDao()
}