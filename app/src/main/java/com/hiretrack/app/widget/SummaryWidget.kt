package com.hiretrack.app.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import com.hiretrack.app.HireTrackApp
import com.hiretrack.app.R
import com.hiretrack.app.data.local.JobApplication
import com.hiretrack.app.domain.Stats
import com.hiretrack.app.domain.nextInterview
import com.hiretrack.app.ui.MainActivity
import com.hiretrack.app.ui.formatDateTime
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

/** Home screen widget showing totals and the next interview. */
class SummaryWidget : AppWidgetProvider() {
    override fun onUpdate(context: Context, manager: AppWidgetManager, ids: IntArray) {
        val app = context.applicationContext as HireTrackApp
        val pending = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                refresh(app, app.applications.getAll())
            } finally {
                pending.finish()
            }
        }
    }

    companion object {
        fun refresh(context: Context, items: List<JobApplication>) {
            val manager = AppWidgetManager.getInstance(context) ?: return
            val ids = manager.getAppWidgetIds(ComponentName(context, SummaryWidget::class.java))
            if (ids.isEmpty()) return

            val stats = Stats.from(items)
            val next = items.nextInterview(System.currentTimeMillis())
            val views = RemoteViews(context.packageName, R.layout.widget_summary)
            views.setTextViewText(
                R.id.widgetStats,
                context.getString(R.string.widget_stats, stats.total, stats.interview, stats.offer)
            )
            views.setTextViewText(
                R.id.widgetNext,
                next?.interviewAt?.let { "${next.company} · ${formatDateTime(it)}" }
                    ?: context.getString(R.string.widget_no_interview)
            )
            val open = PendingIntent.getActivity(
                context, 0, Intent(context, MainActivity::class.java),
                PendingIntent.FLAG_IMMUTABLE
            )
            views.setOnClickPendingIntent(R.id.widgetRoot, open)
            manager.updateAppWidget(ids, views)
        }
    }
}
