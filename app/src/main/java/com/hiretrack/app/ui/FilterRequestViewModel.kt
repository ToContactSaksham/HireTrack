package com.hiretrack.app.ui

import androidx.lifecycle.ViewModel
import com.hiretrack.app.domain.ApplicationStatus
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

/** Activity-scoped: lets the dashboard ask the list to show one status. */
class FilterRequestViewModel : ViewModel() {
    private val _status = MutableStateFlow<ApplicationStatus?>(null)
    val status = _status.asStateFlow()

    fun request(value: ApplicationStatus) {
        _status.value = value
    }

    fun consumed() {
        _status.value = null
    }
}
