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
import com.shaalevikas.adapters.SupporterAdapter
import com.shaalevikas.databinding.FragmentProfileBinding
import com.shaalevikas.utils.loadSchoolImage
import com.shaalevikas.viewmodels.ProfileViewModel

class ProfileFragment : Fragment() {
    private var _binding: FragmentProfileBinding? = null
    private val binding get() = _binding!!
    private val viewModel: ProfileViewModel by viewModels()
    private val adapter = SupporterAdapter()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentProfileBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        with(binding) {
            contributionsRecycler.layoutManager = LinearLayoutManager(requireContext())
            contributionsRecycler.adapter = adapter
            settingsButton.setOnClickListener { findNavController().navigate(R.id.action_profile_to_settings) }
            hallButton.setOnClickListener { findNavController().navigate(R.id.action_profile_to_hall) }
            editProfileButton.setOnClickListener { root.showSnackBar("Profile editing is ready for Firebase user document updates.") }
            logoutButton.setOnClickListener {
                viewModel.logout()
                findNavController().navigate(R.id.loginFragment)
            }

            viewModel.user.observe(viewLifecycleOwner) { user ->
                avatarImage.loadSchoolImage(user?.profileImage)
                nameText.text = user?.name?.ifBlank { "Shaale-Vikas supporter" } ?: "Guest supporter"
                emailText.text = user?.email?.ifBlank { "demo@shaalevikas.org" } ?: "demo@shaalevikas.org"
                roleText.text = user?.role ?: "Alumni/User"
            }
            viewModel.supporters.observe(viewLifecycleOwner) { adapter.submitList(it.take(3)) }
            viewModel.loadProfileData()
        }
    }

    private fun View.showSnackBar(message: String) {
        com.google.android.material.snackbar.Snackbar.make(this, message, com.google.android.material.snackbar.Snackbar.LENGTH_LONG).show()
    }

    override fun onDestroyView() {
        _binding = null
        super.onDestroyView()
    }
}
