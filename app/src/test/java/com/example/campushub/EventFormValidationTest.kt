package com.example.campushub

import com.example.campushub.ui.home.EventFormValidation
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class EventFormValidationTest {
    @Test
    fun validDetailsAreAccepted() {
        assertTrue(EventFormValidation.isValid("Hackathon", "Lab 2", "Build apps"))
    }

    @Test
    fun blankRequiredFieldsAreRejected() {
        assertFalse(EventFormValidation.isValid(" ", "Lab 2", ""))
        assertFalse(EventFormValidation.isValid("Hackathon", "", ""))
    }

    @Test
    fun oversizedFieldsAreRejected() {
        assertFalse(EventFormValidation.isValid("x".repeat(81), "Lab 2", ""))
        assertFalse(EventFormValidation.isValid("Hackathon", "x".repeat(101), ""))
        assertFalse(EventFormValidation.isValid("Hackathon", "Lab 2", "x".repeat(1001)))
    }
}
