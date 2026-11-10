package com.shopease.app.di

import com.shopease.app.notification.OrderNotifier
import com.shopease.app.notification.WorkManagerOrderNotifier
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

// Tells Hilt: whenever someone asks for OrderNotifier, give WorkManagerOrderNotifier
@Module
@InstallIn(SingletonComponent::class)
abstract class NotificationModule {

    @Binds
    @Singleton
    abstract fun bindOrderNotifier(impl: WorkManagerOrderNotifier): OrderNotifier
}