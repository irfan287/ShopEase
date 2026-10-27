package com.shopease.app

import com.shopease.app.ui.signup.SignUpValidator
import org.junit.Assert.assertEquals
import org.junit.Test

class SignUpValidatorTest {

    @Test
    fun `invalid email returns error`() {
        assertEquals(
            "Please enter a valid email address.",
            SignUpValidator.validate("Irfan Mahmood", "irfan@", "test123", "test123")
        )
    }

    @Test
    fun `different passwords return error`() {
        assertEquals(
            "Passwords do not match.",
            SignUpValidator.validate("Irfan Mahmood", "irfan@test.com", "test123", "test999")
        )
    }
}