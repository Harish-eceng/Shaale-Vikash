package com.shaalevikas.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.shaalevikas.adapters.NotificationAdapter
import com.shaalevikas.databinding.FragmentNotificationsBinding
import com.shaalevikas.viewmodels.ProfileViewModel

class NotificationsFragment : Fragment() {
    private var _binding: FragmentNotificationsBinding? = null
    private val binding get() = _binding!!
    private val viewModel: ProfileViewModel by viewModels()
    private val adapter = NotificationAdapter()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentNotificationsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        with(binding) {
            backButton.setOnClickListener { requireActivity().onBackPressedDispatcher.onBackPressed() }
            notificationsRecycler.layoutManager = LinearLayoutManager(requireContext())
            notificationsRecycler.adapter = adapter
            viewModel.notifications.observe(viewLifecycleOwner) { adapter.submitList(it) }
            viewModel.loadProfileData()
        }
    }

    override fun onDestroyView() {
        _binding = null
        super.onDestroyView()
    }
}
