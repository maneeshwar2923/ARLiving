package com.aishwaryaresidences.activities

import android.app.DatePickerDialog
import android.content.Intent
import android.os.Bundle
import android.widget.RadioButton
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.updatePadding
import androidx.lifecycle.ViewModelProvider
import com.aishwaryaresidences.R
import com.aishwaryaresidences.databinding.ActivityRegisterBinding
import com.aishwaryaresidences.network.AuthManager
import com.aishwaryaresidences.utils.ValidationUtils
import com.aishwaryaresidences.viewmodels.AuthViewModel
import java.util.Calendar

/**
 * RegisterActivity - New user registration screen.
 *
 * MAD Unit 1: setText(), getText(), Toast, input validation, string formatting.
 * MAD Unit 2: RelativeLayout + LinearLayout, explicit intents, data passing.
 * MAD Unit 3: ALL 8 Input Controls demonstrated:
 *   1. EditText (name, email, phone, password, room number)
 *   2. Spinner (room type selection)
 *   3. RadioGroup (gender selection)
 *   4. SeekBar (used in RentFragment, referenced here conceptually)
 *   5. Button (register button)
 *   6. CheckBox (terms agreement)
 *   7. Switch (notifications toggle)
 *   8. DatePicker (date of birth via DatePickerDialog)
 */
class RegisterActivity : AppCompatActivity() {

    private lateinit var binding: ActivityRegisterBinding
    private lateinit var viewModel: AuthViewModel
    private lateinit var authManager: AuthManager
    private var selectedDob: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityRegisterBinding.inflate(layoutInflater)
        setContentView(binding.root)
        
