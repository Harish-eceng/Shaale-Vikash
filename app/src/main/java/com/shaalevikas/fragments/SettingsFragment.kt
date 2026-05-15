package com.shaalevikas.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.shaalevikas.databinding.FragmentSettingsBinding
import com.shaalevikas.viewmodels.SettingsViewModel

class SettingsFragment : Fragment() {
    private var _binding: FragmentSettingsBinding? = null
    private val binding get() = _binding!!
    private val viewModel: SettingsViewModel by viewModels()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentSettingsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        with(binding) {
            backButton.setOnClickListener { requireActivity().onBackPressedDispatcher.onBackPressed() }
            viewModel.darkMode.observe(viewLifecycleOwner) { darkModeSwitch.isChecked = it }
            viewModel.notifications.observe(viewLifecycleOwner) { notificationSwitch.isChecked = it }
            darkModeSwitch.setOnCheckedChangeListener { _, checked -> viewModel.setDarkMode(checked) }
            notificationSwitch.setOnCheckedChangeListener { _, checked -> viewModel.setNotifications(checked) }
            aboutButton.setOnClickListener {
                MaterialAlertDialogBuilder(requireContext())
                    .setTitle("About Shaale-Vikas")
                    .setMessage("A rural school infrastructure bridge for transparent alumni support. Pledges are simulated for showcase use.")
                    .setPositiveButton("OK", null)
                    .show()
            }
            privacyButton.setOnClickListener {
                MaterialAlertDialogBuilder(requireContext())
                    .setTitle("Privacy policy")
                    .setMessage("Demo data is used until Firebase is connected. Production deployments should publish school-specific privacy terms.")
                    .setPositiveButton("OK", null)
                    .show()
            }
        }
    }

    override fun onDestroyView() {
        _binding = null
        super.onDestroyView()
    }
}
