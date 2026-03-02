package com.aishwaryaresidences.models

import com.google.gson.annotations.SerializedName

/**
 * Payment data model for Supabase 'payments' table.
 * Tracks monthly rent payments made by residents.
 *
 * MAD Unit 5: Data model for CRUD operations and RecyclerView display.
 * SDG 11 Mapping: Transparent digital payments promote accountable shared living.
 */
data class Payment(
    val id: String = "",

    @SerializedName("user_id")
    val userId: String = "",

    val amount: Double = 0.0,
    val month: String = "",
    val year: Int = 0,

    @SerializedName("payment_date")
    val paymentDate: String = "",

    @SerializedName("payment_method")
    val paymentMethod: String = "",   // UPI, Cash, Bank Transfer

    val status: String = "pending",    // pending, completed, failed

    @SerializedName("transaction_ref")
    val transactionRef: String = "",

    @SerializedName("created_at")
    val createdAt: String = "",

    @SerializedName("updated_at")
    val updatedAt: String = ""
)
