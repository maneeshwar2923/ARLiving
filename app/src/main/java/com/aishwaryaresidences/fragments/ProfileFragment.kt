package com.aishwaryaresidences.fragments

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.aishwaryaresidences.activities.LoginActivity
import com.aishwaryaresidences.databinding.FragmentProfileBinding
import com.aishwaryaresidences.network.AuthManager

class ProfileFragment : Fragment() {

    private var _binding: FragmentProfileBinding? = null
    private val binding get() = _binding!!
    private lateinit var authManager: AuthManager

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentProfileBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        authManager = AuthManager(requireContext())

        setupProfileData()
        setupListeners()
    }

    private fun setupProfileData() {
        val name = authManager.getUserName() ?: "Resident"
        val email = authManager.getUserEmail() ?: "user@example.com"
        val roomType = authManager.getRoomType() ?: "Standard Room"

        binding.tvProfileName.text = name
        binding.tvProfileEmail.text = email
        binding.tvRoomType.text = roomType

        if (name.isNotEmpty()) {
            binding.tvProfileInitial.text = name.first().uppercase()
        }
    }

    private fun setupListeners() {
        binding.btnLogout.setOnClickListener {
            authManager.clearSession()
            Toast.makeText(requireContext(), "Logged out successfully", Toast.LENGTH_SHORT).show()

            val intent = Intent(requireContext(), LoginActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
            requireActivity().finish()
        }

        binding.switchNotifications.setOnCheckedChangeListener { _, isChecked ->
            val msg = if (isChecked) "Notifications Enabled" else "Notifications Disabled"
            Toast.makeText(requireContext(), msg, Toast.LENGTH_SHORT).show()
            // Assume we save this into SharedPreferences later
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
