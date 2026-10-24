package com.shopease.app.data.repository

import com.shopease.app.data.model.Product
import com.shopease.app.data.remote.ProductApiService
import com.shopease.app.data.remote.toProduct
import javax.inject.Inject
import kotlin.coroutines.cancellation.CancellationException

class ProductRepositoryImpl @Inject constructor(
    private val api: ProductApiService
) : ProductRepository {

    override suspend fun getProducts(): Result<List<Product>> = safeCall {
        api.getProducts().products.orEmpty().map { it.toProduct() }
    }

    override suspend fun getProductById(id: Int): Result<Product> = safeCall {
        api.getProductById(id).toProduct()
    }

    override suspend fun searchProducts(query: String): Result<List<Product>> = safeCall {
        api.searchProducts(query).products.orEmpty().map { it.toProduct() }
    }

    override suspend fun getCategories(): Result<List<String>> = safeCall {
        api.getCategories().mapNotNull { it.slug }
    }

    override suspend fun getProductsByCategory(slug: String): Result<List<Product>> = safeCall {
        api.getProductsByCategory(slug).products.orEmpty().map { it.toProduct() }
    }

    private suspend fun <T> safeCall(block: suspend () -> T): Result<T> {
        return try {
            Result.success(block())
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}