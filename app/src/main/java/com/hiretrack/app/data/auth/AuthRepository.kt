package com.hiretrack.app.data.auth

import kotlinx.coroutines.flow.StateFlow

data class User(val id: String, val name: String, val email: String)

enum class AuthError { EMAIL_TAKEN, WRONG_CREDENTIALS, UNKNOWN }

class AuthFailure(val error: AuthError) : Exception(error.name)

interface AuthRepository {
    /** The signed-in user, or null. */
    val session: StateFlow<User?>
    suspend fun register(name: String, email: String, password: String)
    suspend fun login(email: String, password: String)
    fun logout()
}
