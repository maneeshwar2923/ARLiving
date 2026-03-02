package com.aishwaryaresidences.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import androidx.cardview.widget.CardView
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.fragment.findNavController
import com.aishwaryaresidences.R
import com.aishwaryaresidences.databinding.FragmentMenuBinding
import com.aishwaryaresidences.models.Menu
import com.aishwaryaresidences.network.AuthManager
import com.aishwaryaresidences.network.SupabaseClient
import com.aishwaryaresidences.viewmodels.MenuViewModel
import android.widget.Toast
import android.graphics.Color

/**
 * MenuFragment - Weekly PG meal schedule.
 *
 * MAD Unit 3: HorizontalScrollView with CardView per day.
 * MAD Unit 4: Fragment with Navigation Component.
 * MAD Unit 5: MVVM with ViewModel and LiveData.
 * SDG 11 Mapping: Organized meal planning reduces food waste.
 */
class MenuFragment : Fragment() {

    private var _binding: FragmentMenuBinding? = null
    private val binding get() = _binding!!
    private lateinit var viewModel: MenuViewModel

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentMenuBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        viewModel = ViewModelProvider(this)[MenuViewModel::class.java]

        // Navigate to suggestion fragment
        binding.btnSuggestChange.setOnClickListener {
            findNavController().navigate(R.id.action_menu_to_suggestion)
        }

        observeViewModel()
        viewModel.loadWeeklyMenu()

        // Initialize poll for the current user
        val authManager = AuthManager(requireContext())
        val currentUserId = authManager.getUserId()
        
        if (currentUserId != null) {
            viewModel.checkTodayPoll(currentUserId)
            setupPollButtons(currentUserId)
        } else {
            // Hide poll if not logged in (fallback)
            binding.btnPollYes.isEnabled = false
            binding.btnPollNo.isEnabled = false
        }
    }

    private fun setupPollButtons(userId: String) {
        binding.btnPollYes.setOnClickListener {
            binding.btnPollYes.isEnabled = false
            binding.btnPollNo.isEnabled = false
            viewModel.submitMealPoll(userId, true)
        }

        binding.btnPollNo.setOnClickListener {
            binding.btnPollYes.isEnabled = false
            binding.btnPollNo.isEnabled = false
            viewModel.submitMealPoll(userId, false)
        }
    }

    private fun observeViewModel() {
        viewModel.weeklyMenu.observe(viewLifecycleOwner) { menus ->
            if (menus.isNotEmpty()) {
                populateMenuCards(menus)
            }
            // If empty, the static Monday card from XML remains as a template
        }

        viewModel.pollStatus.observe(viewLifecycleOwner) { poll ->
            if (poll != null) {
                // User has already voted
                binding.btnPollYes.isEnabled = false
                binding.btnPollNo.isEnabled = false

                if (poll.willDine) {
                    binding.btnPollYes.text = "✓ Booked"
                    binding.btnPollYes.setBackgroundColor(resources.getColor(R.color.status_success, null))
                    binding.btnPollYes.setTextColor(Color.WHITE)
                    binding.btnPollNo.alpha = 0.5f
                } else {
                    binding.btnPollNo.text = "✓ Skipped"
                    binding.btnPollNo.setBackgroundColor(resources.getColor(R.color.status_error, null))
                    binding.btnPollNo.setTextColor(Color.WHITE)
                    binding.btnPollYes.alpha = 0.5f
                }
            }
        }

        viewModel.pollSubmitSuccess.observe(viewLifecycleOwner) { success ->
            if (success) {
                Toast.makeText(requireContext(), "Meal preference saved!", Toast.LENGTH_SHORT).show()
            }
        }
    }

    /**
     * Dynamically creates CardViews for each day in HorizontalScrollView.
     * Replaces the static template with actual data from Supabase.
     */
    private fun populateMenuCards(menus: List<Menu>) {
        binding.menuContainer.removeAllViews()

        for (menu in menus) {
            val cardView = CardView(requireContext()).apply {
                layoutParams = LinearLayout.LayoutParams(
                    resources.getDimensionPixelSize(R.dimen.menu_card_width_fallback).takeIf { it > 0 } ?: 780,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                ).apply {
                    marginEnd = 32
                }
                radius = 40f
                cardElevation = 0f
                setCardBackgroundColor(resources.getColor(R.color.surface, null))
                setContentPadding(48, 48, 48, 48)
            }

            val contentLayout = LinearLayout(requireContext()).apply {
                orientation = LinearLayout.VERTICAL
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                )
            }

            // Day title
            contentLayout.addView(TextView(requireContext()).apply {
                text = menu.dayOfWeek
                textSize = 18f
                setTextColor(resources.getColor(R.color.primary, null))
                setTypeface(typeface, android.graphics.Typeface.BOLD)
            })

            // Meal items
            val meals = listOf(
                "🌅 Breakfast" to menu.breakfast,
                "🍛 Lunch" to menu.lunch,
                "🍪 Snacks" to menu.snacks,
                "🌙 Dinner" to menu.dinner
            )

            for ((label, value) in meals) {
                contentLayout.addView(TextView(requireContext()).apply {
                    text = label
                    textSize = 13f
                    setPadding(0, 24, 0, 0)
                    setTextColor(resources.getColor(R.color.on_surface_secondary, null))
                })
                contentLayout.addView(TextView(requireContext()).apply {
                    text = value.ifEmpty { "Not set" }
                    textSize = 14f
                    setTextColor(resources.getColor(R.color.on_surface, null))
                })
            }

            cardView.addView(contentLayout)
            binding.menuContainer.addView(cardView)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
