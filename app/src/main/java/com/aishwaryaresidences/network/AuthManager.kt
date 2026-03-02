package com.aishwaryaresidences.network

import android.content.Context
import android.content.SharedPreferences
import com.aishwaryaresidences.utils.Constants

/**
 * Authentication manager for Supabase Auth.
 * Handles token storage and retrieval using SharedPreferences.
 *
 * MAD Unit 5: Authentication integration with Supabase GoTrue API.
 *
 * USAGE:
 *   val authManager = AuthManager(context)
 *   authManager.saveTokens(accessToken, refreshToken)
 *   val token = authManager.getAccessToken()
 *   authManager.clearSession()  // On logout
 */
class AuthManager(context: Context) {

    private val prefs: SharedPreferences =
        context.getSharedPreferences(Constants.PREFS_NAME, Context.MODE_PRIVATE)

    /** Save authentication tokens after successful login/signup */
    fun saveTokens(accessToken: String, refreshToken: String) {
        prefs.edit()
            .putString(Constants.PREF_ACCESS_TOKEN, accessToken)
            .putString(Constants.PREF_REFRESH_TOKEN, refreshToken)
            .apply()

        // Update the Retrofit client with the new token
        SupabaseClient.setAccessToken(accessToken)
    }

    /** Save user details after authentication */
    fun saveUserDetails(userId: String, email: String, fullName: String) {
        prefs.edit()
            .putString(Constants.PREF_USER_ID, userId)
            .putString(Constants.PREF_USER_EMAIL, email)
            .putString(Constants.PREF_USER_NAME, fullName)
            .apply()
    }

    /** Get stored access token */
    fun getAccessToken(): String? {
        return prefs.getString(Constants.PREF_ACCESS_TOKEN, null)
    }

    /** Get stored refresh token */
    fun getRefreshToken(): String? {
        return prefs.getString(Constants.PREF_REFRESH_TOKEN, null)
    }

    /** Get current user's ID */
    fun getUserId(): String? {
        return prefs.getString(Constants.PREF_USER_ID, null)
    }

    /** Get current user's email */
    fun getUserEmail(): String? {
        return prefs.getString(Constants.PREF_USER_EMAIL, null)
    }

    /** Get current user's full name */
    fun getUserName(): String? {
        return prefs.getString(Constants.PREF_USER_NAME, null)
    }

    /** Save user's room type (Single/Double/Triple Sharing) */
    fun saveRoomType(roomType: String) {
        prefs.edit()
            .putString(Constants.PREF_ROOM_TYPE, roomType)
            .apply()
    }

    /** Get stored room type */
    fun getRoomType(): String? {
        return prefs.getString(Constants.PREF_ROOM_TYPE, null)
    }

    /**
     * Check if user is currently logged in.
     * @return true if access token exists in SharedPreferences
     */
    fun isLoggedIn(): Boolean {
        return getAccessToken() != null
    }

    /**
     * Initialize the Retrofit client with stored token on app startup.
     * Call this in SplashActivity before making any API requests.
     */
    fun initializeSession() {
        getAccessToken()?.let { token ->
            SupabaseClient.setAccessToken(token)
        }
    }

    /**
     * Clear all stored auth data on logout.
     * Removes tokens, user details, and resets the Retrofit client.
     */
    fun clearSession() {
        prefs.edit().clear().apply()
        SupabaseClient.setAccessToken(null)
    }
}
