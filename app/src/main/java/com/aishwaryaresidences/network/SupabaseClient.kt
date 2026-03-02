package com.aishwaryaresidences.network

import com.aishwaryaresidences.utils.Constants
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

/**
 * Singleton Retrofit client configured for Supabase REST API.
 *
 * MAD Unit 5: Supabase backend integration via Retrofit HTTP client.
 *
 * SUPABASE INTEGRATION STEPS:
 * 1. The base URL points to your Supabase project REST API
 * 2. The apikey header is added automatically via OkHttp Interceptor
 * 3. Authorization header with Bearer token is added for authenticated requests
 * 4. Set your Supabase URL and Anon Key in Constants.kt
 *
 * Example GET request:  GET /rest/v1/payments?user_id=eq.{userId}&select=*
 * Example POST request: POST /rest/v1/payments with JSON body
 * Example DELETE:       DELETE /rest/v1/payments?id=eq.{paymentId}
 */
object SupabaseClient {

    private var accessToken: String? = null

    /**
     * Updates the access token used for authenticated API requests.
     * Called after successful login/signup.
     */
    fun setAccessToken(token: String?) {
        accessToken = token
    }

    /**
     * OkHttp Interceptor that adds Supabase required headers to every request:
     * - apikey: The Supabase anon key for project identification
     * - Authorization: Bearer token for authenticated user requests
     * - Content-Type: application/json for REST API
     * - Prefer: return=representation for POST/PATCH to return created/updated rows
     */
    private val authInterceptor = Interceptor { chain ->
        val originalRequest = chain.request()
        val requestBuilder = originalRequest.newBuilder()
            .header("apikey", Constants.SUPABASE_ANON_KEY)
            .header("Content-Type", "application/json")
            .header("Prefer", "return=representation")

        // Add Bearer token if available (for authenticated endpoints)
        accessToken?.let {
            requestBuilder.header("Authorization", "Bearer $it")
        } ?: run {
            // Use anon key as fallback authorization
            requestBuilder.header("Authorization", "Bearer ${Constants.SUPABASE_ANON_KEY}")
        }

        chain.proceed(requestBuilder.build())
    }

    /** Logging interceptor for debugging network requests */
    private val loggingInterceptor = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BODY
    }

    /** OkHttp client with interceptors and timeouts */
    private val okHttpClient = OkHttpClient.Builder()
        .addInterceptor(authInterceptor)
        .addInterceptor(loggingInterceptor)
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .build()

    /** Retrofit instance configured for Supabase */
    private val retrofit: Retrofit = Retrofit.Builder()
        .baseUrl(Constants.SUPABASE_URL + "/")
        .client(okHttpClient)
        .addConverterFactory(GsonConverterFactory.create())
        .build()

    /** Singleton API service instance */
    val api: SupabaseApi = retrofit.create(SupabaseApi::class.java)
}
