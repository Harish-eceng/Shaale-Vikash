package com.shaalevikas.activities

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.isVisible
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.ui.setupWithNavController
import com.shaalevikas.R
import com.shaalevikas.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val navHost = supportFragmentManager.findFragmentById(R.id.navHostFragment) as NavHostFragment
        val navController = navHost.navController
        binding.bottomNavigation.setupWithNavController(navController)

        val fullScreenDestinations = setOf(
            R.id.splashFragment,
            R.id.loginFragment,
            R.id.signupFragment,
            R.id.addEditNeedFragment,
            R.id.needDetailsFragment,
            R.id.notificationsFragment,
            R.id.settingsFragment,
            R.id.hallOfFameFragment
        )

        navController.addOnDestinationChangedListener { _, destination, _ ->
            binding.bottomNavigation.isVisible = destination.id !in fullScreenDestinations
        }
    }
}
