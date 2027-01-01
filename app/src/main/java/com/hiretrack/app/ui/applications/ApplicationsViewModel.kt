package com.hiretrack.app.ui.applications

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hiretrack.app.data.local.JobApplication
import com.hiretrack.app.data.repository.ApplicationRepository
import com.hiretrack.app.domain.ApplicationStatus
import com.hiretrack.app.domain.SortOrder
import com.hiretrack.app.domain.filterBy
import com.hiretrack.app.domain.sortedFor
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
    private val order = state.getStateFlow(KEY_ORDER, SortOrder.RECENT.name)
    val sortOrder: SortOrder get() = SortOrder.valueOf(order.value)

    val items = combine(repository.observeAll(), query, status, order) { all, q, s, o ->
        all.filterBy(q, s?.let(ApplicationStatus::valueOf)).sortedFor(SortOrder.valueOf(o))
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null as List<JobApplication>?)

    fun setQuery(value: String) {
        state[KEY_QUERY] = value
    }

    fun setStatus(value: ApplicationStatus?) {
        state[KEY_STATUS] = value?.name
    }

    fun setSortOrder(value: SortOrder) {
        state[KEY_ORDER] = value.name
    }

    fun toggleFavorite(item: JobApplication) {
        viewModelScope.launch {
            repository.update(item.copy(favorite = !item.favorite, updatedAt = System.currentTimeMillis()))
        }
    }

    fun delete(item: JobApplication) {
        viewModelScope.launch { repository.delete(item) }
    }

    fun restore(item: JobApplication) {
        viewModelScope.launch { repository.add(item) }
    }

    private companion object {
        const val KEY_ORDER = "order"
        const val KEY_QUERY = "query"
        const val KEY_STATUS = "status"
    }
}
