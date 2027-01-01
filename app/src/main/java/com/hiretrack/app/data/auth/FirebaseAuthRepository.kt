package com.hiretrack.app.data.auth

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.UserProfileChangeRequest
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.tasks.await

class FirebaseAuthRepository : AuthRepository {
    private val auth = FirebaseAuth.getInstance()
    private val _session = MutableStateFlow(auth.currentUser?.toUser())
    override val session = _session.asStateFlow()

    init {
        auth.addAuthStateListener { _session.value = it.currentUser?.toUser() }
    }

    override suspend fun register(name: String, email: String, password: String) = translate {
        val user = auth.createUserWithEmailAndPassword(email.trim(), password).await().user
        user?.updateProfile(UserProfileChangeRequest.Builder().setDisplayName(name.trim()).build())?.await()
        _session.value = auth.currentUser?.toUser()
    }

    override suspend fun login(email: String, password: String) = translate {
        auth.signInWithEmailAndPassword(email.trim(), password).await()
        _session.value = auth.currentUser?.toUser()
    }

    override fun logout() {
        auth.signOut()
        _session.value = null
    }

    private suspend fun translate(block: suspend () -> Unit) {
        try {
            block()
        } catch (e: FirebaseAuthUserCollisionException) {
            throw AuthFailure(AuthError.EMAIL_TAKEN)
        } catch (e: FirebaseAuthInvalidCredentialsException) {
            throw AuthFailure(AuthError.WRONG_CREDENTIALS)
        } catch (e: FirebaseAuthInvalidUserException) {
            throw AuthFailure(AuthError.WRONG_CREDENTIALS)
        }
    }

    private fun FirebaseUser.toUser() =
        User(uid, displayName?.takeIf { it.isNotBlank() } ?: email.orEmpty().substringBefore('@'), email.orEmpty())
}
