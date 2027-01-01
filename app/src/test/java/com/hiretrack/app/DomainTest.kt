package com.hiretrack.app

import com.hiretrack.app.data.local.JobApplication
import com.hiretrack.app.domain.ApplicationStatus
import com.hiretrack.app.domain.FieldError
import com.hiretrack.app.domain.Stats
import com.hiretrack.app.domain.Validator
import com.hiretrack.app.domain.filterBy
import com.hiretrack.app.domain.planMerge
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

private fun app(
    company: String = "Acme",
    status: ApplicationStatus = ApplicationStatus.APPLIED,
    id: Long = 0,
    uid: String = company,
    updatedAt: Long = 0,
    slug: String? = null
) = JobApplication(
    id = id, uid = uid, company = company, role = "Android Developer",
    status = status, updatedAt = updatedAt, remoteSlug = slug
)

class DomainTest {
    @Test
    fun validatorRequiresCompanyAndRole() {
        val errors = Validator.validate(" ", "", "", "")
        assertEquals(FieldError.REQUIRED, errors.company)
        assertEquals(FieldError.REQUIRED, errors.role)
        assertNull(errors.email)
    }

    @Test
    fun validatorChecksEmailAndUrl() {
        val bad = Validator.validate("A", "B", "nope", "javascript:alert(1)")
        assertEquals(FieldError.INVALID_EMAIL, bad.email)
        assertEquals(FieldError.INVALID_URL, bad.url)
        assertTrue(Validator.validate("A", "B", "hr@acme.com", "https://acme.com/jobs").isValid)
    }

    @Test
    fun responseRateIgnoresJobsNotYetApplied() {
        val stats = Stats.from(
            listOf(
                app(status = ApplicationStatus.SAVED),
                app(status = ApplicationStatus.APPLIED),
                app(status = ApplicationStatus.INTERVIEW)
            )
        )
        assertEquals(3, stats.total)
        assertEquals(50, stats.responseRate)
    }

    @Test
    fun responseRateIsZeroWhenEmpty() {
        assertEquals(0, Stats.from(emptyList()).responseRate)
    }

    @Test
    fun filterMatchesQueryAndStatus() {
        val items = listOf(app("Acme"), app("Globex", ApplicationStatus.OFFER))
        assertEquals(listOf("Globex"), items.filterBy("glo", null).map { it.company })
        assertEquals(listOf("Globex"), items.filterBy("", ApplicationStatus.OFFER).map { it.company })
        assertTrue(items.filterBy("acme", ApplicationStatus.OFFER).isEmpty())
    }

    @Test
    fun restoreInsertsUnknownAndUpdatesOlderRecords() {
        val local = listOf(app("Acme", id = 7, updatedAt = 10))
        val cloud = listOf(app("Acme", updatedAt = 20), app("Globex", id = 7))
        val plan = planMerge(local, cloud)
        assertEquals(7L, plan.updates.single().id)
        assertEquals(0L, plan.inserts.single().id)
    }

    @Test
    fun restoreKeepsNewerLocalCopyAndSkipsDuplicateJobs() {
        val local = listOf(app("Acme", updatedAt = 30, slug = "job-1"))
        val cloud = listOf(app("Acme", updatedAt = 20), app("Acme", uid = "other", slug = "job-1"))
        val plan = planMerge(local, cloud)
        assertTrue(plan.inserts.isEmpty())
        assertTrue(plan.updates.isEmpty())
    }
}
