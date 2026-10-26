package com.shopease.app.ui.login

object LoginValidator {

    const val MIN_PASSWORD_LENGTH = 6

    // Returns an error message, or null when the input is valid.
    fun validate(username: String, password: String): String? = when {
        username.isBlank() -> "Please enter your username."
        password.isBlank() -> "Please enter your password."
        password.length < MIN_PASSWORD_LENGTH ->
            "Password must be at least $MIN_PASSWORD_LENGTH characters."
        else -> null
    }
}