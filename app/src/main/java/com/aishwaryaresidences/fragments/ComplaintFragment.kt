package com.aishwaryaresidences.fragments

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.ContextMenu
import android.view.LayoutInflater
import android.view.MenuInflater
import android.view.MenuItem
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import com.aishwaryaresidences.R
import com.aishwaryaresidences.adapters.ComplaintAdapter
import com.aishwaryaresidences.databinding.FragmentComplaintBinding
import com.aishwaryaresidences.models.Complaint
import com.aishwaryaresidences.network.AuthManager
import com.aishwaryaresidences.viewmodels.ComplaintViewModel

/**
 * ComplaintFragment - Raise and view complaints.
 *
 * MAD Unit 1: setText(), getText(), Toast, validation.
 * MAD Unit 2: LinearLayout.
 * MAD Unit 4: Context Menu for deleting complaints (long press).
 * MAD Unit 5: RecyclerView with custom adapter, CRUD, MVVM.
 */
class ComplaintFragment : Fragment() {

    private var _binding: FragmentComplaintBinding? = null
    private val binding get() = _binding!!
    private lateinit var viewModel: ComplaintViewModel
    private lateinit var adapter: ComplaintAdapter
    private lateinit var authManager: AuthManager

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentComplaintBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        viewModel = ViewModelProvider(this)[ComplaintViewModel::class.java]
        authManager = AuthManager(requireContext())

        setupRecyclerView()
        setupForm()
        observeViewModel()

        authManager.getUserId()?.let { viewModel.loadComplaints(it) }
    }

    private fun setupRecyclerView() {
        adapter = ComplaintAdapter { complaint ->
            // Long press callback - complaint is stored in adapter for context menu
        }
        binding.rvComplaints.layoutManager = LinearLayoutManager(requireContext())
        binding.rvComplaints.adapter = adapter

        // Unit 4: Register RecyclerView for Context Menu
        registerForContextMenu(binding.rvComplaints)
    }

    /**
     * Unit 4: Context Menu creation - triggered on long press of complaint item.
     */
    override fun onCreateContextMenu(
        menu: ContextMenu, v: View, menuInfo: ContextMenu.ContextMenuInfo?
    ) {
        super.onCreateContextMenu(menu, v, menuInfo)
        val inflater: MenuInflater = requireActivity().menuInflater
        inflater.inflate(R.menu.menu_context_complaint, menu)
        menu.setHeaderTitle("Complaint Actions")
    }

    /**
     * Unit 4: Context Menu item selection - handles delete action.
     */
    override fun onContextItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.menu_delete_complaint -> {
                val complaint = adapter.selectedComplaint
                if (complaint != null) {
                    val userId = authManager.getUserId() ?: ""
                    viewModel.deleteComplaint(complaint.id, userId)
                    Toast.makeText(requireContext(), "Complaint deleted", Toast.LENGTH_SHORT).show()
                }
                true
            }
            else -> super.onContextItemSelected(item)
        }
    }

    private fun setupForm() {
        // Clear errors on typing
        val textWatcher = object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                binding.tilComplaintTitle.error = null
                binding.tilComplaintDescription.error = null
            }
            override fun afterTextChanged(s: Editable?) {}
        }
        
        binding.etComplaintTitle.addTextChangedListener(textWatcher)
        binding.etComplaintDescription.addTextChangedListener(textWatcher)

        binding.btnSubmitComplaint.setOnClickListener {
            val title = binding.etComplaintTitle.text.toString().trim()
            val description = binding.etComplaintDescription.text.toString().trim()
            val category = binding.spinnerComplaintCategory.selectedItem.toString()

            var isValid = true

            if (title.isEmpty()) {
                binding.tilComplaintTitle.error = "Title is required"
                isValid = false
            }
            if (description.isEmpty()) {
                binding.tilComplaintDescription.error = "Description is required"
                isValid = false
            }
            if (category == "Select Category") {
                Toast.makeText(requireContext(), "Please select a category", Toast.LENGTH_SHORT).show()
                isValid = false
            }

            if (!isValid) return@setOnClickListener

            val complaint = Complaint(
                userId = authManager.getUserId() ?: "",
                title = title,
                description = description,
                category = category
            )
            viewModel.createComplaint(complaint)
        }
    }

    private fun observeViewModel() {
        viewModel.complaints.observe(viewLifecycleOwner) { complaints ->
            adapter.updateComplaints(complaints)
            binding.tvEmptyComplaints.visibility =
                if (complaints.isEmpty()) View.VISIBLE else View.GONE
        }

        viewModel.createResult.observe(viewLifecycleOwner) { result ->
            result.onSuccess {
                Toast.makeText(requireContext(), "Complaint submitted!", Toast.LENGTH_SHORT).show()
                binding.etComplaintTitle.text?.clear()
                binding.etComplaintDescription.text?.clear()
                authManager.getUserId()?.let { viewModel.loadComplaints(it) }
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
