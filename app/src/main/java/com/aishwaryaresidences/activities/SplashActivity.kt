package com.aishwaryaresidences.activities

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import androidx.appcompat.app.AppCompatActivity
import com.aishwaryaresidences.R
import com.aishwaryaresidences.network.AuthManager

/**
 * SplashActivity - Entry point of the application.
 *
 * MAD Unit 2: First activity, uses explicit intents to navigate to
 * LoginActivity or MainActivity based on authentication status.
 *
 * SDG 11 Mapping: Gateway to digital PG management platform.
 */
class SplashActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_splash)

        val authManager = AuthManager(this)

        // Delay for splash screen display, then check auth status
        Handler(Looper.getMainLooper()).postDelayed({
            if (authManager.isLoggedIn()) {
                // User is authenticated → initialize session and go to Main
                authManager.initializeSession()

                // Unit 2: Explicit Intent to MainActivity
                val intent = Intent(this, MainActivity::class.java)
                // Unit 2: Passing data between activities
                intent.putExtra("user_name", authManager.getUserName() ?: "Resident")
                intent.putExtra("user_email", authManager.getUserEmail() ?: "")
                startActivity(intent)
            } else {
                // User not logged in → go to Login
                // Unit 2: Explicit Intent to LoginActivity
                val intent = Intent(this, LoginActivity::class.java)
                startActivity(intent)
            }
            finish() // Close splash so user can't go back to it
        }, 2000) // 2-second splash delay
    }
}
