package com.hiretrack.app.reminder

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.work.CoroutineWorker
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import androidx.work.workDataOf
import com.hiretrack.app.HireTrackApp
import com.hiretrack.app.R
import com.hiretrack.app.data.local.JobApplication
import com.hiretrack.app.domain.reminderDelay
import com.hiretrack.app.ui.MainActivity
import java.util.concurrent.TimeUnit

private const val TAG = "interview_reminder"
private const val KEY_ID = "id"
private const val KEY_TIME = "time"
private const val CHANNEL = "interviews"

object ReminderScheduler {
    /**
     * Schedules one uniquely named job per interview. It never cancels everything, because
     * the app may have been started precisely to run a reminder that is due now.
     */
    fun sync(context: Context, items: List<JobApplication>) {
        val work = WorkManager.getInstance(context)
        val now = System.currentTimeMillis()
        items.forEach { item ->
            val name = "$TAG-${item.id}"
            val time = item.interviewAt
            if (time == null) {
                work.cancelUniqueWork(name)
                return@forEach
            }
            val delay = reminderDelay(time, now) ?: return@forEach
            work.enqueueUniqueWork(
                name,
                ExistingWorkPolicy.REPLACE,
                OneTimeWorkRequestBuilder<ReminderWorker>()
                    .setInitialDelay(delay, TimeUnit.MILLISECONDS)
                    .setInputData(workDataOf(KEY_ID to item.id, KEY_TIME to time))
                    .build()
            )
        }
    }
}

class ReminderWorker(context: Context, params: WorkerParameters) : CoroutineWorker(context, params) {
    override suspend fun doWork(): Result {
        val context = applicationContext
        val id = inputData.getLong(KEY_ID, 0)
        val item = (context as HireTrackApp).applications.get(id) ?: return Result.success()
        // The interview may have been moved or removed since this was scheduled.
        if (item.interviewAt != inputData.getLong(KEY_TIME, 0)) return Result.success()

        val allowed = Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) ==
            PackageManager.PERMISSION_GRANTED
        if (!allowed) return Result.success()

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL, context.getString(R.string.channel_interviews), NotificationManager.IMPORTANCE_HIGH
            )
            context.getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
        }
        val open = Intent(context, MainActivity::class.java)
            .putExtra(MainActivity.EXTRA_OPEN_ID, id)
            .addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
        val pending = PendingIntent.getActivity(
            context, id.toInt(), open,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val notification = NotificationCompat.Builder(context, CHANNEL)
            .setSmallIcon(R.drawable.ic_event)
            .setContentTitle(context.getString(R.string.reminder_title, item.company))
            .setContentText(context.getString(R.string.reminder_text, item.role))
            .setContentIntent(pending)
            .setAutoCancel(true)
            .build()
        NotificationManagerCompat.from(context).notify(id.toInt(), notification)
        return Result.success()
    }
}
