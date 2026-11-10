package com.shopease.app.ui.signup

import com.shopease.app.ui.login.LoginValidator

object SignUpValidator {

    private val EMAIL_REGEX = Regex("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")

    // Returns an error message, or null when the input is valid.
    fun validate(
        fullName: String,
        email: String,
        password: String,
        confirmPassword: String
    ): String? = when {
        fullName.isBlank() -> "Please enter your full name."
        email.isBlank() -> "Please enter your email."
        !EMAIL_REGEX.matches(email.trim()) -> "Please enter a valid email address."
        password.length < LoginValidator.MIN_PASSWORD_LENGTH ->
            "Password must be at least ${LoginValidator.MIN_PASSWORD_LENGTH} characters."

        password != confirmPassword -> "Passwords do not match."
        else -> null
    }
}