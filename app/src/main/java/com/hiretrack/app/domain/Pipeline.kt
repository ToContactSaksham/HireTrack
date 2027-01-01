package com.hiretrack.app.domain

import com.hiretrack.app.data.local.JobApplication
import java.util.Calendar
import java.util.TimeZone

/** The stage that normally follows, or null when there is nowhere to advance. */
fun ApplicationStatus.next(): ApplicationStatus? = when (this) {
    ApplicationStatus.SAVED -> ApplicationStatus.APPLIED
    ApplicationStatus.APPLIED -> ApplicationStatus.INTERVIEW
    ApplicationStatus.INTERVIEW -> ApplicationStatus.OFFER
    ApplicationStatus.OFFER, ApplicationStatus.REJECTED -> null
}

fun JobApplication.withStatus(newStatus: ApplicationStatus, now: Long): JobApplication = copy(
    status = newStatus,
    appliedAt = if (newStatus == ApplicationStatus.SAVED) null else appliedAt ?: now,
    updatedAt = now
)

enum class SortOrder { RECENT, COMPANY, INTERVIEW }

/** Favourites always come first. */
fun List<JobApplication>.sortedFor(order: SortOrder): List<JobApplication> {
    val secondary: Comparator<JobApplication> = when (order) {
        SortOrder.RECENT -> compareByDescending { it.updatedAt }
        SortOrder.COMPANY -> compareBy { it.company.lowercase() }
        SortOrder.INTERVIEW -> compareBy { it.interviewAt ?: Long.MAX_VALUE }
    }
    return sortedWith(compareByDescending<JobApplication> { it.favorite }.then(secondary))
}

fun List<JobApplication>.nextInterview(now: Long): JobApplication? =
    filter { (it.interviewAt ?: 0L) > now }.minByOrNull { it.interviewAt ?: Long.MAX_VALUE }

fun startOfWeek(now: Long, zone: TimeZone = TimeZone.getDefault()): Long {
    val calendar = Calendar.getInstance(zone)
    calendar.timeInMillis = now
    val daysSinceMonday = (calendar.get(Calendar.DAY_OF_WEEK) + 5) % 7
    calendar.add(Calendar.DAY_OF_MONTH, -daysSinceMonday)
    calendar.set(Calendar.HOUR_OF_DAY, 0)
    calendar.set(Calendar.MINUTE, 0)
    calendar.set(Calendar.SECOND, 0)
    calendar.set(Calendar.MILLISECOND, 0)
    return calendar.timeInMillis
}

fun List<JobApplication>.appliedSince(time: Long): Int = count { (it.appliedAt ?: -1L) >= time }

/** The date picker reports midnight UTC, so read the day in UTC and apply the time locally. */
fun combineDateAndTime(
    dateUtcMillis: Long,
    hour: Int,
    minute: Int,
    zone: TimeZone = TimeZone.getDefault()
): Long {
    val date = Calendar.getInstance(TimeZone.getTimeZone("UTC"))
    date.timeInMillis = dateUtcMillis
    val local = Calendar.getInstance(zone)
    local.clear()
    local.set(date.get(Calendar.YEAR), date.get(Calendar.MONTH), date.get(Calendar.DAY_OF_MONTH), hour, minute)
    return local.timeInMillis
}

/** How long to wait before reminding (one hour ahead), or null if that moment has passed. */
fun reminderDelay(interviewAt: Long, now: Long): Long? =
    (interviewAt - 3_600_000L - now).takeIf { it > 0 }
