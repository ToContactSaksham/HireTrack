package com.hiretrack.app

import com.hiretrack.app.data.remote.JobApi
import com.hiretrack.app.data.repository.JobRepository
import kotlinx.coroutines.runBlocking
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

class JobApiTest {
    private val server = MockWebServer()

    @Before
    fun start() = server.start()

    @After
    fun stop() = server.shutdown()

    @Test
    fun parsesJsonAndSkipsIncompleteEntries() = runBlocking {
        server.enqueue(
            MockResponse().setBody(
                """{"data":[
                    {"slug":"a","title":"Android Developer","company_name":"Acme","remote":true,"tags":["Kotlin"]},
                    {"slug":"b","title":null}
                ]}"""
            )
        )
        val repository = JobRepository(JobApi.create(server.url("/").toString()))

        val jobs = repository.fetchJobs()

        assertEquals("Acme", jobs.single().company)
        assertEquals(listOf("Kotlin"), jobs.single().tags)
        assertEquals("/api/job-board-api", server.takeRequest().path)
    }
}
