package com.hiretrack.app.ui.account

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hiretrack.app.data.cloud.CloudBackup
import com.hiretrack.app.data.repository.ApplicationRepository
import com.hiretrack.app.domain.planMerge
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AccountState(
    val configured: Boolean,
    val email: String?,
    val busy: Boolean = false,
    val message: Message? = null
)

sealed interface Message {
    data object BackupDone : Message
    data class Restored(val count: Int) : Message
    data object MissingFields : Message
    data class Failed(val reason: String?) : Message
}

class AccountViewModel(
    private val cloud: CloudBackup,
    private val repository: ApplicationRepository
) : ViewModel() {
    private val _state = MutableStateFlow(AccountState(cloud.isConfigured, cloud.email))
    val state = _state.asStateFlow()

    fun signIn(email: String, password: String) = authenticate(email, password) { e, p -> cloud.signIn(e, p) }

    fun register(email: String, password: String) = authenticate(email, password) { e, p -> cloud.register(e, p) }

    fun signOut() {
        cloud.signOut()
        _state.update { it.copy(email = null) }
    }

    fun backup() = launchBusy {
        cloud.upload(repository.getAll())
        Message.BackupDone
    }

    fun restore() = launchBusy {
        val plan = planMerge(repository.getAll(), cloud.download())
        plan.inserts.forEach { repository.add(it) }
        plan.updates.forEach { repository.update(it) }
        Message.Restored(plan.inserts.size + plan.updates.size)
    }

    fun messageShown() = _state.update { it.copy(message = null) }

    private fun authenticate(email: String, password: String, action: suspend (String, String) -> Unit) {
        if (email.isBlank() || password.isBlank()) {
            _state.update { it.copy(message = Message.MissingFields) }
            return
        }
        launchBusy {
            action(email.trim(), password)
            null
        }
    }

    private fun launchBusy(block: suspend () -> Message?) {
        if (_state.value.busy) return
        _state.update { it.copy(busy = true) }
        viewModelScope.launch {
            val message = try {
                block()
            } catch (e: TimeoutCancellationException) {
                Message.Failed(e.message)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Message.Failed(e.localizedMessage)
            }
            _state.update { it.copy(busy = false, email = cloud.email, message = message) }
        }
    }
}
