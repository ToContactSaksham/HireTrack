package com.hiretrack.app.ui.applications

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hiretrack.app.data.local.JobApplication
import com.hiretrack.app.data.repository.ApplicationRepository
import com.hiretrack.app.domain.ApplicationStatus
import com.hiretrack.app.domain.filterBy
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class ApplicationsViewModel(
    private val repository: ApplicationRepository,
    private val state: SavedStateHandle
) : ViewModel() {
    private val query = state.getStateFlow(KEY_QUERY, "")
    private val status = state.getStateFlow<String?>(KEY_STATUS, null)

    /** null means "still loading", which is different from an empty list. */
    val items = combine(repository.observeAll(), query, status) { all, q, s ->
        all.filterBy(q, s?.let(ApplicationStatus::valueOf))
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null as List<JobApplication>?)

    fun setQuery(value: String) {
        state[KEY_QUERY] = value
    }

    fun setStatus(value: ApplicationStatus?) {
        state[KEY_STATUS] = value?.name
    }

    fun delete(item: JobApplication) {
        viewModelScope.launch { repository.delete(item) }
    }

    fun restore(item: JobApplication) {
        viewModelScope.launch { repository.add(item) }
    }

    private companion object {
        const val KEY_QUERY = "query"
        const val KEY_STATUS = "status"
    }
}
