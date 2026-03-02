package com.aishwaryaresidences.repository

import com.aishwaryaresidences.models.Complaint
import com.aishwaryaresidences.network.SupabaseClient

/**
 * Repository for complaint CRUD operations.
 *
 * MAD Unit 5: Repository pattern for complaint management.
 * MAD Unit 4: Complaints list supports Context Menu for deletion.
 * SDG 11: Digital grievance redressal for responsive community management.
 */
class ComplaintRepository {

    private val api = SupabaseClient.api

    suspend fun getComplaints(userId: String): Result<List<Complaint>> {
        return try {
            val response = api.getComplaints(userId = "eq.$userId")
            if (response.isSuccessful) {
                Result.success(response.body() ?: emptyList())
            } else {
                Result.failure(Exception("Failed to load complaints"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun createComplaint(complaint: Complaint): Result<Complaint> {
        return try {
            val response = api.createComplaint(complaint)
            if (response.isSuccessful && response.body()?.isNotEmpty() == true) {
                Result.success(response.body()!!.first())
            } else {
                Result.failure(Exception("Failed to create complaint"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun deleteComplaint(complaintId: String): Result<Unit> {
        return try {
            val response = api.deleteComplaint(id = "eq.$complaintId")
            if (response.isSuccessful) {
                Result.success(Unit)
            } else {
                Result.failure(Exception("Failed to delete complaint"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun updateComplaintStatus(complaintId: String, status: String): Result<Complaint> {
        return try {
            val updates = mapOf("status" to status)
            val response = api.updateComplaint(id = "eq.$complaintId", updates = updates)
            if (response.isSuccessful && response.body()?.isNotEmpty() == true) {
                Result.success(response.body()!!.first())
            } else {
                Result.failure(Exception("Failed to update complaint"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
