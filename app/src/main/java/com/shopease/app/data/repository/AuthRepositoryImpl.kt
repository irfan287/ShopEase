package com.shopease.app.data.repository

import com.shopease.app.data.local.CartDao
import com.shopease.app.data.local.ChatDao
import com.shopease.app.data.local.PasswordHasher
import com.shopease.app.data.local.SessionManager
import com.shopease.app.data.local.UserDao
import com.shopease.app.data.local.UserEntity
import com.shopease.app.data.local.toUser
import com.shopease.app.data.model.User
import com.shopease.app.data.remote.LoginRequest
import com.shopease.app.data.remote.ProductApiService
import com.shopease.app.data.remote.toUser
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import retrofit2.HttpException
import javax.inject.Inject
import kotlin.coroutines.cancellation.CancellationException

class AuthRepositoryImpl @Inject constructor(
    private val api: ProductApiService,
    private val userDao: UserDao,
    private val chatDao: ChatDao,
    private val sessionManager: SessionManager
) : AuthRepository {

    override val currentUser: Flow<User?> = sessionManager.currentUser

    // An email means a ShopEase account stored in Room; anything else is a DummyJSON username.
    override suspend fun login(emailOrUsername: String, password: String): Result<User> {
        val input = emailOrUsername.trim()
        val result = if (input.contains("@")) {
            loginWithLocalAccount(input.lowercase(), password)
        } else {
            loginWithApi(input, password)
        }
        result.onSuccess { user -> sessionManager.saveUser(user) }
        return result

    }

    private suspend fun loginWithLocalAccount(email: String, password: String): Result<User> {
        val user =
            userDao.findByEmail(email) ?: return Result.failure(InvalidCredentialsException())
        return if (PasswordHasher.verify(password, user.salt, user.passwordHash)) {
            Result.success(user.toUser())
        } else {
            Result.failure(InvalidCredentialsException())
        }
    }

    private suspend fun loginWithApi(username: String, password: String): Result<User> {
        return try {
            val response = api.login(LoginRequest(username = username, password = password))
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

    override suspend fun register(fullName: String, email: String, password: String): Result<Unit> {
        return try {
            val normalizedEmail = email.trim().lowercase()
            if (userDao.findByEmail(normalizedEmail) != null) {
                return Result.failure(EmailAlreadyRegisteredException())
            }
            val salt = PasswordHasher.generateSalt()
            userDao.insert(
                UserEntity(
                    fullName = fullName.trim(),
                    email = normalizedEmail,
                    passwordHash = PasswordHasher.hash(password, salt),
                    salt = salt
                )
            )
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun logout() {
        sessionManager.clear()
        // The cart is saved per user in Room, so it is kept and comes back on the next login
        chatDao.clearAll() // AI chat history is private to the user, so it goes on logout
    }

    override suspend fun updateFullName(fullName: String): Result<Unit> {
        val user = sessionManager.currentUser.first()
            ?: return Result.failure(IllegalStateException("Not logged in."))
        if (!user.isLocalAccount) {
            return Result.failure(IllegalStateException("Demo accounts can't be edited."))
        }
        return try {
            val name = fullName.trim()
            userDao.updateFullName(user.email, name)       // Room: permanent
            sessionManager.saveUser(user.copy(fullName = name)) // DataStore: every screen updates
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
