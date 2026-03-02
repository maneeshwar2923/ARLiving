package com.aishwaryaresidences.fragments

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.fragment.findNavController
import com.aishwaryaresidences.R
import com.aishwaryaresidences.databinding.FragmentDashboardBinding
import com.aishwaryaresidences.network.AuthManager
import com.aishwaryaresidences.utils.Constants
import com.aishwaryaresidences.utils.ValidationUtils
import com.aishwaryaresidences.viewmodels.SecurityViewModel
import com.google.zxing.BarcodeFormat
import com.google.zxing.qrcode.QRCodeWriter
import android.graphics.Bitmap
import android.graphics.Color

/**
 * DashboardFragment - Home screen with quick actions.
 *
 * MAD Unit 1: setText(), string formatting.
 * MAD Unit 2: Implicit intents (Call PG Owner, Open Maps), FrameLayout.
 * MAD Unit 3: ScrollView (vertical), CardView.
 * MAD Unit 4: Fragment with Navigation Component.
 */
class DashboardFragment : Fragment() {

    private var _binding: FragmentDashboardBinding? = null
    private val binding get() = _binding!!
    private lateinit var securityViewModel: SecurityViewModel
    private lateinit var authManager: AuthManager

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentDashboardBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        authManager = AuthManager(requireContext())
        securityViewModel = ViewModelProvider(this)[SecurityViewModel::class.java]

        // Unit 1: setText() with string formatting
        val userName = authManager.getUserName() ?: "Resident"
        val welcomeMsg = ValidationUtils.formatWelcomeMessage(userName)
        binding.tvWelcome.text = welcomeMsg

        // Show profile initial
        binding.tvProfileInitial.text = userName.first().uppercase()

        // Unit 1: String formatting for dynamic rent based on room type
        val roomType = authManager.getRoomType()
        val rentAmount = Constants.getRentForRoomType(roomType)
        val rentText = "Rent Due: ${ValidationUtils.formatCurrency(rentAmount)}"
        binding.tvRentDue.text = rentText

        setupQuickActions()
        setupImplicitIntents()
        setupGatePass()
    }

    private fun setupGatePass() {
        // Fallback or empty state initially
        binding.tvPassStatus.text = "Loading..."
        
        securityViewModel.gatePasses.observe(viewLifecycleOwner) { passes ->
            if (passes.isNotEmpty()) {
                val latestPass = passes.first() // Assuming ordered by created_at.desc
                generateQrCode(latestPass.qrData)
                binding.tvPassStatus.text = "Status: ${latestPass.passType} - ${latestPass.passStatus}"
                if (latestPass.passStatus == "Pending") {
                    binding.tvPassStatus.setTextColor(resources.getColor(R.color.status_warning, null))
                } else {
                    binding.tvPassStatus.setTextColor(resources.getColor(R.color.status_success, null))
                }
            } else {
                // Generate a standard pass if none exists
                val userId = authManager.getUserId() ?: ""
                generateQrCode("ARLIVING-STD-$userId")
                binding.tvPassStatus.text = "Status: Standard (Active)"
                binding.tvPassStatus.setTextColor(resources.getColor(R.color.status_success, null))
            }
        }

        securityViewModel.passCreated.observe(viewLifecycleOwner) { pass ->
            if (pass != null) {
                Toast.makeText(requireContext(), "Late Entry requested!", Toast.LENGTH_SHORT).show()
                securityViewModel.clearPassCreatedEvent()
            }
        }

        binding.btnLateEntry.setOnClickListener {
            val userId = authManager.getUserId() ?: return@setOnClickListener
            securityViewModel.requestLateEntry(userId)
            binding.btnLateEntry.isEnabled = false
            binding.btnLateEntry.postDelayed({ binding.btnLateEntry.isEnabled = true }, 5000)
        }

        authManager.getUserId()?.let { userId ->
            securityViewModel.loadGatePasses(userId)
        }
    }

    private fun generateQrCode(qrData: String) {
        try {
            val writer = QRCodeWriter()
            val bitMatrix = writer.encode(qrData, BarcodeFormat.QR_CODE, 512, 512)
            val config = Bitmap.Config.RGB_565
            val bmp = Bitmap.createBitmap(bitMatrix.width, bitMatrix.height, config)

            for (x in 0 until bitMatrix.width) {
                for (y in 0 until bitMatrix.height) {
                    bmp.setPixel(x, y, if (bitMatrix.get(x, y)) Color.BLACK else Color.WHITE)
                }
            }
            binding.ivQrCode.setImageBitmap(bmp)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun setupQuickActions() {
        // Unit 4: Navigation actions from dashboard cards
        binding.cardRent.setOnClickListener {
            findNavController().navigate(R.id.action_dashboard_to_rent)
        }
        // Pay Now shortcut → navigates to rent fragment
        binding.btnPayNow.setOnClickListener {
            findNavController().navigate(R.id.action_dashboard_to_rent)
        }
        binding.cardPayments.setOnClickListener {
            findNavController().navigate(R.id.action_dashboard_to_paymentHistory)
        }
        binding.cardComplaints.setOnClickListener {
            findNavController().navigate(R.id.action_dashboard_to_complaint)
        }
        binding.cardAnnouncements.setOnClickListener {
            findNavController().navigate(R.id.action_dashboard_to_announcement)
        }
    }

    private fun setupImplicitIntents() {
        // ══════════════════════════════════════════════════════════════
        // Unit 2: IMPLICIT INTENT - Call PG Owner
        // Uses ACTION_DIAL to open the phone dialer with the PG owner's number
        // ══════════════════════════════════════════════════════════════
        binding.btnCallOwner.setOnClickListener {
            val phoneUri = Uri.parse("tel:${Constants.PG_OWNER_PHONE}")
            val callIntent = Intent(Intent.ACTION_DIAL, phoneUri)
            if (callIntent.resolveActivity(requireActivity().packageManager) != null) {
                startActivity(callIntent)
            } else {
                Toast.makeText(requireContext(), "No phone app available", Toast.LENGTH_SHORT).show()
            }
        }

        // ══════════════════════════════════════════════════════════════
        // Unit 2: IMPLICIT INTENT - Open PG Location in Maps
        // Uses ACTION_VIEW with Google Maps URL
        // ══════════════════════════════════════════════════════════════
        binding.btnOpenMaps.setOnClickListener {
            val webUri = Uri.parse("https://maps.app.goo.gl/fc24zZncaFG3GFDM7")
            val mapsIntent = Intent(Intent.ACTION_VIEW, webUri)
            startActivity(mapsIntent)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
