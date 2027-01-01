package com.hiretrack.app.ui.jobs

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hiretrack.app.R
import com.hiretrack.app.data.local.JobApplication
import com.hiretrack.app.data.repository.ApplicationRepository
import com.hiretrack.app.data.repository.JobRepository
import com.hiretrack.app.domain.RankedJob
import com.hiretrack.app.domain.Profile
import com.hiretrack.app.domain.RemoteJob
import com.hiretrack.app.domain.matchedSkills
import com.hiretrack.app.domain.search
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

sealed interface JobsState {
    data object Loading : JobsState
    data object Error : JobsState
    data class Success(val jobs: List<RankedJob>, val offline: Boolean) : JobsState
}

private data class Feed(
    val jobs: List<RemoteJob> = emptyList(),
    val page: Int = 0,
    val hasMore: Boolean = false,
    val offline: Boolean = false,
    val loading: Boolean = true
)

private data class Filter(val query: String = "", val remoteOnly: Boolean = false, val bestMatch: Boolean = false)

class JobsViewModel(
    private val jobs: JobRepository,
    private val applications: ApplicationRepository,
    private val profile: StateFlow<Profile>
) : ViewModel() {
    private val feed = MutableStateFlow(Feed())
    private val filter = MutableStateFlow(Filter())
    private var request: Job? = null

    // Matching is done once per feed or skill change, not on every keystroke.
    private val ranked = combine(feed, profile.map { it.skills }.distinctUntilChanged()) { feed, skills ->
        feed to feed.jobs.map { RankedJob(it, matchedSkills(it, skills)) }
    }.flowOn(Dispatchers.Default)

    val state = combine(ranked, filter) { (feed, all), filter ->
        if (feed.jobs.isEmpty() && feed.loading) {
            JobsState.Loading
        } else if (feed.page == 0) {
            JobsState.Error
        } else {
            val visible = all.map { it.job }.search(filter.query, filter.remoteOnly).map { it.slug }.toSet()
            val shown = all.filter { it.job.slug in visible }
            JobsState.Success(
                if (filter.bestMatch) shown.sortedByDescending { it.matched.size } else shown,
                feed.offline
            )
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), JobsState.Loading)

    private val _messages = Channel<Int>(Channel.BUFFERED)
    /** String resources for one-off notices. */
    val messages = _messages.receiveAsFlow()

    /** The job shown in the preview sheet. */
    var selected: RemoteJob? = null

    init {
        refresh()
    }

    fun refresh() {
        request?.cancel()
        feed.value = Feed()
        load(1)
    }

    fun loadMore() {
        val current = feed.value
        if (current.loading || !current.hasMore) return
        load(current.page + 1)
    }

    private fun load(page: Int) {
        feed.update { it.copy(loading = true) }
        request = viewModelScope.launch {
            try {
                val result = jobs.fetchPage(page)
                feed.update {
                    Feed(
                        jobs = (it.jobs + result.jobs).distinctBy(RemoteJob::slug),
                        page = page,
                        hasMore = result.hasMore,
                        offline = result.offline,
                        loading = false
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                feed.update { it.copy(loading = false) }
                if (page > 1) _messages.send(R.string.load_more_failed)
            }
        }
    }

    fun setQuery(value: String) = filter.update { it.copy(query = value) }

    fun setRemoteOnly(value: Boolean) = filter.update { it.copy(remoteOnly = value) }

    fun setBestMatch(value: Boolean) = filter.update { it.copy(bestMatch = value) }

    fun matchesFor(job: RemoteJob): List<String> = matchedSkills(job, profile.value.skills)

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
            _messages.send(if (added) R.string.job_saved else R.string.job_already_saved)
        }
    }
}
