package com.hiretrack.app.domain

import com.hiretrack.app.data.local.JobApplication

data class Stats(
    val total: Int = 0,
    val saved: Int = 0,
    val applied: Int = 0,
    val interview: Int = 0,
    val offer: Int = 0,
    val rejected: Int = 0
) {
    /** Share of submitted applications that reached an interview, offer or rejection. */
    val responseRate: Int
        get() {
            val submitted = total - saved
            return if (submitted == 0) 0 else (interview + offer + rejected) * 100 / submitted
        }

    companion object {
        fun from(items: List<JobApplication>): Stats {
            val counts = items.groupingBy { it.status }.eachCount()
            fun count(status: ApplicationStatus) = counts[status] ?: 0
            return Stats(
                total = items.size,
                saved = count(ApplicationStatus.SAVED),
                applied = count(ApplicationStatus.APPLIED),
                interview = count(ApplicationStatus.INTERVIEW),
                offer = count(ApplicationStatus.OFFER),
                rejected = count(ApplicationStatus.REJECTED)
            )
        }
    }
}
