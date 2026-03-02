package com.aishwaryaresidences.models

import com.google.gson.annotations.SerializedName

/**
 * Announcement data model for Supabase 'announcements' table.
 * PG owner broadcasts important notices to all residents.
 *
 * MAD Unit 5: Displayed in RecyclerView with CardView items.
 * SDG 11 Mapping: Timely digital communication strengthens community cohesion.
 */
data class Announcement(
    val id: String = "",
    val title: String = "",
    val message: String = "",
    val priority: String = "normal",  // normal, important, urgent

    @SerializedName("is_active")
    val isActive: Boolean = true,

    @SerializedName("created_at")
    val createdAt: String = "",

    @SerializedName("updated_at")
    val updatedAt: String = ""
)
