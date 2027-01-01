package com.hiretrack.app.ui.insights

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hiretrack.app.data.repository.ApplicationRepository
import com.hiretrack.app.domain.insightsFor
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

class InsightsViewModel(repository: ApplicationRepository) : ViewModel() {
    val insights = repository.observeAll()
        .map { insightsFor(it, System.currentTimeMillis()) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)
}
