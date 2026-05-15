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
import com.shaalevikas.databinding.FragmentLoginBinding
import com.shaalevikas.models.UiState
import com.shaalevikas.utils.showSnack
import com.shaalevikas.viewmodels.AuthViewModel

class LoginFragment : Fragment() {
    private var _binding: FragmentLoginBinding? = null
    private val binding get() = _binding!!
    private val viewModel: AuthViewModel by viewModels()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentLoginBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        with(binding) {
            loginButton.setOnClickListener {
                viewModel.login(emailInput.text.toString(), passwordInput.text.toString())
            }
            signupButton.setOnClickListener { findNavController().navigate(R.id.action_login_to_signup) }
            guestLoginButton.setOnClickListener { findNavController().navigate(R.id.action_login_to_home) }
            forgotPasswordButton.setOnClickListener {
                viewModel.forgotPassword(emailInput.text.toString()) { message -> root.showSnack(message) }
            }

            viewModel.authState.observe(viewLifecycleOwner) { state ->
                progressIndicator.isVisible = state is UiState.Loading
                loginButton.isEnabled = state !is UiState.Loading
                when (state) {
                    is UiState.Success -> findNavController().navigate(R.id.action_login_to_home)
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
