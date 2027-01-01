package com.hiretrack.app

import com.hiretrack.app.data.remote.JobApi
import com.hiretrack.app.data.remote.JobCache
import com.hiretrack.app.data.repository.JobRepository
import kotlinx.coroutines.runBlocking
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File

class JobApiTest {
    private val server = MockWebServer()

    @get:Rule
    val folder = TemporaryFolder()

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
        val jobs = repository().fetchPage(1).jobs

        assertEquals("Acme", jobs.single().company)
        assertEquals(listOf("Kotlin"), jobs.single().tags)
        assertEquals("/api/job-board-api?page=1", server.takeRequest().path)
    }

    @Test
    fun servesTheCachedPageWhenTheServerFails() = runBlocking {
        server.enqueue(MockResponse().setBody("""{"data":[{"slug":"a","title":"Developer"}]}"""))
        server.enqueue(MockResponse().setResponseCode(500))
        val repository = repository()
        repository.fetchPage(1)

        val page = repository.fetchPage(1)

        assertTrue(page.offline)
        assertEquals("a", page.jobs.single().slug)
    }

    private fun repository() = JobRepository(
        JobApi.create(server.url("/").toString()),
        JobCache(File(folder.root, "jobs.json"))
    )
}
