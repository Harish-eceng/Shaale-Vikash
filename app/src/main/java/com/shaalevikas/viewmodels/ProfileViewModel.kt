package com.shaalevikas.viewmodels

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.shaalevikas.models.AppUser
import com.shaalevikas.models.GalleryItem
import com.shaalevikas.models.NotificationItem
import com.shaalevikas.models.Supporter
import com.shaalevikas.repositories.AuthRepository
import com.shaalevikas.repositories.NeedsRepository
import com.shaalevikas.utils.DummyData
import kotlinx.coroutines.launch

class ProfileViewModel : ViewModel() {
    private val authRepository = AuthRepository()
    private val needsRepository = NeedsRepository()

    private val _user = MutableLiveData<AppUser?>()
    val user: LiveData<AppUser?> = _user

    private val _supporters = MutableLiveData<List<Supporter>>(DummyData.supporters)
    val supporters: LiveData<List<Supporter>> = _supporters

    private val _gallery = MutableLiveData<List<GalleryItem>>(DummyData.gallery)
    val gallery: LiveData<List<GalleryItem>> = _gallery

    private val _notifications = MutableLiveData<List<NotificationItem>>(DummyData.notifications)
    val notifications: LiveData<List<NotificationItem>> = _notifications

    fun loadProfileData() {
        viewModelScope.launch {
            _user.value = authRepository.getUser()
            _supporters.value = needsRepository.fetchSupporters()
            _gallery.value = needsRepository.fetchGallery()
            _notifications.value = needsRepository.fetchNotifications()
        }
    }

    fun logout() = authRepository.logout()
}
