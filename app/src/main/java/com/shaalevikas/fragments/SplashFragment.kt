package com.shaalevikas.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.view.doOnPreDraw
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.shaalevikas.R
import com.shaalevikas.databinding.FragmentSplashBinding
import com.shaalevikas.viewmodels.AuthViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class SplashFragment : Fragment() {
    private var _binding: FragmentSplashBinding? = null
    private val binding get() = _binding!!
    private val viewModel: AuthViewModel by viewModels()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentSplashBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        binding.logoImage.doOnPreDraw {
            binding.logoImage.animate().rotationBy(8f).scaleX(1.08f).scaleY(1.08f).setDuration(700).withEndAction {
                binding.logoImage.animate().rotationBy(-8f).scaleX(1f).scaleY(1f).setDuration(500).start()
            }.start()
        }
        viewLifecycleOwner.lifecycleScope.launch {
            delay(1400)
            val action = if (viewModel.currentUser() != null) R.id.action_splash_to_home else R.id.action_splash_to_login
            findNavController().navigate(action)
        }
    }

    override fun onDestroyView() {
        _binding = null
        super.onDestroyView()
    }
}