        // Handle Edge-to-Edge display insets
        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.updatePadding(top = systemBars.top, bottom = systemBars.bottom)
            insets
        }

        viewModel = ViewModelProvider(this)[AuthViewModel::class.java]
        authManager = AuthManager(this)

        setupClickListeners()
        observeViewModel()
    }

    private fun setupClickListeners() {
        // INPUT CONTROL 8: DatePicker via DatePickerDialog
        binding.btnSelectDob.setOnClickListener {
            showDatePicker()
        }

        // INPUT CONTROL 5: Button click handler
        binding.btnRegister.setOnClickListener {
            attemptRegistration()
        }

        // Unit 2: Explicit Intent back to LoginActivity
        binding.tvLoginLink.setOnClickListener {
            val intent = Intent(this, LoginActivity::class.java)
            startActivity(intent)
            finish()
        }
        
        // Handle Back button
        binding.btnBack.setOnClickListener {
            onBackPressedDispatcher.onBackPressed()
        }
    }

    /**
     * Unit 3: DatePicker demonstration via DatePickerDialog.
     * Shows a date picker dialog for selecting date of birth.
     */
    private fun showDatePicker() {
        val calendar = Calendar.getInstance()
        val year = calendar.get(Calendar.YEAR) - 18  // Default to 18 years ago
        val month = calendar.get(Calendar.MONTH)
        val day = calendar.get(Calendar.DAY_OF_MONTH)

        val datePickerDialog = DatePickerDialog(
            this,
            { _, selectedYear, selectedMonth, selectedDay ->
                // Unit 1: String formatting for date display
                selectedDob = String.format("%02d/%02d/%04d", selectedDay, selectedMonth + 1, selectedYear)
                // Unit 1: setText() to update the date display
                binding.tvSelectedDob.setText(selectedDob)
            },
            year, month, day
        )
        datePickerDialog.datePicker.maxDate = System.currentTimeMillis()
        datePickerDialog.show()
    }

    /**
     * Validates all form inputs and attempts registration.
     * Demonstrates Unit 1: Comprehensive input validation.
     */
    private fun attemptRegistration() {
        // Unit 1: getText() to retrieve all input values
        val fullName = binding.etFullName.text.toString().trim()
        val email = binding.etRegEmail.text.toString().trim()
        val phone = binding.etPhone.text.toString().trim()
        val password = binding.etRegPassword.text.toString().trim()
        val confirmPassword = binding.etConfirmPassword.text.toString().trim()
        val roomNumber = binding.etRoomNumber.text.toString().trim()

        // INPUT CONTROL 2: Spinner value retrieval
        val roomType = binding.spinnerRoomType.selectedItem.toString()

        // INPUT CONTROL 3: RadioGroup value retrieval
        val selectedGenderId = binding.radioGender.checkedRadioButtonId
        val gender = if (selectedGenderId != -1) {
            findViewById<RadioButton>(selectedGenderId).text.toString()
        } else ""

        // INPUT CONTROL 6: CheckBox state
        val agreedToTerms = binding.cbTerms.isChecked

        // INPUT CONTROL 7: Switch state
        val notificationsEnabled = binding.switchNotifications.isChecked

        // Unit 1: Comprehensive input validation
        if (!ValidationUtils.isNotEmpty(fullName)) {
            Toast.makeText(this, "Please enter your full name", Toast.LENGTH_SHORT).show()
            return
        }
        if (!ValidationUtils.isValidEmail(email)) {
            Toast.makeText(this, "Please enter a valid email", Toast.LENGTH_SHORT).show()
            return
        }
        if (!ValidationUtils.isValidPhone(phone)) {
            Toast.makeText(this, "Please enter a valid 10-digit phone number", Toast.LENGTH_SHORT).show()
            return
        }
        if (!ValidationUtils.isValidPassword(password)) {
            Toast.makeText(this, "Password must be at least 6 characters", Toast.LENGTH_SHORT).show()
            return
        }
        if (!ValidationUtils.doPasswordsMatch(password, confirmPassword)) {
            Toast.makeText(this, "Passwords do not match", Toast.LENGTH_SHORT).show()
            return
        }
        if (!ValidationUtils.isValidRoomNumber(roomNumber)) {
            Toast.makeText(this, "Please enter a valid room number", Toast.LENGTH_SHORT).show()
            return
        }
        if (roomType == "Select Room Type") {
            Toast.makeText(this, "Please select a room type", Toast.LENGTH_SHORT).show()
            return
        }
        if (gender.isEmpty()) {
            Toast.makeText(this, "Please select your gender", Toast.LENGTH_SHORT).show()
            return
        }
        if (selectedDob.isEmpty()) {
            Toast.makeText(this, "Please select your date of birth", Toast.LENGTH_SHORT).show()
            return
        }
        if (!agreedToTerms) {
            Toast.makeText(this, "You must agree to the terms and conditions", Toast.LENGTH_SHORT).show()
            return
        }

        // All validations passed → attempt signup via Supabase
        // Unit 1: String formatting for success message
        val formattedMessage = String.format("Registering %s...", fullName)
        Toast.makeText(this, formattedMessage, Toast.LENGTH_SHORT).show()

        viewModel.signUp(email, password)
    }

    private fun observeViewModel() {
        viewModel.authResult.observe(this) { result ->
            result.onSuccess { json ->
                // Do NOT save tokens or auto-login.
                // Redirect user to the verification screen.
                val userObj = json.getAsJsonObject("user")
                val userEmail = userObj?.get("email")?.asString
                    ?: binding.etRegEmail.text.toString().trim()

                // Save room type locally so we know how much rent to charge
                val roomType = binding.spinnerRoomType.selectedItem.toString()
                AuthManager(this@RegisterActivity).saveRoomType(roomType)

                Toast.makeText(this,
                    "Account created! Please verify your email.",
                    Toast.LENGTH_LONG).show()

                // Unit 2: Explicit Intent with data passing → VerifyEmailActivity
                val intent = Intent(this, VerifyEmailActivity::class.java)
                intent.putExtra("user_email", userEmail)
                intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                startActivity(intent)
                finish()
            }
            result.onFailure { error ->
                Toast.makeText(this,
                    "Registration failed: ${error.message}",
                    Toast.LENGTH_LONG).show()
            }
        }

        viewModel.isLoading.observe(this) { isLoading ->
            binding.btnRegister.isEnabled = !isLoading
            binding.progressRegister.visibility =
                if (isLoading) android.view.View.VISIBLE else android.view.View.GONE
        }
    }
}
