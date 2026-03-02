package com.aishwaryaresidences.repository

import com.aishwaryaresidences.models.Announcement
import com.aishwaryaresidences.network.SupabaseClient

/**
 * Repository for announcement operations (read-only for residents).
 *
 * MAD Unit 5: Repository pattern for announcements.
 * SDG 11: Timely digital communication for community awareness.
 */
class AnnouncementRepository {

    private val api = SupabaseClient.api

    /** Fetch all active announcements */
    suspend fun getAnnouncements(): Result<List<Announcement>> {
        return try {
            val response = api.getAnnouncements()
            if (response.isSuccessful) {
                Result.success(response.body() ?: emptyList())
            } else {
                Result.failure(Exception("Failed to load announcements"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
