package com.aishwaryaresidences.network

import com.aishwaryaresidences.models.*
import com.google.gson.JsonObject
import retrofit2.Response
import retrofit2.http.*

/**
 * Retrofit interface defining all Supabase REST API endpoints.
 *
 * MAD Unit 5: Full CRUD operations via Supabase PostgREST API.
 *
 * Supabase REST conventions:
 * - GET with query params for filtering (e.g., ?user_id=eq.{id})
 * - POST with JSON body for creation
 * - PATCH with query params for updates
 * - DELETE with query params for deletion
 * - "eq." prefix for equality filter in PostgREST
 */
interface SupabaseApi {

    // ══════════════════════════════════════════════════════════════════
    // AUTHENTICATION ENDPOINTS
    // ══════════════════════════════════════════════════════════════════

    /** Sign up a new user with email and password */
    @POST("auth/v1/signup")
    suspend fun signUp(@Body credentials: Map<String, String>): Response<JsonObject>

    /** Sign in an existing user with email and password */
    @POST("auth/v1/token?grant_type=password")
    suspend fun signIn(@Body credentials: Map<String, String>): Response<JsonObject>

    // ══════════════════════════════════════════════════════════════════
    // PAYMENTS CRUD (Unit 5)
    // ══════════════════════════════════════════════════════════════════

    /** GET all payments for a specific user, ordered by date */
    @GET("rest/v1/payments")
    suspend fun getPayments(
        @Query("user_id") userId: String,          // Pass "eq.{userId}"
        @Query("select") select: String = "*",
        @Query("order") order: String = "created_at.desc"
    ): Response<List<Payment>>

    /** POST a new payment record */
    @POST("rest/v1/payments")
    suspend fun createPayment(@Body payment: Payment): Response<List<Payment>>

    /** DELETE a payment by ID */
    @DELETE("rest/v1/payments")
    suspend fun deletePayment(@Query("id") id: String): Response<Unit>

    /** PATCH (update) a payment status */
    @PATCH("rest/v1/payments")
    suspend fun updatePayment(
        @Query("id") id: String,
        @Body updates: Map<String, String>
    ): Response<List<Payment>>

    // ══════════════════════════════════════════════════════════════════
    // COMPLAINTS CRUD (Unit 5)
    // ══════════════════════════════════════════════════════════════════

    /** GET all complaints for a specific user */
    @GET("rest/v1/complaints")
    suspend fun getComplaints(
        @Query("user_id") userId: String,
        @Query("select") select: String = "*",
        @Query("order") order: String = "created_at.desc"
    ): Response<List<Complaint>>

    /** POST a new complaint */
    @POST("rest/v1/complaints")
    suspend fun createComplaint(@Body complaint: Complaint): Response<List<Complaint>>

    /** DELETE a complaint by ID (Context Menu action) */
    @DELETE("rest/v1/complaints")
    suspend fun deleteComplaint(@Query("id") id: String): Response<Unit>

    /** PATCH complaint status */
    @PATCH("rest/v1/complaints")
    suspend fun updateComplaint(
        @Query("id") id: String,
        @Body updates: Map<String, String>
    ): Response<List<Complaint>>

    // ══════════════════════════════════════════════════════════════════
    // MEAL POLLS (Zero Waste Dining)
    // ══════════════════════════════════════════════════════════════════

    /** GET meal polls for a specific user and date */
    @GET("rest/v1/meal_polls")
    suspend fun getMealPolls(
        @Query("user_id") userId: String,
        @Query("poll_date") pollDate: String,
        @Query("select") select: String = "*"
    ): Response<List<MealPoll>>

    /** POST a new meal poll (or upsert) */
    @POST("rest/v1/meal_polls")
    suspend fun createMealPoll(
        @Body poll: MealPoll,
        @Header("Prefer") prefer: String = "resolution=merge-duplicates"
    ): Response<List<MealPoll>>

    // ══════════════════════════════════════════════════════════════════
    // MENUS (Read-only for residents)
    // ══════════════════════════════════════════════════════════════════

    /** GET weekly menu - all 7 days */
    @GET("rest/v1/menus")
    suspend fun getMenus(
        @Query("select") select: String = "*",
        @Query("order") order: String = "id.asc"
    ): Response<List<Menu>>

    // ══════════════════════════════════════════════════════════════════
    // SUGGESTIONS CRUD (Unit 5)
    // ══════════════════════════════════════════════════════════════════

    /** GET all suggestions by a user */
    @GET("rest/v1/suggestions")
    suspend fun getSuggestions(
        @Query("user_id") userId: String,
        @Query("select") select: String = "*",
        @Query("order") order: String = "created_at.desc"
    ): Response<List<Suggestion>>

    /** POST a new suggestion */
    @POST("rest/v1/suggestions")
    suspend fun createSuggestion(@Body suggestion: Suggestion): Response<List<Suggestion>>

    /** DELETE a suggestion */
    @DELETE("rest/v1/suggestions")
    suspend fun deleteSuggestion(@Query("id") id: String): Response<Unit>

    // ══════════════════════════════════════════════════════════════════
    // ANNOUNCEMENTS (Read-only for residents)
    // ══════════════════════════════════════════════════════════════════

    /** GET all active announcements */
    @GET("rest/v1/announcements")
    suspend fun getAnnouncements(
        @Query("is_active") isActive: String = "eq.true",
        @Query("select") select: String = "*",
        @Query("order") order: String = "created_at.desc"
    ): Response<List<Announcement>>

    // ══════════════════════════════════════════════════════════════════
    // AUTONOMOUS SECURITY (Gate Passes)
    // ══════════════════════════════════════════════════════════════════

    /** GET all valid gate passes for a user */
    @GET("rest/v1/gate_passes")
    suspend fun getGatePasses(
        @Query("user_id") userId: String,
        @Query("select") select: String = "*",
        @Query("order") order: String = "created_at.desc"
    ): Response<List<GatePass>>

    /** POST a new gate pass */
    @POST("rest/v1/gate_passes")
    suspend fun createGatePass(@Body gatePass: GatePass): Response<List<GatePass>>

    // ══════════════════════════════════════════════════════════════════
    // USER PROFILE
    // ══════════════════════════════════════════════════════════════════

    /** GET user profile by ID */
    @GET("rest/v1/users")
    suspend fun getUser(
        @Query("id") userId: String,
        @Query("select") select: String = "*"
    ): Response<List<User>>

    /** POST create user profile after signup */
    @POST("rest/v1/users")
    suspend fun createUser(@Body user: User): Response<List<User>>

    /** PATCH update user profile */
    @PATCH("rest/v1/users")
    suspend fun updateUser(
        @Query("id") userId: String,
        @Body updates: Map<String, String>
    ): Response<List<User>>
}
