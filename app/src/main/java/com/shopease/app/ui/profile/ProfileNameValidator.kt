package com.shopease.app.ui.profile

// Rules for the full name on the Account details screen (plain Kotlin, unit tested)
object ProfileNameValidator {

    private const val MIN_LENGTH = 2
    private const val MAX_LENGTH = 50

    // Returns an error message, or null if the name is fine
    fun validate(name: String): String? {
        val clean = name.trim()
        return when {
            clean.isEmpty() -> "Please enter your full name."
            clean.length < MIN_LENGTH -> "Name must be at least $MIN_LENGTH characters."
            clean.length > MAX_LENGTH -> "Name must be $MAX_LENGTH characters or fewer."
            else -> null
        }
    }
}