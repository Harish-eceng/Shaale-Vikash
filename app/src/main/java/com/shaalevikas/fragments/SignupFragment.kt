package com.shaalevikas.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.shaalevikas.R
import com.shaalevikas.databinding.FragmentSignupBinding
import com.shaalevikas.models.Role
import com.shaalevikas.models.UiState
import com.shaalevikas.utils.showSnack
import com.shaalevikas.viewmodels.AuthViewModel

class SignupFragment : Fragment() {
    private var _binding: FragmentSignupBinding? = null
    private val binding get() = _binding!!
    private val viewModel: AuthViewModel by viewModels()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentSignupBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        with(binding) {
            signupButton.setOnClickListener {
                val role = if (adminRole.isChecked) Role.ADMIN else Role.ALUMNI
                viewModel.signup(nameInput.text.toString(), emailInput.text.toString(), passwordInput.text.toString(), role)
            }
            loginButton.setOnClickListener { findNavController().popBackStack() }

            viewModel.signupState.observe(viewLifecycleOwner) { state ->
                progressIndicator.isVisible = state is UiState.Loading
                signupButton.isEnabled = state !is UiState.Loading
                when (state) {
                    is UiState.Success -> findNavController().navigate(R.id.action_signup_to_home)
                    is UiState.Error -> root.showSnack(state.message)
                    else -> Unit
                }
            }
        }
    }

    override fun onDestroyView() {
        _binding = null
        super.onDestroyView()
    }
}
