package com.aishwaryaresidences.models

import com.google.gson.annotations.SerializedName

/**
 * Menu data model for Supabase 'menus' table.
 * Represents daily meal schedule for the PG.
 *
 * MAD Unit 3: Displayed in HorizontalScrollView with CardView per day.
 * SDG 11 Mapping: Organized meal planning reduces food waste in shared housing.
 */
data class Menu(
    val id: String = "",

    @SerializedName("day_of_week")
    val dayOfWeek: String = "",      // Monday, Tuesday, Wednesday, etc.

    val breakfast: String = "",
    val lunch: String = "",
    val snacks: String = "",
    val dinner: String = "",

    @SerializedName("created_at")
    val createdAt: String = "",

    @SerializedName("updated_at")
    val updatedAt: String = ""
)
