package com.shopease.app.data.repository

import com.shopease.app.data.model.User
import com.shopease.app.data.remote.LoginRequest
import com.shopease.app.data.remote.ProductApiService
import com.shopease.app.data.remote.toUser
import retrofit2.HttpException
import javax.inject.Inject
import kotlin.coroutines.cancellation.CancellationException

class AuthRepositoryImpl @Inject constructor(
    private val api: ProductApiService
) : AuthRepository {

    override suspend fun login(username: String, password: String): Result<User> {
        return try {
            val response = api.login(LoginRequest(username = username.trim(), password = password))
            Result.success(response.toUser())
        } catch (e: CancellationException) {
            throw e
        } catch (e: HttpException) {
            // The API returns 400/401 when the username or password is wrong
            if (e.code() == 400 || e.code() == 401) {
                Result.failure(InvalidCredentialsException())
            } else {
                Result.failure(e)
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}