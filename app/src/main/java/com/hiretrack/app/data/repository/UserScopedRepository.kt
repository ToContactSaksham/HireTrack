package com.hiretrack.app.data.repository

import com.hiretrack.app.data.auth.User
import com.hiretrack.app.data.local.JobApplication
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf

/** Routes every call to the signed-in user's own database. */
@OptIn(ExperimentalCoroutinesApi::class)
class UserScopedRepository(
    private val session: StateFlow<User?>,
    private val open: (userId: String) -> ApplicationRepository
) : ApplicationRepository {
    private val opened = mutableMapOf<String, ApplicationRepository>()

    @Synchronized
    private fun repositoryFor(userId: String) = opened.getOrPut(userId) { open(userId) }

    private fun current() = session.value?.let { repositoryFor(it.id) }

    override fun observeAll(): Flow<List<JobApplication>> = session.flatMapLatest { user ->
        if (user == null) flowOf(emptyList()) else repositoryFor(user.id).observeAll()
    }

    override fun observe(id: Long): Flow<JobApplication?> = session.flatMapLatest { user ->
        if (user == null) flowOf(null) else repositoryFor(user.id).observe(id)
    }

    override suspend fun getAll(): List<JobApplication> = current()?.getAll().orEmpty()

    override suspend fun get(id: Long): JobApplication? = current()?.get(id)

    override suspend fun add(item: JobApplication): Boolean = current()?.add(item) ?: false

    override suspend fun update(item: JobApplication) {
        current()?.update(item)
    }

    override suspend fun delete(item: JobApplication) {
        current()?.delete(item)
    }
}
