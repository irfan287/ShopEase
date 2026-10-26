package com.shopease.app.data.remote

import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query
import retrofit2.http.Body
import retrofit2.http.POST

interface ProductApiService {

    @GET("products")
    suspend fun getProducts(@Query("limit") limit: Int = 0): ProductsResponse

    @GET("products/{id}")
    suspend fun getProductById(@Path("id") id: Int): ProductDto

    @GET("products/search")
    suspend fun searchProducts(@Query("q") query: String): ProductsResponse

    @GET("products/categories")
    suspend fun getCategories(): List<CategoryDto>

    @GET("products/category/{slug}")
    suspend fun getProductsByCategory(@Path("slug") slug: String): ProductsResponse

    @POST("auth/login")
    suspend fun login(@Body request: LoginRequest): LoginResponse
}