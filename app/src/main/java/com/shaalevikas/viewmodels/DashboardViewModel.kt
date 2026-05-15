package com.shaalevikas.viewmodels

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.google.firebase.firestore.ListenerRegistration
import com.shaalevikas.models.DashboardStats
import com.shaalevikas.models.Need
import com.shaalevikas.repositories.NeedsRepository
import com.shaalevikas.utils.DummyData

class DashboardViewModel : ViewModel() {
    private val repository = NeedsRepository()
    private var listener: ListenerRegistration? = null

    private val _stats = MutableLiveData<DashboardStats>()
    val stats: LiveData<DashboardStats> = _stats

    private val _recentNeeds = MutableLiveData<List<Need>>()
    val recentNeeds: LiveData<List<Need>> = _recentNeeds

    fun observeDashboard() {
        if (listener != null) return
        listener = repository.listenNeeds(
            onResult = { needs ->
                val safeNeeds = needs.ifEmpty { DummyData.needs }
                val completed = safeNeeds.count { it.status == Need.STATUS_COMPLETED || it.progress >= 100 }
                _stats.value = DashboardStats(
                    totalNeeds = safeNeeds.size,
                    completedProjects = completed,
                    activeProjects = safeNeeds.size - completed,
                    averageProgress = if (safeNeeds.isEmpty()) 0 else safeNeeds.map { it.pledgedPercentage }.average().toInt()
                )
                _recentNeeds.value = safeNeeds.sortedByDescending { it.createdAt }.take(3)
            },
            onError = {
                val needs = DummyData.needs
                _stats.value = DashboardStats(
                    totalNeeds = needs.size,
                    completedProjects = 0,
                    activeProjects = needs.size,
                    averageProgress = needs.map { it.pledgedPercentage }.average().toInt()
                )
                _recentNeeds.value = needs.take(3)
            }
        )
    }

    override fun onCleared() {
        listener?.remove()
        super.onCleared()
    }
}
