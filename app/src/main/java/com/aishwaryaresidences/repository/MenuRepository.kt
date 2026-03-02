package com.aishwaryaresidences.repository

import com.aishwaryaresidences.models.Menu
import com.aishwaryaresidences.network.SupabaseClient

/**
 * Repository for menu operations (read-only for residents).
 *
 * MAD Unit 5: Repository pattern for weekly menu data.
 * MAD Unit 3: Menu data displayed in HorizontalScrollView with CardView.
 * SDG 11: Organized meal planning reduces food waste in shared housing.
 */
class MenuRepository {

    private val api = SupabaseClient.api

    /** Fetch weekly menu data (all 7 days) */
    suspend fun getWeeklyMenu(): Result<List<Menu>> {
        return try {
            val response = api.getMenus()
            if (response.isSuccessful) {
                Result.success(response.body() ?: emptyList())
            } else {
                Result.failure(Exception("Failed to load menu"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /** 
     * Submit a meal poll for the user over the REST API 
     */
    suspend fun submitMealPoll(poll: com.aishwaryaresidences.models.MealPoll): Result<Boolean> {
        return try {
            val response = api.createMealPoll(poll)
            if (response.isSuccessful) {
                Result.success(true)
            } else {
                Result.failure(Exception("Failed to submit poll: ${response.errorBody()?.string()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /** 
     * Get today's meal poll for a specific user to see if they already voted 
     */
    suspend fun getTodayMealPoll(userId: String, dateStr: String, mealType: String): Result<com.aishwaryaresidences.models.MealPoll?> {
        return try {
            val response = api.getMealPolls(
                userId = "eq.$userId",
                pollDate = "eq.$dateStr"
            )
            if (response.isSuccessful) {
                val polls = response.body() ?: emptyList()
                val specificPoll = polls.find { it.mealType == mealType }
                Result.success(specificPoll)
            } else {
                Result.failure(Exception("Failed to fetch poll"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
