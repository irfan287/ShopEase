package com.shopease.app.data.local

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.shopease.app.data.model.User

// The password itself is never stored, only its salted SHA-256 hash.
@Entity(tableName = "users", indices = [Index(value = ["email"], unique = true)])
data class UserEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val fullName: String,
    val email: String,
    val passwordHash: String,
    val salt: String,
    val createdAt: Long = System.currentTimeMillis()
)

fun UserEntity.toUser(): User = User(
    id = id,
    fullName = fullName,
    email = email,
    imageUrl = null,
    isLocalAccount = true
)
