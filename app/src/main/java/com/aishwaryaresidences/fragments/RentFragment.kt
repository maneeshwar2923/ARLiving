package com.aishwaryaresidences.fragments

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.SeekBar
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.fragment.findNavController
import com.aishwaryaresidences.R
import com.aishwaryaresidences.databinding.FragmentRentBinding
import com.aishwaryaresidences.models.Payment
import com.aishwaryaresidences.network.AuthManager
import com.aishwaryaresidences.utils.Constants
import com.aishwaryaresidences.utils.ValidationUtils
import com.aishwaryaresidences.viewmodels.RentViewModel
import java.text.SimpleDateFormat
import java.util.*

/**
 * RentFragment - View rent due and submit payment entry.
 *
 * MAD Unit 1: setText(), getText(), Toast, string formatting.
 * MAD Unit 3: SeekBar (Range Input) for food rating, ConstraintLayout.
 * MAD Unit 4: Fragment with Navigation Component.
 * MAD Unit 5: MVVM with ViewModel.
 */
class RentFragment : Fragment() {

    private var _binding: FragmentRentBinding? = null
    private val binding get() = _binding!!
    private lateinit var viewModel: RentViewModel
    private lateinit var authManager: AuthManager

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentRentBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        viewModel = ViewModelProvider(this)[RentViewModel::class.java]
        authManager = AuthManager(requireContext())

        // Unit 1: setText() with string formatting for currency display
        // Dynamic rent based on user's room type
        val roomType = authManager.getRoomType()
        val rentAmount = Constants.getRentForRoomType(roomType)
        binding.tvRentAmount.text = ValidationUtils.formatCurrency(rentAmount)

        setupFoodRating()
        setupPaymentForm()
        observeViewModel()
    }

    /**
     * Interactive Emoji Food Rating (Zero Waste Accountability)
     * For the presentation, this records the rating visually and shows a Toast.
     */
    private fun setupFoodRating() {
        val ratingButtons = listOf(
            binding.btnRate1,
            binding.btnRate2,
            binding.btnRate3,
            binding.btnRate4,
            binding.btnRate5
        )

        ratingButtons.forEachIndexed { index, layout ->
            layout.setOnClickListener {
                // Reset all backgrounds
                ratingButtons.forEach { btn ->
                    btn.setBackgroundResource(R.drawable.bg_rounded_field)
                    btn.backgroundTintList = android.content.res.ColorStateList.valueOf(android.graphics.Color.TRANSPARENT)
                }

                // Highlight selected
                layout.setBackgroundResource(R.drawable.bg_rounded_field)
                layout.backgroundTintList = android.content.res.ColorStateList.valueOf(resources.getColor(R.color.primary_light, null))

                val ratingValue = index + 1
                Toast.makeText(requireContext(), "Rating $ratingValue/5 submitted anonymously.", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun setupPaymentForm() {
        // Clear errors on typing
        val textWatcher = object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                binding.tilPaymentAmount.error = null
                binding.tilTransactionRef.error = null
            }
            override fun afterTextChanged(s: Editable?) {}
        }
        
        binding.etPaymentAmount.addTextChangedListener(textWatcher)
        binding.etTransactionRef.addTextChangedListener(textWatcher)

        binding.btnSubmitPayment.setOnClickListener {
            val amountStr = binding.etPaymentAmount.text.toString().trim()
            val method = binding.spinnerPaymentMethod.selectedItem.toString()
            val transRef = binding.etTransactionRef.text.toString().trim()

            var isValid = true
            
            if (amountStr.isEmpty()) {
                binding.tilPaymentAmount.error = "Amount is required"
                isValid = false
            }
            if (transRef.isEmpty()) {
                binding.tilTransactionRef.error = "Transaction Ref is required"
                isValid = false
            }
            if (method == "Select Method") {
                Toast.makeText(requireContext(), "Please select a payment method", Toast.LENGTH_SHORT).show()
                isValid = false
            }

            if (!isValid) return@setOnClickListener

            val amount = amountStr.toDoubleOrNull() ?: 0.0
            val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
            val calendar = Calendar.getInstance()

            val payment = Payment(
                userId = authManager.getUserId() ?: "",
                amount = amount,
                month = SimpleDateFormat("MMMM", Locale.getDefault()).format(calendar.time),
                year = calendar.get(Calendar.YEAR),
                paymentDate = dateFormat.format(calendar.time),
                paymentMethod = method,
                status = "pending",
                transactionRef = transRef
            )

            viewModel.submitPayment(payment)
        }

        // Navigate to payment history
        binding.btnViewHistory.setOnClickListener {
            findNavController().navigate(R.id.action_rent_to_paymentHistory)
        }
    }

    private fun observeViewModel() {
        viewModel.paymentResult.observe(viewLifecycleOwner) { result ->
            result.onSuccess {
                Toast.makeText(requireContext(), "Payment submitted successfully!", Toast.LENGTH_SHORT).show()
                // Clear form
                binding.etPaymentAmount.text?.clear()
                binding.etTransactionRef.text?.clear()
            }
            result.onFailure { error ->
                Toast.makeText(requireContext(), "Failed: ${error.message}", Toast.LENGTH_LONG).show()
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
