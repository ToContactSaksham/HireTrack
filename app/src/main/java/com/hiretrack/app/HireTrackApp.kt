package com.hiretrack.app

import android.app.Application
import androidx.appcompat.app.AppCompatDelegate
import com.hiretrack.app.data.Prefs
import com.hiretrack.app.reminder.ReminderScheduler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.distinctUntilChangedBy
import kotlinx.coroutines.launch
import com.hiretrack.app.data.auth.AuthRepository
import com.hiretrack.app.data.auth.FirebaseAuthRepository
import com.hiretrack.app.data.auth.LocalAuthRepository
import com.hiretrack.app.data.auth.PreferencesStore
import com.hiretrack.app.data.cloud.CloudBackup
import com.hiretrack.app.data.profile.MediaImporter
import com.hiretrack.app.data.profile.ProfileRepository
import com.hiretrack.app.data.repository.UserScopedRepository
import com.hiretrack.app.data.local.AppDatabase
import com.hiretrack.app.data.remote.JobApi
import com.hiretrack.app.data.remote.JobCache
import com.hiretrack.app.widget.SummaryWidget
import java.io.File
import com.hiretrack.app.data.repository.ApplicationRepository
import com.hiretrack.app.data.repository.JobRepository
import com.hiretrack.app.data.repository.RoomApplicationRepository

/** Holds app-wide dependencies (simple manual dependency injection). */
class HireTrackApp : Application() {
    val auth: AuthRepository by lazy {
        if (cloud.isConfigured) FirebaseAuthRepository() else LocalAuthRepository(PreferencesStore(this))
    }
    val profiles by lazy { ProfileRepository(File(filesDir, "users")) }
    val media by lazy { MediaImporter(this) }
    val applications: ApplicationRepository by lazy {
        UserScopedRepository(auth.session) { userId ->
            val database = AppDatabase.create(this, prefs.databaseNameFor(userId))
            RoomApplicationRepository(database.applicationDao())
        }
    }
    val jobs by lazy { JobRepository(JobApi.create(debug = BuildConfig.DEBUG), JobCache(File(cacheDir, "jobs.json"))) }
    val cloud by lazy { CloudBackup(this) }
    val prefs by lazy { Prefs(this) }
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    override fun onCreate() {
        super.onCreate()
        if (BuildConfig.DEBUG) registerActivityLifecycleCallbacks(LifecycleLogger)
        AppCompatDelegate.setDefaultNightMode(prefs.themeMode)
        scope.launch {
            applications.observeAll()
                .distinctUntilChangedBy { list -> list.mapNotNull { a -> a.interviewAt?.let { a.id to it } }.toSet() }
                .collect { ReminderScheduler.sync(this@HireTrackApp, it) }
        }
        scope.launch {
            applications.observeAll().collect { SummaryWidget.refresh(this@HireTrackApp, it) }
        }
    }
}
