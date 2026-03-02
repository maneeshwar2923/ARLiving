package com.aishwaryaresidences.utils

/**
 * Application-wide constants for Supabase configuration and SharedPreferences keys.
 *
 * MAD Unit 5: Supabase backend integration configuration.
 *
 * SUPABASE SETUP INSTRUCTIONS:
 * 1. Go to https://supabase.com and open your project dashboard
 * 2. Navigate to Settings > API to find your Project URL and Anon Key
 * 3. Replace the values below with your Supabase project credentials
 * 4. Create the required tables in Supabase SQL Editor (see README)
 */
object Constants {

    // ── Supabase Configuration ──────────────────────────────────────
    const val SUPABASE_URL = "https://gtqovruabeafwhzvphey.supabase.co"
    const val SUPABASE_ANON_KEY = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJpc3MiOiJzdXBhYmFzZSIsInJlZiI6Imd0cW92cnVhYmVhZndoenZwaGV5Iiwicm9sZSI6ImFub24iLCJpYXQiOjE3NzI0NDc3MDksImV4cCI6MjA4ODAyMzcwOX0.oTELQxCb53oGZXxqeSI3R8IrZgKPdy0SIxSgb0DQGDc"

    // ── Supabase REST API Endpoints ─────────────────────────────────
    const val AUTH_SIGNUP = "auth/v1/signup"
    const val AUTH_SIGNIN = "auth/v1/token?grant_type=password"
    const val TABLE_PAYMENTS = "rest/v1/payments"
    const val TABLE_COMPLAINTS = "rest/v1/complaints"
    const val TABLE_MENUS = "rest/v1/menus"
    const val TABLE_SUGGESTIONS = "rest/v1/suggestions"
    const val TABLE_ANNOUNCEMENTS = "rest/v1/announcements"
    const val TABLE_USERS = "rest/v1/users"

    // ── SharedPreferences Keys ──────────────────────────────────────
    const val PREFS_NAME = "aishwarya_residences_prefs"
    const val PREF_ACCESS_TOKEN = "access_token"
    const val PREF_REFRESH_TOKEN = "refresh_token"
    const val PREF_USER_ID = "user_id"
    const val PREF_USER_EMAIL = "user_email"
    const val PREF_USER_NAME = "user_full_name"

    // ── PG Owner Contact Details ────────────────────────────────────
    const val PG_OWNER_PHONE = "8431891748"
    const val PG_OWNER_NAME = "Aishwarya Residences"

    // ── PG Location (for Maps implicit intent) ──────────────────────
    const val PG_LATITUDE = 12.9716
    const val PG_LONGITUDE = 77.5946
    const val PG_ADDRESS = "Aishwarya Residences, Bangalore, Karnataka"

    // ── Monthly Rent by Room Type ────────────────────────────────────
    const val RENT_SINGLE = 18000.0
    const val RENT_DOUBLE = 15000.0
    const val RENT_TRIPLE = 12000.0
    const val RENT_DEFAULT = 12000.0

    /** Returns rent amount for the given room type string */
    fun getRentForRoomType(roomType: String?): Double {
        return when {
            roomType == null -> RENT_DEFAULT
            roomType.contains("Single", ignoreCase = true) -> RENT_SINGLE
            roomType.contains("Double", ignoreCase = true) -> RENT_DOUBLE
            roomType.contains("Triple", ignoreCase = true) -> RENT_TRIPLE
            else -> RENT_DEFAULT
        }
    }

    // ── SharedPreferences Extra Keys ────────────────────────────────
    const val PREF_ROOM_TYPE = "user_room_type"
}
