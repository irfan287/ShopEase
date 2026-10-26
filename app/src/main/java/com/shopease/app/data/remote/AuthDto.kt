package com.shopease.app.data.remote

import com.shopease.app.data.model.User

data class LoginRequest(
    val username: String,
    val password: String,
    val expiresInMins: Int = 60
)

data class LoginResponse(
    val id: Int?,
    val username: String?,
    val email: String?,
    val firstName: String?,
    val lastName: String?,
    val image: String?,
    val accessToken: String?
)

fun LoginResponse.toUser(): User = User(
    id = id ?: 0,
    fullName = listOfNotNull(firstName, lastName).joinToString(" ").ifBlank { username.orEmpty() },
    email = email.orEmpty(),
    imageUrl = image,
    isLocalAccount = false
)