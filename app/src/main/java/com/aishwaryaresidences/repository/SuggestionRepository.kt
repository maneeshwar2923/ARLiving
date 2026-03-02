package com.aishwaryaresidences.repository

import com.aishwaryaresidences.models.Suggestion
import com.aishwaryaresidences.network.SupabaseClient

/**
 * Repository for suggestion CRUD operations.
 *
 * MAD Unit 5: Repository pattern for menu change suggestions.
 * SDG 11: Participatory feedback for inclusive community governance.
 */
class SuggestionRepository {

    private val api = SupabaseClient.api

    suspend fun getSuggestions(userId: String): Result<List<Suggestion>> {
        return try {
            val response = api.getSuggestions(userId = "eq.$userId")
            if (response.isSuccessful) {
                Result.success(response.body() ?: emptyList())
            } else {
                Result.failure(Exception("Failed to load suggestions"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun createSuggestion(suggestion: Suggestion): Result<Suggestion> {
        return try {
            val response = api.createSuggestion(suggestion)
            if (response.isSuccessful && response.body()?.isNotEmpty() == true) {
                Result.success(response.body()!!.first())
            } else {
                Result.failure(Exception("Failed to submit suggestion"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun deleteSuggestion(suggestionId: String): Result<Unit> {
        return try {
            val response = api.deleteSuggestion(id = "eq.$suggestionId")
            if (response.isSuccessful) Result.success(Unit)
            else Result.failure(Exception("Failed to delete suggestion"))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
