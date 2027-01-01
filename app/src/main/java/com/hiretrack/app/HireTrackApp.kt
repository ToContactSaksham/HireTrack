package com.hiretrack.app

import android.app.Application
import com.hiretrack.app.data.cloud.CloudBackup
import com.hiretrack.app.data.local.AppDatabase
import com.hiretrack.app.data.remote.JobApi
import com.hiretrack.app.data.repository.ApplicationRepository
import com.hiretrack.app.data.repository.JobRepository
import com.hiretrack.app.data.repository.RoomApplicationRepository

/** Holds app-wide dependencies (simple manual dependency injection). */
class HireTrackApp : Application() {
    val applications: ApplicationRepository by lazy {
        RoomApplicationRepository(AppDatabase.create(this).applicationDao())
    }
    val jobs by lazy { JobRepository(JobApi.create(debug = BuildConfig.DEBUG)) }
    val cloud by lazy { CloudBackup(this) }

    override fun onCreate() {
        super.onCreate()
        if (BuildConfig.DEBUG) registerActivityLifecycleCallbacks(LifecycleLogger)
    }
}
