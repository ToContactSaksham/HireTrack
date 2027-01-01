package com.hiretrack.app.ui.jobs

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hiretrack.app.data.local.JobApplication
import com.hiretrack.app.data.repository.ApplicationRepository
import com.hiretrack.app.data.repository.JobRepository
import com.hiretrack.app.domain.RemoteJob
import com.hiretrack.app.domain.search
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface JobsState {
    data object Loading : JobsState
    data object Error : JobsState
    data class Success(val jobs: List<RemoteJob>) : JobsState
}

class JobsViewModel(
    private val jobs: JobRepository,
    private val applications: ApplicationRepository
) : ViewModel() {
    private val result = MutableStateFlow<JobsState>(JobsState.Loading)
    private val query = MutableStateFlow("")
    private val remoteOnly = MutableStateFlow(false)

    val state = combine(result, query, remoteOnly) { result, q, remote ->
        if (result is JobsState.Success) JobsState.Success(result.jobs.search(q, remote)) else result
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), JobsState.Loading)

    /** One-off messages: true if the job was saved, false if it was already saved. */
    private val _saved = Channel<Boolean>(Channel.BUFFERED)
    val saved = _saved.receiveAsFlow()

    init {
        refresh()
    }

    fun refresh() {
        result.value = JobsState.Loading
        viewModelScope.launch {
            result.value = try {
                JobsState.Success(jobs.fetchJobs())
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                JobsState.Error
            }
        }
    }

    fun setQuery(value: String) {
        query.value = value
    }

    fun setRemoteOnly(value: Boolean) {
        remoteOnly.value = value
    }

    fun save(job: RemoteJob) {
        viewModelScope.launch {
            val added = applications.add(
                JobApplication(
                    company = job.company,
                    role = job.title,
                    location = job.location,
                    jobUrl = job.url,
                    remoteSlug = job.slug
                )
            )
            _saved.send(added)
        }
    }
}
