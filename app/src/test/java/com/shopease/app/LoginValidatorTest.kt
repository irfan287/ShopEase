package com.shopease.app

import com.shopease.app.ui.login.LoginValidator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class LoginValidatorTest {

    @Test
    fun `empty username returns error`() {
        assertEquals(
            "Please enter your email or username.",
            LoginValidator.validate("", "secret123")
        )
    }

    @Test
    fun `empty password returns error`() {
        assertEquals(
            "Please enter your password.",
            LoginValidator.validate("emilys", "")
        )
    }

    @Test
    fun `password shorter than 6 characters returns error`() {
        assertEquals(
            "Password must be at least 6 characters.",
            LoginValidator.validate("emilys", "123")
        )
    }

    @Test
    fun `valid input returns no error`() {
        assertNull(LoginValidator.validate("emilys", "emilyspass"))
    }

    @Test
    fun `valid email `() {
        val result = LoginValidator.validate("irfan@test.com", "test999")
        assertNull(result)
    }
}
