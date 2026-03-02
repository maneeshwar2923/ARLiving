package com.aishwaryaresidences.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.PopupMenu
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import com.aishwaryaresidences.R
import com.aishwaryaresidences.adapters.PaymentAdapter
import com.aishwaryaresidences.databinding.FragmentPaymentHistoryBinding
import com.aishwaryaresidences.network.AuthManager
import com.aishwaryaresidences.viewmodels.PaymentHistoryViewModel

/**
 * PaymentHistoryFragment - Displays all payment records.
 *
 * MAD Unit 4: Popup Menu for sorting payments by date or status.
 * MAD Unit 5: RecyclerView with custom PaymentAdapter, MVVM.
 */
class PaymentHistoryFragment : Fragment() {

    private var _binding: FragmentPaymentHistoryBinding? = null
    private val binding get() = _binding!!
    private lateinit var viewModel: PaymentHistoryViewModel
    private lateinit var adapter: PaymentAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentPaymentHistoryBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        viewModel = ViewModelProvider(this)[PaymentHistoryViewModel::class.java]
        val authManager = AuthManager(requireContext())

        setupRecyclerView()
        setupPopupMenu()
        observeViewModel()

        // Load payments for current user
        authManager.getUserId()?.let { viewModel.loadPayments(it) }
    }

    /**
     * Unit 5: RecyclerView setup with custom adapter and LinearLayoutManager.
     */
    private fun setupRecyclerView() {
        adapter = PaymentAdapter()
        binding.rvPayments.layoutManager = LinearLayoutManager(requireContext())
        binding.rvPayments.adapter = adapter
    }

    /**
     * Unit 4: Popup Menu - Sort payments by date or status.
     * Triggered by the Sort button in the header.
     */
    private fun setupPopupMenu() {
        binding.btnSort.setOnClickListener { anchorView ->
            val popupMenu = PopupMenu(requireContext(), anchorView)
            popupMenu.menuInflater.inflate(R.menu.menu_popup_payment, popupMenu.menu)

            popupMenu.setOnMenuItemClickListener { menuItem ->
                when (menuItem.itemId) {
                    R.id.sort_by_date -> {
                        viewModel.sortByDate()
                        true
                    }
                    R.id.sort_by_status -> {
                        viewModel.sortByStatus()
                        true
                    }
                    else -> false
                }
            }
            popupMenu.show()
        }
    }

    private fun observeViewModel() {
        viewModel.payments.observe(viewLifecycleOwner) { payments ->
            adapter.updatePayments(payments)
            binding.tvEmptyPayments.visibility =
                if (payments.isEmpty()) View.VISIBLE else View.GONE
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
