package com.hiretrack.app.ui.detail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hiretrack.app.data.local.JobApplication
import com.hiretrack.app.data.repository.ApplicationRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface DetailState {
    data object Loading : DetailState
    data object Missing : DetailState
    data class Loaded(val item: JobApplication) : DetailState
}

class DetailViewModel(
    private val repository: ApplicationRepository,
    handle: SavedStateHandle
) : ViewModel() {
    private val id: Long = handle[ARG_ID] ?: 0L

    val state = repository.observe(id)
        .map { item -> if (item == null) DetailState.Missing else DetailState.Loaded(item) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), DetailState.Loading)

    fun delete(item: JobApplication) {
        viewModelScope.launch { repository.delete(item) }
    }

    companion object {
        const val ARG_ID = "applicationId"
    }
}
