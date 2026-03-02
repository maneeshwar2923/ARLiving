package com.aishwaryaresidences.models

import com.google.gson.annotations.SerializedName

/**
 * User data model for Supabase 'users' table.
 * Represents a PG resident with personal details and room assignment.
 *
 * MAD Unit 5: Data model for Supabase backend integration.
 * SDG 11 Mapping: Digital resident identity supports sustainable community management.
 */
data class User(
    val id: String = "",
    val email: String = "",

    @SerializedName("full_name")
    val fullName: String = "",

    val phone: String = "",

    @SerializedName("room_number")
    val roomNumber: String = "",

    @SerializedName("room_type")
    val roomType: String = "",    // Single, Double, Triple

    val gender: String = "",       // Male, Female, Other

    @SerializedName("date_of_birth")
    val dateOfBirth: String = "",

    @SerializedName("notifications_enabled")
    val notificationsEnabled: Boolean = true,

    @SerializedName("created_at")
    val createdAt: String = "",

    @SerializedName("updated_at")
    val updatedAt: String = ""
)
