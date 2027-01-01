package com.hiretrack.app

import com.hiretrack.app.data.local.JobApplication
import com.hiretrack.app.domain.ApplicationStatus
import com.hiretrack.app.domain.RemoteJob
import com.hiretrack.app.domain.insightsFor
import com.hiretrack.app.domain.matchedSkills
import com.hiretrack.app.domain.parseSkills
import org.junit.Assert.assertEquals
import org.junit.Test
import java.util.TimeZone

class AdvancedTest {
    @Test
    fun skillsAreMatchedAsWholeWords() {
        val job = RemoteJob("a", "JavaScript and C++ Developer", "", "", "", true, listOf("Kotlin"), "<p>REST API</p>")
        val skills = parseSkills("Java, C, C++, kotlin, REST API, Kotlin")
        assertEquals(listOf("C++", "kotlin", "REST API"), matchedSkills(job, skills))
    }

    @Test
    fun insightsCountWeeksAndFunnel() {
        val monday = 1_799_020_800_000L // 4 January 2027, UTC
        val week = 7 * 86_400_000L
        fun job(appliedAt: Long?, status: ApplicationStatus) =
            JobApplication(company = "A", role = "B", appliedAt = appliedAt, status = status)

        val result = insightsFor(
            listOf(
                job(monday, ApplicationStatus.OFFER),
                job(monday - week, ApplicationStatus.APPLIED),
                job(null, ApplicationStatus.SAVED)
            ),
            now = monday + 1_000,
            zone = TimeZone.getTimeZone("UTC")
        )

        assertEquals(listOf(0, 0, 0, 0, 0, 0, 1, 1), result.weekly)
        assertEquals(2, result.applied)
        assertEquals(50, result.interviewRate)
        assertEquals(100, result.offerRate)
    }
}
