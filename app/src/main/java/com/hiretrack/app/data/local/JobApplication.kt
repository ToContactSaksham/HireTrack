package com.hiretrack.app.data.local

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.hiretrack.app.domain.ApplicationStatus
import java.util.UUID

@Entity(
    tableName = "applications",
    indices = [Index(value = ["uid"], unique = true), Index(value = ["remoteSlug"], unique = true)]
)
data class JobApplication(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    /** Stable identifier across devices, used for cloud backup. */
    val uid: String = UUID.randomUUID().toString(),
    val company: String,
    val role: String,
    val location: String = "",
    val jobUrl: String = "",
    val recruiterEmail: String = "",
    val notes: String = "",
    val status: ApplicationStatus = ApplicationStatus.SAVED,
    val updatedAt: Long = System.currentTimeMillis(),
    /** Set when the record came from the job feed; prevents saving the same job twice. */
    val remoteSlug: String? = null,
    /** When the application was first submitted; drives the weekly goal. */
    val appliedAt: Long? = null,
    val interviewAt: Long? = null,
    @ColumnInfo(defaultValue = "0") val favorite: Boolean = false
)
