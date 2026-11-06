package com.shopease.app.data.model

// A delivery address of the logged-in user
data class Address(
    val id: Int = 0,               // 0 = new address, not saved yet
    val fullName: String,
    val phone: String,
    val line: String,              // house / flat, street, area
    val city: String,
    val state: String,
    val pincode: String,
    val isDefault: Boolean = false
)