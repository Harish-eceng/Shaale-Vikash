package com.shaalevikas.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.shaalevikas.R
import com.shaalevikas.adapters.NeedAdapter
import com.shaalevikas.databinding.FragmentHomeBinding
import com.shaalevikas.viewmodels.AuthViewModel
import com.shaalevikas.viewmodels.DashboardViewModel

class HomeFragment : Fragment() {
    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!
    private val dashboardViewModel: DashboardViewModel by viewModels()
    private val authViewModel: AuthViewModel by viewModels()
    private lateinit var adapter: NeedAdapter

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        with(binding) {
            adapter = NeedAdapter(
                onOpen = { need -> findNavController().navigate(R.id.needDetailsFragment, Bundle().apply { putString("needId", need.id) }) },
                onPledge = { need -> findNavController().navigate(R.id.needsFragment, Bundle().apply { putString("needId", need.id) }) }
            )
            recentRecycler.layoutManager = LinearLayoutManager(requireContext())
            recentRecycler.adapter = adapter

            notificationButton.setOnClickListener { findNavController().navigate(R.id.action_home_to_notifications) }
            settingsButton.setOnClickListener { findNavController().navigate(R.id.action_home_to_settings) }

            dashboardViewModel.stats.observe(viewLifecycleOwner) {
                totalCard.valueText.text = it.totalNeeds.toString()
                totalCard.labelText.text = "Needs posted"
                completedCard.valueText.text = it.completedProjects.toString()
                completedCard.labelText.text = "Completed"
                activeCard.valueText.text = it.activeProjects.toString()
                activeCard.labelText.text = "Active"
                progressText.text = "${it.averageProgress}%"
                overviewProgress.progress = it.averageProgress
            }
            dashboardViewModel.recentNeeds.observe(viewLifecycleOwner) { adapter.submitList(it) }
            authViewModel.profile.observe(viewLifecycleOwner) { user ->
                welcomeText.text = "Welcome${user?.name?.takeIf { it.isNotBlank() }?.let { ", $it" } ?: ""}"
            }

            authViewModel.loadProfile()
            dashboardViewModel.observeDashboard()
        }
    }

    override fun onDestroyView() {
        _binding = null
        super.onDestroyView()
    }
}
