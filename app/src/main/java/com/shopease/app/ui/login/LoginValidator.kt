package com.shopease.app.ui.login

object LoginValidator {

    const val MIN_PASSWORD_LENGTH = 6

    // Returns an error message, or null when the input is valid.
    fun validate(emailOrUsername: String, password: String): String? = when {
        emailOrUsername.isBlank() -> "Please enter your email or username."
        password.isBlank() -> "Please enter your password."
        password.length < MIN_PASSWORD_LENGTH ->
            "Password must be at least $MIN_PASSWORD_LENGTH characters."

        else -> null
    }
}