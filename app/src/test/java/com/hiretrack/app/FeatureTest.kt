package com.hiretrack.app

import com.hiretrack.app.data.local.JobApplication
import com.hiretrack.app.domain.ANDROID_FLASHCARDS
import com.hiretrack.app.domain.ApplicationStatus
import com.hiretrack.app.domain.SortOrder
import com.hiretrack.app.domain.appliedSince
import com.hiretrack.app.domain.cardAt
import com.hiretrack.app.domain.combineDateAndTime
import com.hiretrack.app.domain.next
import com.hiretrack.app.domain.nextInterview
import com.hiretrack.app.domain.reminderDelay
import com.hiretrack.app.domain.sortedFor
import com.hiretrack.app.domain.startOfWeek
import com.hiretrack.app.domain.toCsv
import com.hiretrack.app.domain.withStatus
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.TimeZone

private val UTC = TimeZone.getTimeZone("UTC")
private const val DAY = 86_400_000L

/** Monday 4 January 2027, 00:00 UTC. */
private const val MONDAY = 1_799_020_800_000L

private fun job(company: String) = JobApplication(company = company, role = "Developer", updatedAt = 0)

class FeatureTest {
    @Test
    fun pipelineStopsAtOfferAndRejected() {
        assertEquals(ApplicationStatus.APPLIED, ApplicationStatus.SAVED.next())
        assertNull(ApplicationStatus.OFFER.next())
        assertNull(ApplicationStatus.REJECTED.next())
    }

    @Test
    fun appliedDateIsSetOnceAndClearedWhenBackToSaved() {
        val applied = job("A").withStatus(ApplicationStatus.APPLIED, 100)
        assertEquals(100L, applied.withStatus(ApplicationStatus.INTERVIEW, 200).appliedAt)
        assertNull(applied.withStatus(ApplicationStatus.SAVED, 300).appliedAt)
    }

    @Test
    fun favouritesSortFirst() {
        val items = listOf(job("beta"), job("Alpha"), job("zeta").copy(favorite = true))
        assertEquals(listOf("zeta", "Alpha", "beta"), items.sortedFor(SortOrder.COMPANY).map { it.company })
    }

    @Test
    fun nextInterviewIsTheSoonestFutureOne() {
        val items = listOf(
            job("past").copy(interviewAt = 5),
            job("later").copy(interviewAt = 30),
            job("soon").copy(interviewAt = 20)
        )
        assertEquals("soon", items.nextInterview(10)?.company)
    }

    @Test
    fun weekStartsOnMonday() {
        assertEquals(MONDAY, startOfWeek(MONDAY + 6 * DAY + 5_000, UTC))
        assertEquals(MONDAY, startOfWeek(MONDAY, UTC))
        assertEquals(1, listOf(job("A").copy(appliedAt = MONDAY), job("B").copy(appliedAt = MONDAY - 1)).appliedSince(MONDAY))
    }

    @Test
    fun pickedDayKeepsItsDateWestOfUtc() {
        val zone = TimeZone.getTimeZone("GMT-05:00")
        assertEquals(MONDAY + 15 * 3_600_000L, combineDateAndTime(MONDAY, 10, 0, zone))
    }

    @Test
    fun reminderIsOneHourAheadAndNeverInThePast() {
        assertEquals(DAY - 3_600_000L, reminderDelay(DAY, 0))
        assertNull(reminderDelay(1_000, 0))
    }

    @Test
    fun csvEscapesQuotesAndFormulas() {
        val csv = listOf(job("=HYPERLINK(1)").copy(notes = "say \"hi\"")).toCsv()
        assertTrue(csv.contains("\"'=HYPERLINK(1)\""))
        assertTrue(csv.contains("\"say \"\"hi\"\"\""))
    }

    @Test
    fun learnedCardsAreSkipped() {
        assertEquals(2, cardAt(ANDROID_FLASHCARDS, setOf(1), 0)?.id)
        assertNull(cardAt(ANDROID_FLASHCARDS, ANDROID_FLASHCARDS.map { it.id }.toSet(), 3))
    }
}
