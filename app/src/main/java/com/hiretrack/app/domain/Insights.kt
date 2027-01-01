package com.hiretrack.app.domain

import com.hiretrack.app.data.local.JobApplication
import java.util.Calendar
import java.util.TimeZone

data class Insights(
    /** Applications sent per week, oldest first; the last entry is the current week. */
    val weekly: List<Int>,
    val applied: Int,
    val interviewed: Int,
    val offers: Int
) {
    val interviewRate: Int get() = if (applied == 0) 0 else interviewed * 100 / applied
    val offerRate: Int get() = if (interviewed == 0) 0 else offers * 100 / interviewed
}

fun insightsFor(
    items: List<JobApplication>,
    now: Long,
    zone: TimeZone = TimeZone.getDefault(),
    weeks: Int = 8
): Insights {
    val calendar = Calendar.getInstance(zone)
    calendar.timeInMillis = startOfWeek(now, zone)
    calendar.add(Calendar.WEEK_OF_YEAR, -(weeks - 1))
    val starts = List(weeks + 1) {
        calendar.timeInMillis.also { calendar.add(Calendar.WEEK_OF_YEAR, 1) }
    }
    val weekly = List(weeks) { week ->
        items.count { item -> item.appliedAt?.let { it >= starts[week] && it < starts[week + 1] } == true }
    }
    val sent = items.filter { it.appliedAt != null }
    val interviewed = sent.filter {
        it.interviewAt != null || it.status == ApplicationStatus.INTERVIEW || it.status == ApplicationStatus.OFFER
    }
    return Insights(
        weekly = weekly,
        applied = sent.size,
        interviewed = interviewed.size,
        offers = interviewed.count { it.status == ApplicationStatus.OFFER }
    )
}
