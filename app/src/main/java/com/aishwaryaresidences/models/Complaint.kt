package com.aishwaryaresidences.models

import com.google.gson.annotations.SerializedName

/**
 * Complaint data model for Supabase 'complaints' table.
 * Allows residents to raise and track maintenance/service complaints.
 *
 * MAD Unit 5: Supports full CRUD operations via Repository pattern.
 * SDG 11 Mapping: Digital complaint resolution improves community responsiveness.
 */
data class Complaint(
    val id: String = "",

    @SerializedName("user_id")
    val userId: String = "",

    val title: String = "",
    val description: String = "",
    val category: String = "",       // Maintenance, Cleanliness, Noise, Food, Other
    val status: String = "open",     // open, in_progress, resolved, closed
    val priority: String = "medium", // low, medium, high

    @SerializedName("created_at")
    val createdAt: String = "",

    @SerializedName("updated_at")
    val updatedAt: String = ""
)
