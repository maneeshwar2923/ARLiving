package com.aishwaryaresidences.fragments

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import com.aishwaryaresidences.adapters.SuggestionAdapter
import com.aishwaryaresidences.databinding.FragmentSuggestionBinding
import com.aishwaryaresidences.models.Suggestion
import com.aishwaryaresidences.network.AuthManager
import com.aishwaryaresidences.viewmodels.SuggestionViewModel

/**
 * SuggestionFragment - Submit and view menu/facility suggestions.
 *
 * MAD Unit 4: Fragment with Navigation Component.
 * MAD Unit 5: RecyclerView, custom adapter, CRUD, MVVM.
 * SDG 11: Participatory feedback for inclusive community governance.
 */
class SuggestionFragment : Fragment() {

    private var _binding: FragmentSuggestionBinding? = null
    private val binding get() = _binding!!
    private lateinit var viewModel: SuggestionViewModel
    private lateinit var adapter: SuggestionAdapter
    private lateinit var authManager: AuthManager

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentSuggestionBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        viewModel = ViewModelProvider(this)[SuggestionViewModel::class.java]
        authManager = AuthManager(requireContext())

        setupRecyclerView()
        setupForm()
        observeViewModel()

        authManager.getUserId()?.let { viewModel.loadSuggestions(it) }
    }

    private fun setupRecyclerView() {
        adapter = SuggestionAdapter()
        binding.rvSuggestions.layoutManager = LinearLayoutManager(requireContext())
        binding.rvSuggestions.adapter = adapter
    }

    private fun setupForm() {
        // Clear errors on typing
        val textWatcher = object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                binding.tilSuggestion.error = null
            }
            override fun afterTextChanged(s: Editable?) {}
        }
        
        binding.etSuggestion.addTextChangedListener(textWatcher)

        binding.btnSubmitSuggestion.setOnClickListener {
            val text = binding.etSuggestion.text.toString().trim()
            val day = binding.spinnerDay.selectedItem.toString()
            val meal = binding.spinnerMeal.selectedItem.toString()

            var isValid = true

            if (text.isEmpty()) {
                binding.tilSuggestion.error = "Suggestion text is required"
                isValid = false
            }
            if (day == "Select Day" || meal == "Select Meal") {
                Toast.makeText(requireContext(), "Please select a Day and Meal", Toast.LENGTH_SHORT).show()
                isValid = false
            }

            if (!isValid) return@setOnClickListener

            val category = "$day - $meal"
            
            val suggestion = Suggestion(
                userId = authManager.getUserId() ?: "",
                suggestionText = text,
                category = category
            )
            viewModel.createSuggestion(suggestion)
        }
    }

    private fun observeViewModel() {
        viewModel.suggestions.observe(viewLifecycleOwner) { suggestions ->
            adapter.updateSuggestions(suggestions)
            binding.tvEmptySuggestions.visibility =
                if (suggestions.isEmpty()) View.VISIBLE else View.GONE
        }

        viewModel.createResult.observe(viewLifecycleOwner) { result ->
            result.onSuccess {
                Toast.makeText(requireContext(), "Suggestion submitted!", Toast.LENGTH_SHORT).show()
                binding.etSuggestion.text?.clear()
                authManager.getUserId()?.let { viewModel.loadSuggestions(it) }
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
