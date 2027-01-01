package com.hiretrack.app.data.auth

import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import java.security.MessageDigest
import java.security.SecureRandom
import java.util.UUID
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

interface KeyValueStore {
    fun get(key: String): String?
    fun put(key: String, value: String?)
}

/**
 * Accounts kept on this device only, used when Firebase is not set up.
 * Passwords are never stored; only a salted PBKDF2 hash is.
 */
class LocalAuthRepository(
    private val store: KeyValueStore,
    private val dispatcher: CoroutineDispatcher = Dispatchers.Default
) : AuthRepository {
    private val _session = MutableStateFlow(store.get(KEY_SESSION)?.let { read(it)?.user })
    override val session = _session.asStateFlow()

    override suspend fun register(name: String, email: String, password: String) {
        val key = normalize(email)
        if (read(key) != null) throw AuthFailure(AuthError.EMAIL_TAKEN)
        val salt = ByteArray(16).also { SecureRandom().nextBytes(it) }.toHex()
        val hash = withContext(dispatcher) { hash(password, salt) }
        // The name goes last because it may contain the separator.
        store.put("account:$key", listOf(UUID.randomUUID().toString(), salt, hash, name.trim()).joinToString("|"))
        signIn(key)
    }

    override suspend fun login(email: String, password: String) {
        val key = normalize(email)
        val account = read(key) ?: throw AuthFailure(AuthError.WRONG_CREDENTIALS)
        val hash = withContext(dispatcher) { hash(password, account.salt) }
        if (!MessageDigest.isEqual(hash.toByteArray(), account.hash.toByteArray())) {
            throw AuthFailure(AuthError.WRONG_CREDENTIALS)
        }
        signIn(key)
    }

    override fun logout() {
        store.put(KEY_SESSION, null)
        _session.value = null
    }

    private fun signIn(key: String) {
        store.put(KEY_SESSION, key)
        _session.value = read(key)?.user
    }

    private class Account(val user: User, val salt: String, val hash: String)

    private fun read(email: String): Account? {
        val parts = store.get("account:$email")?.split("|", limit = 4) ?: return null
        if (parts.size != 4) return null
        return Account(User(parts[0], parts[3], email), parts[1], parts[2])
    }

    private fun normalize(email: String) = email.trim().lowercase()

    private fun hash(password: String, salt: String): String {
        val spec = PBEKeySpec(password.toCharArray(), salt.toByteArray(), 210_000, 256)
        // SHA-1 variant because the SHA-256 one needs Android 8, and this app supports Android 7.
        return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA1").generateSecret(spec).encoded.toHex()
    }

    private fun ByteArray.toHex() = joinToString("") { "%02x".format(it) }

    private companion object {
        const val KEY_SESSION = "session"
    }
}
