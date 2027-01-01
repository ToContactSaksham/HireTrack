package com.hiretrack.app.domain

import com.hiretrack.app.data.local.JobApplication

fun List<JobApplication>.filterBy(query: String, status: ApplicationStatus?): List<JobApplication> {
    val q = query.trim()
    return filter { item ->
        (status == null || item.status == status) &&
            (q.isEmpty() || item.company.contains(q, true) || item.role.contains(q, true))
    }
}

fun List<RemoteJob>.search(query: String, remoteOnly: Boolean): List<RemoteJob> {
    val q = query.trim()
    return filter { job ->
        (!remoteOnly || job.remote) &&
            (q.isEmpty() || job.title.contains(q, true) || job.company.contains(q, true) ||
                job.tags.any { it.contains(q, true) })
    }
}
