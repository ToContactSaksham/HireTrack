package com.hiretrack.app.ui

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.view.View
import android.widget.Toast
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.updatePadding
import androidx.fragment.app.Fragment
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.hiretrack.app.R
import com.hiretrack.app.domain.ApplicationStatus
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch
import java.text.DateFormat
import java.util.Date

/** Collects only while the Fragment's view is visible. */
fun <T> Fragment.collectWhenStarted(flow: Flow<T>, action: (T) -> Unit) {
    viewLifecycleOwner.lifecycleScope.launch {
        viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
            flow.collect { action(it) }
        }
    }
}

/** Keeps content clear of system bars and the keyboard (edge-to-edge is enforced on new Android). */
fun View.applySystemBarPadding() {
    ViewCompat.setOnApplyWindowInsetsListener(this) { view, insets ->
        val bars = insets.getInsets(
            WindowInsetsCompat.Type.systemBars() or
                WindowInsetsCompat.Type.displayCutout() or
                WindowInsetsCompat.Type.ime()
        )
        view.updatePadding(left = bars.left, top = bars.top, right = bars.right, bottom = bars.bottom)
        WindowInsetsCompat.CONSUMED
    }
}

fun Context.launchSafely(intent: Intent) {
    try {
        startActivity(intent)
    } catch (e: ActivityNotFoundException) {
        Toast.makeText(this, R.string.no_app_found, Toast.LENGTH_SHORT).show()
    }
}

val ApplicationStatus.colorRes: Int
    get() = when (this) {
        ApplicationStatus.SAVED -> R.color.status_saved
        ApplicationStatus.APPLIED -> R.color.status_applied
        ApplicationStatus.INTERVIEW -> R.color.status_interview
        ApplicationStatus.OFFER -> R.color.status_offer
        ApplicationStatus.REJECTED -> R.color.status_rejected
    }

fun formatDateTime(millis: Long): String =
    DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT).format(Date(millis))

val ApplicationStatus.labelRes: Int
    get() = when (this) {
        ApplicationStatus.SAVED -> R.string.status_saved
        ApplicationStatus.APPLIED -> R.string.status_applied
        ApplicationStatus.INTERVIEW -> R.string.status_interview
        ApplicationStatus.OFFER -> R.string.status_offer
        ApplicationStatus.REJECTED -> R.string.status_rejected
    }
