package com.aishwaryaresidences.repository

import com.aishwaryaresidences.network.SupabaseClient
import com.google.gson.JsonObject

/**
 * Repository for authentication operations.
 *
 * MAD Unit 5: Repository pattern implementation for Supabase Auth.
 * Handles signUp, signIn, and delegates to SupabaseApi.
 */
class AuthRepository {

    private val api = SupabaseClient.api

    /**
     * Register a new user with Supabase Auth.
     * @param email User's email address
     * @param password User's chosen password
     * @return Result containing auth response or error
     */
    suspend fun signUp(email: String, password: String): Result<JsonObject> {
        return try {
            val body = mapOf("email" to email, "password" to password)
            val response = api.signUp(body)
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!)
            } else {
                Result.failure(Exception("Sign up failed: ${response.errorBody()?.string()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Sign in an existing user with Supabase Auth.
     * @param email User's email address
     * @param password User's password
     * @return Result containing auth response with access_token
     */
    suspend fun signIn(email: String, password: String): Result<JsonObject> {
        return try {
            val body = mapOf("email" to email, "password" to password)
            val response = api.signIn(body)
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!)
            } else {
                Result.failure(Exception("Sign in failed: ${response.errorBody()?.string()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
