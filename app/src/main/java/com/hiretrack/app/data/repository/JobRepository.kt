package com.hiretrack.app.data.repository

import com.hiretrack.app.data.remote.JobApi
import com.hiretrack.app.domain.RemoteJob

class JobRepository(private val api: JobApi) {
    suspend fun fetchJobs(): List<RemoteJob> =
        api.getJobs().data.orEmpty().mapNotNull { it.toDomain() }
}
