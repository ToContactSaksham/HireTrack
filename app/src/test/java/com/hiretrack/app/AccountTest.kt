package com.hiretrack.app

import com.hiretrack.app.data.auth.AuthError
import com.hiretrack.app.data.auth.AuthFailure
import com.hiretrack.app.data.auth.KeyValueStore
import com.hiretrack.app.data.auth.LocalAuthRepository
import com.hiretrack.app.domain.Entry
import com.hiretrack.app.domain.FieldError
import com.hiretrack.app.domain.Profile
import com.hiretrack.app.domain.asText
import com.hiretrack.app.domain.isAllowedVideoLength
import com.hiretrack.app.domain.validateAuth
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

private class MapStore : KeyValueStore {
    val values = mutableMapOf<String, String>()
    override fun get(key: String) = values[key]
    override fun put(key: String, value: String?) {
        if (value == null) values.remove(key) else values[key] = value
    }
}

class AccountTest {
    private fun failureOf(block: suspend () -> Unit): AuthError? = runBlocking {
        try {
            block()
            null
        } catch (e: AuthFailure) {
            e.error
        }
    }

    @Test
    fun registerLogoutAndLoginAgain() = runBlocking {
        val store = MapStore()
        val auth = LocalAuthRepository(store)
        auth.register("Asha | Rao", "Asha@Example.com", "secret123")
        val id = auth.session.value?.id
        assertTrue(store.values.values.none { it.contains("secret123") })

        auth.logout()
        assertNull(auth.session.value)
        auth.login("asha@example.com", "secret123")

        assertEquals(id, auth.session.value?.id)
        assertEquals("Asha | Rao", LocalAuthRepository(store).session.value?.name)
    }

    @Test
    fun rejectsWrongPasswordAndDuplicateEmail() {
        val auth = LocalAuthRepository(MapStore())
        runBlocking { auth.register("A", "a@b.com", "secret123") }
        auth.logout()
        assertEquals(AuthError.WRONG_CREDENTIALS, failureOf { auth.login("a@b.com", "wrong1234") })
        assertEquals(AuthError.EMAIL_TAKEN, failureOf { auth.register("B", "A@B.com", "secret123") })
        assertNull(auth.session.value)
    }

    @Test
    fun signUpRulesAreStricterThanLogin() {
        val signUp = validateAuth(true, "", "bad", "short", "other")
        assertEquals(FieldError.REQUIRED, signUp.name)
        assertEquals(FieldError.INVALID_EMAIL, signUp.email)
        assertEquals(FieldError.WEAK_PASSWORD, signUp.password)
        assertEquals(FieldError.MISMATCH, signUp.confirm)
        assertTrue(validateAuth(false, "", "a@b.com", "short", "").isValid)
    }

    @Test
    fun profileCompletenessVideoLimitAndSharing() {
        val profile = Profile(skills = listOf("Kotlin"), experience = listOf(Entry("Intern", "Acme")))
        assertEquals(28, profile.completeness)
        assertTrue(isAllowedVideoLength(120_000))
        assertTrue(!isAllowedVideoLength(125_000))
        assertTrue(!isAllowedVideoLength(0))
        assertTrue(profile.asText("Asha", "a@b.com").contains("Intern | Acme"))
    }
}
