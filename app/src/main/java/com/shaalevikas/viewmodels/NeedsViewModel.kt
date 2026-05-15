package com.shaalevikas.viewmodels

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.firestore.ListenerRegistration
import com.shaalevikas.models.Need
import com.shaalevikas.models.Pledge
import com.shaalevikas.models.UiState
import com.shaalevikas.repositories.NeedsRepository
import com.shaalevikas.utils.DummyData
import kotlinx.coroutines.launch

class NeedsViewModel : ViewModel() {
    private val repository = NeedsRepository()
    private var needsListener: ListenerRegistration? = null
    private var allNeeds = emptyList<Need>()
    private var query = ""
    private var category = "All"
    private var sortByUrgency = true

    private val _needsState = MutableLiveData<UiState<List<Need>>>(UiState.Loading)
    val needsState: LiveData<UiState<List<Need>>> = _needsState

    private val _selectedNeed = MutableLiveData<UiState<Need>>(UiState.Idle)
    val selectedNeed: LiveData<UiState<Need>> = _selectedNeed

    private val _pledges = MutableLiveData<List<Pledge>>(DummyData.pledges)
    val pledges: LiveData<List<Pledge>> = _pledges

    private val _actionState = MutableLiveData<UiState<String>>(UiState.Idle)
    val actionState: LiveData<UiState<String>> = _actionState

    fun observeNeeds() {
        if (needsListener != null) return
        _needsState.value = UiState.Loading
        needsListener = repository.listenNeeds(
            onResult = {
                allNeeds = it
                applyFilters()
            },
            onError = { _actionState.value = UiState.Error(it) }
        )
    }

    fun refresh() {
        needsListener?.remove()
        needsListener = null
        observeNeeds()
    }

    fun setSearch(value: String) {
        query = value
        applyFilters()
    }

    fun setCategory(value: String) {
        category = value
        applyFilters()
    }

    fun setUrgencySort(enabled: Boolean) {
        sortByUrgency = enabled
        applyFilters()
    }

    fun loadNeed(id: String) {
        _selectedNeed.value = UiState.Loading
        viewModelScope.launch {
            _selectedNeed.value = runCatching { repository.fetchNeed(id) }
                .fold({ UiState.Success(it) }, { UiState.Error(it.localizedMessage ?: "Unable to load need.") })
            loadPledges(id)
        }
    }

    fun addNeed(need: Need) {
        _actionState.value = UiState.Loading
        viewModelScope.launch {
            _actionState.value = runCatching { repository.addNeed(need) }
                .fold({ UiState.Success("Need published successfully.") }, { UiState.Error(it.localizedMessage ?: "Unable to add need.") })
        }
    }

    fun updateNeed(need: Need) {
        _actionState.value = UiState.Loading
        viewModelScope.launch {
            _actionState.value = runCatching { repository.updateNeed(need) }
                .fold({ UiState.Success("Need updated.") }, { UiState.Error(it.localizedMessage ?: "Unable to update need.") })
        }
    }

    fun deleteNeed(id: String) {
        _actionState.value = UiState.Loading
        viewModelScope.launch {
            _actionState.value = runCatching { repository.deleteNeed(id) }
                .fold({ UiState.Success("Need deleted.") }, { UiState.Error(it.localizedMessage ?: "Unable to delete need.") })
        }
    }

    fun markCompleted(need: Need) {
        _actionState.value = UiState.Loading
        viewModelScope.launch {
            _actionState.value = runCatching { repository.markCompleted(need) }
                .fold({ UiState.Success("Project marked completed.") }, { UiState.Error(it.localizedMessage ?: "Unable to complete project.") })
        }
    }

    fun pledge(needId: String, name: String, supportType: String, amount: Double, quantity: Int) {
        if (name.trim().length < 2 || (amount <= 0.0 && quantity <= 0)) {
            _actionState.value = UiState.Error("Enter supporter name and a valid amount or quantity.")
            return
        }
        _actionState.value = UiState.Loading
        viewModelScope.launch {
            _actionState.value = runCatching { repository.pledge(needId, name.trim(), supportType, amount, quantity) }
                .fold({
                    loadNeed(needId)
                    UiState.Success("Thank you, $name. Your pledge has been recorded.")
                }, { UiState.Error(it.localizedMessage ?: "Unable to pledge right now.") })
            loadPledges(needId)
        }
    }

    private fun loadPledges(needId: String) {
        viewModelScope.launch {
            _pledges.value = repository.fetchPledges(needId)
        }
    }

    private fun applyFilters() {
        val filtered = allNeeds
            .filter { category == "All" || it.category == category }
            .filter { it.title.contains(query, ignoreCase = true) || it.description.contains(query, ignoreCase = true) }
            .let { list ->
                if (sortByUrgency) {
                    list.sortedWith(compareBy<Need> { it.status == Need.STATUS_COMPLETED }.thenBy { it.deadline })
                } else {
                    list.sortedByDescending { it.createdAt }
                }
            }
        _needsState.value = UiState.Success(filtered)
    }

    override fun onCleared() {
        needsListener?.remove()
        super.onCleared()
    }
}
