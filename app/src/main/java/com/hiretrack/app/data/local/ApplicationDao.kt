package com.hiretrack.app.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface ApplicationDao {
    @Query("SELECT * FROM applications ORDER BY updatedAt DESC")
    fun observeAll(): Flow<List<JobApplication>>

    @Query("SELECT * FROM applications WHERE id = :id")
    fun observeById(id: Long): Flow<JobApplication?>

    @Query("SELECT * FROM applications")
    suspend fun getAll(): List<JobApplication>

    @Query("SELECT * FROM applications WHERE id = :id")
    suspend fun getById(id: Long): JobApplication?

    /** Returns the new row id, or -1 if the record already exists. */
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(item: JobApplication): Long

    @Update
    suspend fun update(item: JobApplication)

    @Delete
    suspend fun delete(item: JobApplication)
}
