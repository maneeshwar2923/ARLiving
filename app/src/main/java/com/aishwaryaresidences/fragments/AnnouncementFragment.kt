package com.aishwaryaresidences.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import com.aishwaryaresidences.adapters.AnnouncementAdapter
import com.aishwaryaresidences.databinding.FragmentAnnouncementBinding
import com.aishwaryaresidences.viewmodels.AnnouncementViewModel

/**
 * AnnouncementFragment - View PG announcements and notices.
 *
 * MAD Unit 4: Fragment with Navigation Component.
 * MAD Unit 5: RecyclerView with CardView items, MVVM.
 * SDG 11: Digital communication for community awareness.
 */
class AnnouncementFragment : Fragment() {

    private var _binding: FragmentAnnouncementBinding? = null
    private val binding get() = _binding!!
    private lateinit var viewModel: AnnouncementViewModel
    private lateinit var adapter: AnnouncementAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentAnnouncementBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        viewModel = ViewModelProvider(this)[AnnouncementViewModel::class.java]

        setupRecyclerView()
        observeViewModel()

        viewModel.loadAnnouncements()
    }

    private fun setupRecyclerView() {
        adapter = AnnouncementAdapter()
        binding.rvAnnouncements.layoutManager = LinearLayoutManager(requireContext())
        binding.rvAnnouncements.adapter = adapter
    }

    private fun observeViewModel() {
        viewModel.announcements.observe(viewLifecycleOwner) { announcements ->
            adapter.updateAnnouncements(announcements)
            binding.tvEmptyAnnouncements.visibility =
                if (announcements.isEmpty()) View.VISIBLE else View.GONE
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
