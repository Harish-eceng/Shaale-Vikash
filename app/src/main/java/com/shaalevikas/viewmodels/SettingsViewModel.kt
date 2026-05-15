package com.shaalevikas.viewmodels

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.shaalevikas.repositories.SettingsRepository

class SettingsViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = SettingsRepository(application)

    private val _darkMode = MutableLiveData(repository.isDarkMode())
    val darkMode: LiveData<Boolean> = _darkMode

    private val _notifications = MutableLiveData(repository.notificationsEnabled())
    val notifications: LiveData<Boolean> = _notifications

    fun setDarkMode(enabled: Boolean) {
        repository.setDarkMode(enabled)
        _darkMode.value = enabled
    }

    fun setNotifications(enabled: Boolean) {
        repository.setNotifications(enabled)
        _notifications.value = enabled
    }
}
