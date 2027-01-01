package com.hiretrack.app.data.profile

import com.google.gson.Gson
import com.hiretrack.app.domain.Profile
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.io.File

/** One folder per user holding profile.json, the resume and the intro video. */
class ProfileRepository(private val root: File) {
    private val gson = Gson()
    private val states = mutableMapOf<String, MutableStateFlow<Profile>>()

    fun observe(userId: String): StateFlow<Profile> = state(userId).asStateFlow()

    fun folder(userId: String): File = File(root, userId).apply { mkdirs() }

    fun file(userId: String, name: String): File = File(folder(userId), name)

    @Synchronized
    fun update(userId: String, transform: (Profile) -> Profile) {
        val state = state(userId)
        val next = transform(state.value)
        // Write to a temporary file first so a crash cannot leave a half-written profile.
        val temp = file(userId, "profile.tmp")
        temp.writeText(gson.toJson(next))
        check(temp.renameTo(file(userId, "profile.json"))) { "Could not save profile" }
        state.value = next
    }

    @Synchronized
    private fun state(userId: String) = states.getOrPut(userId) { MutableStateFlow(load(userId)) }

    private fun load(userId: String): Profile = runCatching {
        gson.fromJson(file(userId, "profile.json").readText(), Profile::class.java)
    }.getOrNull() ?: Profile()
}
