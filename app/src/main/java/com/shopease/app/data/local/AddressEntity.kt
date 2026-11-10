package com.shopease.app.data.local

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.shopease.app.data.model.Address

@Entity(tableName = "addresses", indices = [Index("userEmail")])
data class AddressEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val userEmail: String,
    val fullName: String,
    val phone: String,
    val line: String,
    val city: String,
    val state: String,
    val pincode: String,
    val isDefault: Boolean,
    val createdAt: Long
)

fun AddressEntity.toAddress() = Address(
    id = id,
    fullName = fullName,
    phone = phone,
    line = line,
    city = city,
    state = state,
    pincode = pincode,
    isDefault = isDefault
)

fun Address.toEntity(userEmail: String, createdAt: Long = System.currentTimeMillis()) =
    AddressEntity(
        id = id,
        userEmail = userEmail,
        fullName = fullName.trim(),
        phone = phone.trim(),
        line = line.trim(),
        city = city.trim(),
        state = state.trim(),
        pincode = pincode.trim(),
        isDefault = isDefault,
        createdAt = createdAt
    )
