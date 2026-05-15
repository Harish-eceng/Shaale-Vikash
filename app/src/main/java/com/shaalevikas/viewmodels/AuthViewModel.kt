package com.shaalevikas.viewmodels

import android.util.Patterns
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseUser
import com.shaalevikas.models.AppUser
import com.shaalevikas.models.Role
import com.shaalevikas.models.UiState
import com.shaalevikas.repositories.AuthRepository
import kotlinx.coroutines.launch

class AuthViewModel : ViewModel() {
    private val repository = AuthRepository()

    private val _authState = MutableLiveData<UiState<FirebaseUser>>(UiState.Idle)
    val authState: LiveData<UiState<FirebaseUser>> = _authState

    private val _signupState = MutableLiveData<UiState<AppUser>>(UiState.Idle)
    val signupState: LiveData<UiState<AppUser>> = _signupState

    private val _profile = MutableLiveData<AppUser?>()
    val profile: LiveData<AppUser?> = _profile

    fun currentUser() = repository.currentUser

    fun login(email: String, password: String) {
        val validation = validateCredentials(email, password)
        if (validation != null) {
            _authState.value = UiState.Error(validation)
            return
        }
        _authState.value = UiState.Loading
        viewModelScope.launch {
            _authState.value = runCatching { repository.login(email, password) }
                .fold({ UiState.Success(it) }, { UiState.Error(it.localizedMessage ?: "Login failed.") })
        }
    }

    fun signup(name: String, email: String, password: String, role: Role) {
        if (name.trim().length < 3) {
            _signupState.value = UiState.Error("Please enter a valid name.")
            return
        }
        val validation = validateCredentials(email, password)
        if (validation != null) {
            _signupState.value = UiState.Error(validation)
            return
        }
        _signupState.value = UiState.Loading
        viewModelScope.launch {
            _signupState.value = runCatching { repository.signup(name, email, password, role.value) }
                .fold({ UiState.Success(it) }, { UiState.Error(it.localizedMessage ?: "Signup failed.") })
        }
    }

    fun forgotPassword(email: String, onComplete: (String) -> Unit) {
        if (!Patterns.EMAIL_ADDRESS.matcher(email.trim()).matches()) {
            onComplete("Enter a valid email address.")
            return
        }
        viewModelScope.launch {
            val message = runCatching { repository.sendPasswordReset(email) }
                .fold({ "Password reset link sent." }, { it.localizedMessage ?: "Unable to send reset link." })
            onComplete(message)
        }
    }

    fun loadProfile() {
        viewModelScope.launch {
            _profile.value = repository.getUser()
        }
    }

    fun logout() = repository.logout()

    private fun validateCredentials(email: String, password: String): String? {
        return when {
            !Patterns.EMAIL_ADDRESS.matcher(email.trim()).matches() -> "Enter a valid email address."
            password.length < 6 -> "Password must contain at least 6 characters."
            else -> null
        }
    }
}
