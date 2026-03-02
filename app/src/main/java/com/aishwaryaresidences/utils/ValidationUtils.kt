package com.aishwaryaresidences.utils

import android.util.Patterns

/**
 * Input validation utility functions.
 *
 * MAD Unit 1: Demonstrates input validation functions, string formatting,
 * and reusable utility methods for form validation across the application.
 */
object ValidationUtils {

    /**
     * Unit 1: Validates email format using Android's built-in Patterns.
     * @param email The email string to validate
     * @return true if email format is valid
     */
    fun isValidEmail(email: String): Boolean {
        return email.isNotBlank() && Patterns.EMAIL_ADDRESS.matcher(email).matches()
    }

    /**
     * Unit 1: Validates password meets minimum security requirements.
     * @param password The password string to validate
     * @return true if password is at least 6 characters
     */
    fun isValidPassword(password: String): Boolean {
        return password.length >= 6
    }

    /**
     * Unit 1: Validates Indian phone number format.
     * @param phone The phone number string to validate
     * @return true if phone is a valid 10-digit Indian number
     */
    fun isValidPhone(phone: String): Boolean {
        return phone.length == 10 && phone.all { it.isDigit() }
    }

    /**
     * Unit 1: Validates that a required text field is not empty.
     * @param text The text to check
     * @return true if text is not blank
     */
    fun isNotEmpty(text: String): Boolean {
        return text.isNotBlank()
    }

    /**
     * Unit 1: String formatting - formats rent amount with currency symbol.
     * Demonstrates String.format() usage for display purposes.
     * @param amount The rent amount
     * @return Formatted string like "₹8,500.00"
     */
    fun formatCurrency(amount: Double): String {
        return String.format("₹%,.2f", amount)
    }

    /**
     * Unit 1: String formatting - creates a welcome message.
     * @param name The user's name
     * @return Formatted welcome string
     */
    fun formatWelcomeMessage(name: String): String {
        return String.format("Welcome back, %s!", name)
    }

    /**
     * Unit 1: String formatting - formats payment status for display.
     * @param status Raw status from database
     * @return Human-readable status string
     */
    fun formatStatus(status: String): String {
        return status.replaceFirstChar { it.uppercase() }
    }

    /**
     * Unit 1: Validates that passwords match during registration.
     * @param password The password
     * @param confirmPassword The confirmation password
     * @return true if both passwords match
     */
    fun doPasswordsMatch(password: String, confirmPassword: String): Boolean {
        return password == confirmPassword
    }

    /**
     * Unit 1: Validates room number format (e.g., "101", "A-201").
     * @param roomNumber The room number string
     * @return true if room number format is acceptable
     */
    fun isValidRoomNumber(roomNumber: String): Boolean {
        return roomNumber.isNotBlank() && roomNumber.length <= 10
    }
}
