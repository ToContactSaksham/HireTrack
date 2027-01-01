package com.hiretrack.app

import android.content.Context
import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.hiretrack.app.data.local.AppDatabase
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class MigrationTest {
    @Test
    fun version1DataSurvivesUpgrade() = runBlocking {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val name = "migration-test.db"
        context.deleteDatabase(name)
        // The schema exactly as version 1 created it.
        context.openOrCreateDatabase(name, Context.MODE_PRIVATE, null).use { db ->
            db.execSQL(
                "CREATE TABLE applications (id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                    "uid TEXT NOT NULL, company TEXT NOT NULL, role TEXT NOT NULL, location TEXT NOT NULL, " +
                    "jobUrl TEXT NOT NULL, recruiterEmail TEXT NOT NULL, notes TEXT NOT NULL, " +
                    "status TEXT NOT NULL, updatedAt INTEGER NOT NULL, remoteSlug TEXT)"
            )
            db.execSQL("CREATE UNIQUE INDEX index_applications_uid ON applications (uid)")
            db.execSQL("CREATE UNIQUE INDEX index_applications_remoteSlug ON applications (remoteSlug)")
            db.execSQL("INSERT INTO applications VALUES (1,'u','Acme','Dev','','','','','APPLIED',1,NULL)")
            db.version = 1
        }

        val room = Room.databaseBuilder(context, AppDatabase::class.java, name)
            .addMigrations(AppDatabase.MIGRATION_1_2)
            .build()
        val item = room.applicationDao().getAll().single()
        assertEquals("Acme", item.company)
        assertNull(item.interviewAt)
        assertEquals(false, item.favorite)
        room.close()
        context.deleteDatabase(name)
        Unit
    }
}
