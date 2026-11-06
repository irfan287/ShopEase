package com.shopease.app.ui.address

import com.shopease.app.data.model.Address

// One message per field; null means the field is fine
data class AddressErrors(
    val fullName: String? = null,
    val phone: String? = null,
    val line: String? = null,
    val city: String? = null,
    val state: String? = null,
    val pincode: String? = null
) {
    val isValid: Boolean
        get() = listOf(fullName, phone, line, city, state, pincode).all { it == null }
}

object AddressValidator {

    private val PHONE_REGEX = Regex("[6-9]\\d{9}")     // Indian mobile: 10 digits, starts with 6-9
    private val PINCODE_REGEX = Regex("[1-9]\\d{5}")   // 6 digits, does not start with 0

    fun validate(address: Address): AddressErrors = AddressErrors(
        fullName = if (address.fullName.isBlank()) "Please enter the full name." else null,
        phone = when {
            address.phone.isBlank() -> "Please enter a mobile number."
            !PHONE_REGEX.matches(address.phone.trim()) -> "Please enter a valid 10-digit mobile number."
            else -> null
        },
        line = if (address.line.isBlank()) "Please enter the house number and street." else null,
        city = if (address.city.isBlank()) "Please enter the city." else null,
        state = if (address.state.isBlank()) "Please enter the state." else null,
        pincode = when {
            address.pincode.isBlank() -> "Please enter the pincode."
            !PINCODE_REGEX.matches(address.pincode.trim()) -> "Please enter a valid 6-digit pincode."
            else -> null
        }
    )
}
