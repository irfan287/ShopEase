package com.shopease.app

import com.shopease.app.data.model.Address
import com.shopease.app.ui.address.AddressValidator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class AddressValidatorTest {

    private val valid = Address(
        fullName = "Raj Bose",
        phone = "9876543210",
        line = "12, MG Road",
        city = "Kolkata",
        state = "West Bengal",
        pincode = "700001"
    )

    @Test
    fun `complete address is valid`() {
        assertTrue(AddressValidator.validate(valid).isValid)
    }

    @Test
    fun `empty address shows an error on every field`() {
        val empty =
            Address(fullName = "", phone = "", line = "", city = "", state = "", pincode = "")

        val errors = AddressValidator.validate(empty)

        assertFalse(errors.isValid)
        assertNotNull(errors.fullName)
        assertNotNull(errors.phone)
        assertNotNull(errors.line)
        assertNotNull(errors.city)
        assertNotNull(errors.state)
        assertNotNull(errors.pincode)
    }

    @Test
    fun `phone must be 10 digits starting with 6 to 9`() {
        val tooShort = AddressValidator.validate(valid.copy(phone = "98765"))
        val wrongStart = AddressValidator.validate(valid.copy(phone = "1234567890"))

        assertEquals("Please enter a valid 10-digit mobile number.", tooShort.phone)
        assertEquals("Please enter a valid 10-digit mobile number.", wrongStart.phone)
        assertNull(tooShort.pincode) // other fields are still fine
    }

    @Test
    fun `pincode must be 6 digits and not start with 0`() {
        val tooShort = AddressValidator.validate(valid.copy(pincode = "7000"))
        val startsWithZero = AddressValidator.validate(valid.copy(pincode = "012345"))

        assertEquals("Please enter a valid 6-digit pincode.", tooShort.pincode)
        assertEquals("Please enter a valid 6-digit pincode.", startsWithZero.pincode)
    }
}
