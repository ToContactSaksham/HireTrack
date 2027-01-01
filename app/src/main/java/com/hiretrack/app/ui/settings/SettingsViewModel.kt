package com.hiretrack.app.ui.settings

import androidx.lifecycle.ViewModel
import com.hiretrack.app.data.repository.ApplicationRepository
import com.hiretrack.app.domain.toCsv

class SettingsViewModel(private val repository: ApplicationRepository) : ViewModel() {
    suspend fun csv(): String = repository.getAll().toCsv()
}
