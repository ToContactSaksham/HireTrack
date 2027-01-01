package com.hiretrack.app.ui.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hiretrack.app.data.Prefs
import com.hiretrack.app.data.local.JobApplication
import com.hiretrack.app.data.repository.ApplicationRepository
import com.hiretrack.app.domain.Stats
import com.hiretrack.app.domain.appliedSince
import com.hiretrack.app.domain.nextInterview
import com.hiretrack.app.domain.startOfWeek
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

data class DashboardState(
    val stats: Stats = Stats(),
    val appliedThisWeek: Int = 0,
    val weeklyGoal: Int = 5,
    val nextInterview: JobApplication? = null
)

class DashboardViewModel(
    repository: ApplicationRepository,
    private val prefs: Prefs
) : ViewModel() {
    val state = combine(repository.observeAll(), prefs.weeklyGoal) { items, goal ->
        val now = System.currentTimeMillis()
        DashboardState(
            stats = Stats.from(items),
            appliedThisWeek = items.appliedSince(startOfWeek(now)),
            weeklyGoal = goal,
            nextInterview = items.nextInterview(now)
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), DashboardState())

    fun setWeeklyGoal(value: Int) = prefs.setWeeklyGoal(value)
}
