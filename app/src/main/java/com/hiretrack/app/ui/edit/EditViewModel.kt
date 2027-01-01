package com.hiretrack.app.ui.edit

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hiretrack.app.data.local.JobApplication
import com.hiretrack.app.data.repository.ApplicationRepository
import com.hiretrack.app.domain.ApplicationStatus
import com.hiretrack.app.domain.FormErrors
import com.hiretrack.app.domain.Validator
import com.hiretrack.app.domain.withStatus
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class Form(
    val company: String,
    val role: String,
    val location: String,
    val jobUrl: String,
    val recruiterEmail: String,
    val notes: String,
    val status: ApplicationStatus
)

data class EditState(
    val ready: Boolean = false,
    val original: JobApplication? = null,
    val errors: FormErrors = FormErrors(),
    val done: Boolean = false
)

class EditViewModel(
    private val repository: ApplicationRepository,
    handle: SavedStateHandle
) : ViewModel() {
    private val id: Long = handle[EditApplicationActivity.EXTRA_ID] ?: 0L
    val isNew = id == 0L

    private val _state = MutableStateFlow(EditState(ready = isNew))
    val state = _state.asStateFlow()
    private var saving = false

    init {
        if (!isNew) {
            viewModelScope.launch {
                val item = repository.get(id)
                _state.value = EditState(ready = item != null, original = item, done = item == null)
            }
        }
    }

    fun save(form: Form) {
        if (!_state.value.ready || saving) return
        val errors = Validator.validate(form.company, form.role, form.recruiterEmail, form.jobUrl)
        _state.value = _state.value.copy(errors = errors)
        if (!errors.isValid) return

        saving = true
        val base = _state.value.original ?: JobApplication(company = "", role = "")
        val item = base.copy(
            company = form.company.trim(),
            role = form.role.trim(),
            location = form.location.trim(),
            jobUrl = form.jobUrl.trim(),
            recruiterEmail = form.recruiterEmail.trim(),
            notes = form.notes.trim(),
        ).withStatus(form.status, System.currentTimeMillis())
        viewModelScope.launch {
            if (isNew) repository.add(item) else repository.update(item)
            _state.value = _state.value.copy(done = true)
        }
    }
}
