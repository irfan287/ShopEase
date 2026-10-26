package com.shopease.app.data.repository

import com.shopease.app.data.model.User

interface AuthRepository {
    suspend fun login(username: String, password: String): Result<User>
}

class InvalidCredentialsException : Exception("Invalid username or password")
