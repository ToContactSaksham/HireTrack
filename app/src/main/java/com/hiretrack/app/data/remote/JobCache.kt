package com.hiretrack.app.data.remote

import com.google.gson.Gson
import com.hiretrack.app.domain.RemoteJob
import java.io.File

/** Keeps the last successful first page so the feed still works offline. */
class JobCache(private val file: File) {
    private val gson = Gson()

    fun save(jobs: List<RemoteJob>) {
        runCatching { file.writeText(gson.toJson(jobs)) }
    }

    fun load(): List<RemoteJob>? = runCatching {
        gson.fromJson(file.readText(), Array<RemoteJob>::class.java).toList()
    }.getOrNull()
}
