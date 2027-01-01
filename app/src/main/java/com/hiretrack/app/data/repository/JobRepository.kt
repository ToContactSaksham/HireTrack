package com.hiretrack.app.data.repository

import com.hiretrack.app.data.remote.JobApi
import com.hiretrack.app.data.remote.JobCache
import com.hiretrack.app.domain.RemoteJob
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

data class JobPage(val jobs: List<RemoteJob>, val hasMore: Boolean, val offline: Boolean = false)

class JobRepository(private val api: JobApi, private val cache: JobCache) {
    /** Falls back to the cached copy only for the first page. */
    suspend fun fetchPage(page: Int): JobPage = try {
        val response = api.getJobs(page)
        val jobs = response.data.orEmpty().mapNotNull { it.toDomain() }
        if (page == 1) withContext(Dispatchers.IO) { cache.save(jobs) }
        JobPage(jobs, hasMore = response.links?.next != null)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        val cached = if (page == 1) withContext(Dispatchers.IO) { cache.load() } else null
        JobPage(cached ?: throw e, hasMore = false, offline = true)
    }
}
