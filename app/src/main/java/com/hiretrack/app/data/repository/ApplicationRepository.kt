package com.hiretrack.app.data.repository

import com.hiretrack.app.data.local.ApplicationDao
import com.hiretrack.app.data.local.JobApplication
import kotlinx.coroutines.flow.Flow

/** An interface so ViewModels can be unit tested with an in-memory fake. */
interface ApplicationRepository {
    fun observeAll(): Flow<List<JobApplication>>
    fun observe(id: Long): Flow<JobApplication?>
    suspend fun getAll(): List<JobApplication>
    suspend fun get(id: Long): JobApplication?
    suspend fun add(item: JobApplication): Boolean
    suspend fun update(item: JobApplication)
    suspend fun delete(item: JobApplication)
}

class RoomApplicationRepository(private val dao: ApplicationDao) : ApplicationRepository {
    override fun observeAll() = dao.observeAll()
    override fun observe(id: Long) = dao.observeById(id)
    override suspend fun getAll() = dao.getAll()
    override suspend fun get(id: Long) = dao.getById(id)
    override suspend fun add(item: JobApplication) = dao.insert(item) != -1L
    override suspend fun update(item: JobApplication) = dao.update(item)
    override suspend fun delete(item: JobApplication) = dao.delete(item)
}
