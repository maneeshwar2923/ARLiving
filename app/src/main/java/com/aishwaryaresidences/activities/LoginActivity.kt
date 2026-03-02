package com.aishwaryaresidences.activities

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.updatePadding
import androidx.lifecycle.ViewModelProvider
import com.aishwaryaresidences.R
import com.aishwaryaresidences.databinding.ActivityLoginBinding
import com.aishwaryaresidences.network.AuthManager
import com.aishwaryaresidences.utils.ValidationUtils
import com.aishwaryaresidences.viewmodels.AuthViewModel

/**
 * LoginActivity - User authentication screen.
 *
 * MAD Unit 1: Demonstrates setText(), getText(), Toast messages,
 *             input validation functions, and string formatting.
 * MAD Unit 2: Explicit intents (to RegisterActivity, to MainActivity),
 *             data passing between activities.
 * MAD Unit 5: MVVM with ViewModel and LiveData observation.
 */
class LoginActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLoginBinding
    private lateinit var viewModel: AuthViewModel
    private lateinit var authManager: AuthManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)
        
        // Handle Edge-to-Edge display insets
        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.updatePadding(top = systemBars.top, bottom = systemBars.bottom)
            insets
        }

        viewModel = ViewModelProvider(this)[AuthViewModel::class.java]
        authManager = AuthManager(this)

        // Unit 1: setText() - Setting welcome text dynamically
        binding.tvLoginTitle.setText(getString(R.string.login_title))

        setupRealTimeValidation()
        setupClickListeners()
        observeViewModel()
    }

    /**
     * Real-time inline validation using TextWatchers.
     * Shows errors as user types, clears when corrected.
     */
    private fun setupRealTimeValidation() {
        binding.etEmail.addTextChangedListener(object : android.text.TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: android.text.Editable?) {
                val email = s.toString().trim()
                if (email.isNotEmpty() && !ValidationUtils.isValidEmail(email)) {
                    binding.tilEmail.error = "Enter a valid email address"
                } else {
                    binding.tilEmail.error = null
                }
            }
        })

        binding.etPassword.addTextChangedListener(object : android.text.TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: android.text.Editable?) {
                val password = s.toString().trim()
                if (password.isNotEmpty() && !ValidationUtils.isValidPassword(password)) {
                    binding.tilPassword.error = "Minimum 6 characters"
                } else {
                    binding.tilPassword.error = null
                }
            }
        })
    }

    private fun setupClickListeners() {
        // Login button click
        binding.btnLogin.setOnClickListener {
            // Unit 1: getText() - Retrieve user input
            val email = binding.etEmail.text.toString().trim()
            val password = binding.etPassword.text.toString().trim()

            // Unit 1: Input validation functions
            if (!ValidationUtils.isValidEmail(email)) {
                binding.tilEmail.error = "Please enter a valid email"
                // Unit 1: Toast message for validation feedback
                Toast.makeText(this, "Invalid email format", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (!ValidationUtils.isValidPassword(password)) {
                binding.tilPassword.error = "Password must be at least 6 characters"
                Toast.makeText(this, "Password too short", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // Clear errors and attempt login
            binding.tilEmail.error = null
            binding.tilPassword.error = null
            viewModel.signIn(email, password)
        }

        // Unit 2: Explicit Intent to RegisterActivity
        binding.tvRegisterLink.setOnClickListener {
            val intent = Intent(this, RegisterActivity::class.java)
            startActivity(intent)
        }
    }

    private fun observeViewModel() {
        // Unit 5: LiveData observation
        viewModel.authResult.observe(this) { result ->
            result.onSuccess { json ->
                // Extract tokens and user info from Supabase response
                val accessToken = json.get("access_token")?.asString ?: ""
                val refreshToken = json.get("refresh_token")?.asString ?: ""

                // Get user info from the nested 'user' object
                val userObj = json.getAsJsonObject("user")
                val userId = userObj?.get("id")?.asString ?: ""
                val userEmail = userObj?.get("email")?.asString ?: ""

                // Save auth data
                authManager.saveTokens(accessToken, refreshToken)
                authManager.saveUserDetails(userId, userEmail, userEmail)

                // Unit 1: Toast message with string formatting
                val message = ValidationUtils.formatWelcomeMessage(userEmail)
                Toast.makeText(this, message, Toast.LENGTH_SHORT).show()

                // Unit 2: Explicit Intent with data passing
                val intent = Intent(this, MainActivity::class.java)
                intent.putExtra("user_name", userEmail)
                intent.putExtra("user_email", userEmail)
                startActivity(intent)
                finish()
            }
            result.onFailure { error ->
                // Unit 1: Toast message for errors
                Toast.makeText(this, "Login failed: ${error.message}", Toast.LENGTH_LONG).show()
            }
        }

        viewModel.isLoading.observe(this) { isLoading ->
            binding.btnLogin.isEnabled = !isLoading
            binding.progressLogin.visibility = if (isLoading) android.view.View.VISIBLE else android.view.View.GONE
        }
    }
}
