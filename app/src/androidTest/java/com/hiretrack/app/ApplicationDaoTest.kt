package com.hiretrack.app

import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.hiretrack.app.data.local.AppDatabase
import com.hiretrack.app.data.local.JobApplication
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ApplicationDaoTest {
    private lateinit var db: AppDatabase

    @Before
    fun setUp() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java).build()
    }

    @After
    fun tearDown() = db.close()

    @Test
    fun createReadUpdateDelete() = runBlocking {
        val dao = db.applicationDao()
        val id = dao.insert(JobApplication(company = "Acme", role = "Developer"))
        val saved = dao.observeAll().first().single()
        assertEquals(id, saved.id)

        dao.update(saved.copy(role = "Senior Developer"))
        assertEquals("Senior Developer", dao.getById(id)?.role)

        dao.delete(saved)
        assertTrue(dao.getAll().isEmpty())
    }

    @Test
    fun sameFeedJobIsSavedOnlyOnce() = runBlocking {
        val dao = db.applicationDao()
        dao.insert(JobApplication(company = "Acme", role = "Dev", remoteSlug = "x"))
        val second = dao.insert(JobApplication(company = "Acme", role = "Dev", remoteSlug = "x"))
        assertEquals(-1L, second)
    }
}
