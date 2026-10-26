package com.shopease.app.data.repository

import com.shopease.app.data.model.User
import kotlinx.coroutines.flow.Flow

interface AuthRepository {
    val currentUser: Flow<User?>
    suspend fun login(emailOrUsername: String, password: String): Result<User>
    suspend fun register(fullName: String, email: String, password: String): Result<Unit>
    suspend fun logout()
}

class InvalidCredentialsException : Exception("Invalid email/username or password")

class EmailAlreadyRegisteredException : Exception("An account with this email already exists")