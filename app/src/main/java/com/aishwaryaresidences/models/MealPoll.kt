package com.aishwaryaresidences.models

import com.google.gson.annotations.SerializedName

/**
 * MealPoll data model for Supabase 'meal_polls' table.
 * Used for "Zero Waste" daily dining opt-in/out.
 */
data class MealPoll(
    val id: String = "",
    
    @SerializedName("user_id")
    val userId: String = "",
    
    @SerializedName("poll_date")
    val pollDate: String = "",
    
    @SerializedName("meal_type")
    val mealType: String = "",
    
    @SerializedName("will_dine")
    val willDine: Boolean = true,
    
    @SerializedName("created_at")
    val createdAt: String = ""
)
