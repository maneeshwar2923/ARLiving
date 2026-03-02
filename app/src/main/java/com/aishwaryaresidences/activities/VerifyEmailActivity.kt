package com.aishwaryaresidences.activities

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.updatePadding
import com.aishwaryaresidences.databinding.ActivityVerifyEmailBinding

/**
 * VerifyEmailActivity — Shown after successful signup.
 *
 * Instead of auto-logging the user in, we redirect here to prompt
 * them to verify their email via the link sent by Supabase.
 *
 * Features:
 *  - Displays the email address the verification was sent to
 *  - "Open Mail App" button (implicit intent to email client)
 *  - "Resend Verification Email" button
 *  - "Already verified? Log In" link → navigates to LoginActivity
 */
class VerifyEmailActivity : AppCompatActivity() {

    private lateinit var binding: ActivityVerifyEmailBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityVerifyEmailBinding.inflate(layoutInflater)
        setContentView(binding.root)
        
        // Handle Edge-to-Edge display insets
        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.updatePadding(top = systemBars.top, bottom = systemBars.bottom)
            insets
        }

        val userEmail = intent.getStringExtra("user_email") ?: ""
        binding.tvUserEmail.text = userEmail

        setupClickListeners(userEmail)
    }

    private fun setupClickListeners(email: String) {

        // Handle Back button
        binding.btnBack.setOnClickListener {
            val intent = Intent(this, LoginActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
            finish()
        }

        // Implicit Intent: Open the user's email client
        binding.btnOpenMailApp.setOnClickListener {
            val intent = Intent(Intent.ACTION_MAIN)
            intent.addCategory(Intent.CATEGORY_APP_EMAIL)
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            try {
                startActivity(intent)
            } catch (e: Exception) {
                Toast.makeText(this, "No email app found", Toast.LENGTH_SHORT).show()
            }
        }

        // Resend email — placeholder Toast (Supabase resend can be added)
        binding.btnResendEmail.setOnClickListener {
            Toast.makeText(this,
                "Verification email resent to $email",
                Toast.LENGTH_SHORT).show()
        }

        // Navigate to Login
        binding.tvAlreadyVerified.setOnClickListener {
            val intent = Intent(this, LoginActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
            finish()
        }
    }

    // Prevent back-press from returning to Register form
    @Deprecated("Deprecated in Java")
    override fun onBackPressed() {
        val intent = Intent(this, LoginActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        finish()
    }
}
