package com.hiretrack.app.ui.detail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hiretrack.app.data.local.JobApplication
import com.hiretrack.app.data.repository.ApplicationRepository
import com.hiretrack.app.domain.ApplicationStatus
import com.hiretrack.app.domain.combineDateAndTime
import com.hiretrack.app.domain.next
import com.hiretrack.app.domain.withStatus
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
    private val handle: SavedStateHandle
) : ViewModel() {
    private val id: Long = handle[ARG_ID] ?: 0L

    val state = repository.observe(id)
        .map { item -> if (item == null) DetailState.Missing else DetailState.Loaded(item) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), DetailState.Loading)

    /** The day picked, held while the time picker is open. */
    var pendingDate: Long?
        get() = handle[KEY_DATE]
        set(value) {
            handle[KEY_DATE] = value
        }

    fun advance() = change { item ->
        val next = item.status.next() ?: return@change item
        item.withStatus(next, System.currentTimeMillis())
    }

    fun reject() = change { it.withStatus(ApplicationStatus.REJECTED, System.currentTimeMillis()) }

    fun scheduleInterview(hour: Int, minute: Int) {
        val date = pendingDate ?: return
        val time = combineDateAndTime(date, hour, minute)
        change {
            it.withStatus(ApplicationStatus.INTERVIEW, System.currentTimeMillis()).copy(interviewAt = time)
        }
    }

    fun clearInterview() = change { it.copy(interviewAt = null, updatedAt = System.currentTimeMillis()) }

    fun delete(item: JobApplication) {
        viewModelScope.launch { repository.delete(item) }
    }

    private fun change(transform: (JobApplication) -> JobApplication) {
        viewModelScope.launch {
            val item = repository.get(id) ?: return@launch
            repository.update(transform(item))
        }
    }

    companion object {
        const val ARG_ID = "applicationId"
        private const val KEY_DATE = "pendingDate"
    }
}
