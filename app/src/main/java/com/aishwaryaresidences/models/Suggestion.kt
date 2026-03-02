package com.aishwaryaresidences.models

import com.google.gson.annotations.SerializedName

/**
 * Suggestion data model for Supabase 'suggestions' table.
 * Residents can suggest menu changes or facility improvements.
 *
 * MAD Unit 5: Displayed in RecyclerView with custom adapter.
 * SDG 11 Mapping: Participatory feedback promotes inclusive community governance.
 */
data class Suggestion(
    val id: String = "",

    @SerializedName("user_id")
    val userId: String = "",

    @SerializedName("suggestion_text")
    val suggestionText: String = "",

    val category: String = "",         // Menu, Facility, Rules, Other
    val status: String = "submitted",  // submitted, reviewed, implemented, rejected

    @SerializedName("created_at")
    val createdAt: String = "",

    @SerializedName("updated_at")
    val updatedAt: String = ""
)
