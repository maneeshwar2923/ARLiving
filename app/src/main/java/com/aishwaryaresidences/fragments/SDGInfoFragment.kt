package com.aishwaryaresidences.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.aishwaryaresidences.databinding.FragmentSdgInfoBinding

/**
 * SDGInfoFragment - Dedicated fragment for UN SDG 11 information.
 *
 * SDG REQUIREMENT: Explains how Aishwarya Residences (a digital PG management app)
 * aligns with United Nations Sustainable Development Goal 11:
 * "Sustainable Cities and Communities"
 *
 * SDG 11 MAPPING:
 * - Digital Payments → Reduces paper waste, promotes efficiency
 * - Online Complaints → Faster maintenance resolution → Better living conditions
 * - Menu Planning → Reduces food waste in shared housing
 * - Announcements → Timely communication → Stronger community bonds
 * - Suggestions → Participatory governance → Inclusive decision-making
 *
 * This fragment is accessible via:
 * 1. Options Menu → SDG 11 Info (Unit 4)
 * 2. Navigation Component (Unit 4)
 *
 * MAD Unit 4: Fragment #8 in the minimum 6 required fragments.
 */
class SDGInfoFragment : Fragment() {

    private var _binding: FragmentSdgInfoBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentSdgInfoBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        // SDG description is loaded from strings.xml via the XML layout
        // All SDG mapping content is defined in @string/sdg_description
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
