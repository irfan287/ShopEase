package com.shopease.app.di

import com.shopease.app.data.repository.AuthRepository
import com.shopease.app.data.repository.AuthRepositoryImpl
import com.shopease.app.data.repository.CartRepository
import com.shopease.app.data.repository.CartRepositoryImpl
import com.shopease.app.data.repository.OrderRepository
import com.shopease.app.data.repository.OrderRepositoryImpl
import com.shopease.app.data.repository.ProductRepository
import com.shopease.app.data.repository.ProductRepositoryImpl
import com.shopease.app.data.repository.AiRepository
import com.shopease.app.data.repository.AiRepositoryImpl
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton
import com.shopease.app.data.repository.WishlistRepository
import com.shopease.app.data.repository.WishlistRepositoryImpl
import com.shopease.app.data.repository.AddressRepository
import com.shopease.app.data.repository.AddressRepositoryImpl
import com.shopease.app.data.repository.ChatRepository
import com.shopease.app.data.repository.ChatRepositoryImpl

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindProductRepository(impl: ProductRepositoryImpl): ProductRepository

    @Binds
    @Singleton
    abstract fun bindAuthRepository(impl: AuthRepositoryImpl): AuthRepository

    @Binds
    @Singleton
    abstract fun bindCartRepository(impl: CartRepositoryImpl): CartRepository

    @Binds
    @Singleton
    abstract fun bindOrderRepository(impl: OrderRepositoryImpl): OrderRepository

    @Binds
    @Singleton
    abstract fun bindAiRepository(impl: AiRepositoryImpl): AiRepository

    @Binds
    @Singleton
    abstract fun bindWishlistRepository(impl: WishlistRepositoryImpl): WishlistRepository

    @Binds
    @Singleton
    abstract fun bindAddressRepository(impl: AddressRepositoryImpl): AddressRepository

    @Binds
    @Singleton
    abstract fun bindChatRepository(impl: ChatRepositoryImpl): ChatRepository

}
