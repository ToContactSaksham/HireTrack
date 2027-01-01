package com.hiretrack.app.ui.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hiretrack.app.data.repository.ApplicationRepository
import com.hiretrack.app.domain.Stats
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

class DashboardViewModel(repository: ApplicationRepository) : ViewModel() {
    val stats = repository.observeAll()
        .map { Stats.from(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), Stats())
}
