package com.hiretrack.app.data.cloud

import android.content.Context
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Source
import com.hiretrack.app.data.local.JobApplication
import com.hiretrack.app.domain.ApplicationStatus
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withTimeout

/** Firebase email/password sign-in plus a manual Firestore backup. */
class CloudBackup(context: Context) {
    val isConfigured: Boolean = FirebaseApp.getApps(context).isNotEmpty()

    private val auth by lazy { FirebaseAuth.getInstance() }
    private val db by lazy { FirebaseFirestore.getInstance() }

    val email: String? get() = if (isConfigured) auth.currentUser?.email else null

    suspend fun signIn(email: String, password: String) {
        auth.signInWithEmailAndPassword(email, password).await()
    }

    suspend fun register(email: String, password: String) {
        auth.createUserWithEmailAndPassword(email, password).await()
    }

    fun signOut() = auth.signOut()

    suspend fun upload(items: List<JobApplication>) = withTimeout(TIMEOUT_MS) {
        val collection = collection()
        // A Firestore batch accepts at most 500 writes.
        items.chunked(400).forEach { chunk ->
            val batch = db.batch()
            chunk.forEach { batch.set(collection.document(it.uid), it.toMap()) }
            batch.commit().await()
        }
    }

    suspend fun download(): List<JobApplication> = withTimeout(TIMEOUT_MS) {
        collection().get(Source.SERVER).await().documents.mapNotNull { it.toApplication() }
    }

    private fun collection() = db.collection("users")
        .document(checkNotNull(auth.currentUser) { "Not signed in" }.uid)
        .collection("applications")

    private fun JobApplication.toMap() = mapOf(
        "company" to company,
        "role" to role,
        "location" to location,
        "jobUrl" to jobUrl,
        "recruiterEmail" to recruiterEmail,
        "notes" to notes,
        "status" to status.name,
        "updatedAt" to updatedAt,
        "remoteSlug" to remoteSlug,
        "appliedAt" to appliedAt,
        "interviewAt" to interviewAt,
        "favorite" to favorite
    )

    private fun DocumentSnapshot.toApplication(): JobApplication? {
        return JobApplication(
            uid = id,
            company = getString("company") ?: return null,
            role = getString("role") ?: return null,
            location = getString("location").orEmpty(),
            jobUrl = getString("jobUrl").orEmpty(),
            recruiterEmail = getString("recruiterEmail").orEmpty(),
            notes = getString("notes").orEmpty(),
            status = ApplicationStatus.entries.firstOrNull { it.name == getString("status") }
                ?: ApplicationStatus.SAVED,
            updatedAt = getLong("updatedAt") ?: 0L,
            remoteSlug = getString("remoteSlug"),
            appliedAt = getLong("appliedAt"),
            interviewAt = getLong("interviewAt"),
            favorite = getBoolean("favorite") ?: false
        )
    }

    private companion object {
        const val TIMEOUT_MS = 20_000L
    }
}
