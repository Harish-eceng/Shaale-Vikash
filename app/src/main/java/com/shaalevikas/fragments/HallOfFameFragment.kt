package com.shaalevikas.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.shaalevikas.adapters.SupporterAdapter
import com.shaalevikas.databinding.FragmentHallOfFameBinding
import com.shaalevikas.viewmodels.ProfileViewModel

class HallOfFameFragment : Fragment() {
    private var _binding: FragmentHallOfFameBinding? = null
    private val binding get() = _binding!!
    private val viewModel: ProfileViewModel by viewModels()
    private val adapter = SupporterAdapter()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentHallOfFameBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        with(binding) {
            backButton.setOnClickListener { requireActivity().onBackPressedDispatcher.onBackPressed() }
            supportersRecycler.layoutManager = LinearLayoutManager(requireContext())
            supportersRecycler.adapter = adapter
            viewModel.supporters.observe(viewLifecycleOwner) { adapter.submitList(it) }
            viewModel.loadProfileData()
        }
    }

    override fun onDestroyView() {
        _binding = null
        super.onDestroyView()
    }
}
