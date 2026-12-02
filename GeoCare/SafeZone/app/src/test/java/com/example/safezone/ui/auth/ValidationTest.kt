package com.example.safezone.ui.auth

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class ValidationTest {

    @Test
    fun email_blank_isRejected() {
        assertEquals("Enter your email address", Validation.emailError(""))
    }

    @Test
    fun email_malformed_isRejected() {
        assertNotNull(Validation.emailError("carer@"))
        assertNotNull(Validation.emailError("carer.example.com"))
        assertNotNull(Validation.emailError("carer@example"))
    }

    @Test
    fun email_valid_isAccepted_evenWithSurroundingSpaces() {
        assertNull(Validation.emailError("carer@example.com"))
        assertNull(Validation.emailError("  jo.bloggs+care@uni.ac.uk  "))
    }

    @Test
    fun newPassword_tooShort_isRejected() {
        assertEquals("Use at least 8 characters", Validation.newPasswordError("abc12"))
    }

    @Test
    fun newPassword_needsLetterAndNumber() {
        assertNotNull(Validation.newPasswordError("abcdefgh"))
        assertNotNull(Validation.newPasswordError("12345678"))
        assertNull(Validation.newPasswordError("abcd1234"))
    }

    @Test
    fun confirmPassword_mustMatch() {
        assertEquals("Passwords don't match", Validation.confirmPasswordError("abcd1234", "abcd1235"))
        assertNull(Validation.confirmPasswordError("abcd1234", "abcd1234"))
    }

    @Test
    fun pairingCode_mustBeSixDigits() {
        assertNotNull(Validation.pairingCodeError("12345"))
        assertNotNull(Validation.pairingCodeError("12a456"))
        assertNotNull(Validation.pairingCodeError("1234567"))
        assertNull(Validation.pairingCodeError("123456"))
    }
}
