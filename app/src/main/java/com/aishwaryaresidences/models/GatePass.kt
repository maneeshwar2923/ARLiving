package com.aishwaryaresidences.models

import com.google.gson.annotations.SerializedName

/**
 * GatePass data model for Supabase 'gate_passes' table.
 * Used for Autonomous Security QR generation and logging.
 */
data class GatePass(
    val id: String = "",
    
    @SerializedName("user_id")
    val userId: String = "",
    
    @SerializedName("pass_type")
    val passType: String = "Standard",
    
    @SerializedName("pass_status")
    val passStatus: String = "Active",
    
    @SerializedName("qr_data")
    val qrData: String = "",
    
    @SerializedName("valid_until")
    val validUntil: String? = null,
    
    @SerializedName("created_at")
    val createdAt: String = ""
)
