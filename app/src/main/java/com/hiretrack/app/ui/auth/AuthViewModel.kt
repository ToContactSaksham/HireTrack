package com.hiretrack.app.ui.auth

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hiretrack.app.R
import com.hiretrack.app.data.auth.AuthError
import com.hiretrack.app.data.auth.AuthFailure
import com.hiretrack.app.data.auth.AuthRepository
import com.hiretrack.app.domain.AuthErrors
import com.hiretrack.app.domain.validateAuth
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AuthState(
    val registering: Boolean = false,
    val errors: AuthErrors = AuthErrors(),
    val busy: Boolean = false,
    val message: Int? = null,
    val signedIn: Boolean = false
)

class AuthViewModel(
    private val auth: AuthRepository,
    private val handle: SavedStateHandle
) : ViewModel() {
    private val _state = MutableStateFlow(AuthState(registering = handle["registering"] ?: false))
    val state = _state.asStateFlow()

    fun toggleMode() {
        val registering = !_state.value.registering
        handle["registering"] = registering
        _state.value = AuthState(registering = registering)
    }

    fun submit(name: String, email: String, password: String, confirm: String) {
        val current = _state.value
        if (current.busy) return
        val errors = validateAuth(current.registering, name, email, password, confirm)
        _state.value = current.copy(errors = errors, message = null)
        if (!errors.isValid) return

        _state.update { it.copy(busy = true) }
        viewModelScope.launch {
            val failure = try {
                if (current.registering) auth.register(name, email, password) else auth.login(email, password)
                null
            } catch (e: CancellationException) {
                throw e
            } catch (e: AuthFailure) {
                when (e.error) {
                    AuthError.EMAIL_TAKEN -> R.string.auth_email_taken
                    AuthError.WRONG_CREDENTIALS -> R.string.auth_wrong
                    AuthError.UNKNOWN -> R.string.something_wrong
                }
            } catch (e: Exception) {
                R.string.something_wrong
            }
            _state.update { it.copy(busy = false, message = failure, signedIn = failure == null) }
        }
    }

    fun messageShown() = _state.update { it.copy(message = null) }
}
