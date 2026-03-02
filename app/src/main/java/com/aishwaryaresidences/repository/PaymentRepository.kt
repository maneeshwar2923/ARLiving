package com.aishwaryaresidences.repository

import com.aishwaryaresidences.models.Payment
import com.aishwaryaresidences.network.SupabaseClient

/**
 * Repository for payment CRUD operations.
 *
 * MAD Unit 5: Repository pattern with full CRUD via Supabase REST.
 * SDG 11: Transparent digital payments for sustainable community management.
 */
class PaymentRepository {

    private val api = SupabaseClient.api

    /** Fetch all payments for a specific user */
    suspend fun getPayments(userId: String): Result<List<Payment>> {
        return try {
            val response = api.getPayments(userId = "eq.$userId")
            if (response.isSuccessful) {
                Result.success(response.body() ?: emptyList())
            } else {
                Result.failure(Exception("Failed to load payments"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /** Create a new payment record */
    suspend fun createPayment(payment: Payment): Result<Payment> {
        return try {
            val response = api.createPayment(payment)
            if (response.isSuccessful && response.body()?.isNotEmpty() == true) {
                Result.success(response.body()!!.first())
            } else {
                Result.failure(Exception("Failed to create payment"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /** Delete a payment by ID */
    suspend fun deletePayment(paymentId: String): Result<Unit> {
        return try {
            val response = api.deletePayment(id = "eq.$paymentId")
            if (response.isSuccessful) {
                Result.success(Unit)
            } else {
                Result.failure(Exception("Failed to delete payment"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /** Update a payment's status */
    suspend fun updatePaymentStatus(paymentId: String, status: String): Result<Payment> {
        return try {
            val updates = mapOf("status" to status)
            val response = api.updatePayment(id = "eq.$paymentId", updates = updates)
            if (response.isSuccessful && response.body()?.isNotEmpty() == true) {
                Result.success(response.body()!!.first())
            } else {
                Result.failure(Exception("Failed to update payment"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
