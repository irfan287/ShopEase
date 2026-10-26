package com.shopease.app.data.model

data class User(
    val id: Int,
    val fullName: String,
    val email: String,
    val imageUrl: String? = null,
    val isLocalAccount: Boolean
)