package com.shopease.app

import com.shopease.app.ui.profile.ProfileNameValidator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ProfileNameValidatorTest {

    @Test
    fun `empty name shows an error`() {
        assertEquals("Please enter your full name.", ProfileNameValidator.validate("   "))
    }

    @Test
    fun `one letter is too short`() {
        assertEquals("Name must be at least 2 characters.", ProfileNameValidator.validate("A"))
    }

    @Test
    fun `normal name is valid`() {
        assertNull(ProfileNameValidator.validate("  Raj Bose  ")) // spaces around are ignored
    }
}