package com.hiretrack.app.ui

import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.hiretrack.app.HireTrackApp
import com.hiretrack.app.ui.account.AccountViewModel
import com.hiretrack.app.ui.applications.ApplicationsViewModel
import com.hiretrack.app.ui.auth.AuthViewModel
import com.hiretrack.app.ui.dashboard.DashboardViewModel
import com.hiretrack.app.ui.detail.DetailViewModel
import com.hiretrack.app.ui.edit.EditViewModel
import com.hiretrack.app.ui.insights.InsightsViewModel
import com.hiretrack.app.ui.jobs.JobsViewModel
import com.hiretrack.app.ui.prep.PrepViewModel
import com.hiretrack.app.ui.profile.ProfileViewModel
import com.hiretrack.app.ui.settings.SettingsViewModel

private val CreationExtras.app: HireTrackApp
    get() = this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as HireTrackApp

val AppViewModelFactory: ViewModelProvider.Factory = viewModelFactory {
    initializer { DashboardViewModel(app.applications, app.prefs) }
    initializer { PrepViewModel(app.prefs, createSavedStateHandle()) }
    initializer { SettingsViewModel(app.applications) }
    initializer { ApplicationsViewModel(app.applications, createSavedStateHandle()) }
    initializer { DetailViewModel(app.applications, createSavedStateHandle()) }
    initializer { EditViewModel(app.applications, createSavedStateHandle()) }
    initializer {
        val userId = app.auth.session.value?.id ?: "signed-out"
        JobsViewModel(app.jobs, app.applications, app.profiles.observe(userId))
    }
    initializer { AuthViewModel(app.auth, createSavedStateHandle()) }
    initializer { ProfileViewModel(app.auth, app.profiles, app.media) }
    initializer { InsightsViewModel(app.applications) }
    initializer { AccountViewModel(app.cloud, app.applications) }
}
