package com.aishwaryaresidences.repository

import com.aishwaryaresidences.models.GatePass
import com.aishwaryaresidences.network.SupabaseClient

/**
 * Repository for Autonomous Security operations.
 * Handles creating and retrieving gate passes.
 */
class SecurityRepository {

    private val api = SupabaseClient.api

    /** Fetch all gate passes for a user */
    suspend fun getGatePasses(userId: String): Result<List<GatePass>> {
        return try {
            val response = api.getGatePasses(userId = "eq.$userId")
            if (response.isSuccessful) {
                Result.success(response.body() ?: emptyList())
            } else {
                Result.failure(Exception("Failed to load gate passes"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /** Create a new gate pass */
    suspend fun createGatePass(gatePass: GatePass): Result<GatePass> {
        return try {
            val response = api.createGatePass(gatePass)
            if (response.isSuccessful && response.body()?.isNotEmpty() == true) {
                Result.success(response.body()!![0])
            } else {
                Result.failure(Exception("Failed to create gate pass: ${response.errorBody()?.string()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
