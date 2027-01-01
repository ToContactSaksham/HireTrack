package com.hiretrack.app.ui.detail

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.CalendarContract
import android.text.format.DateFormat
import android.view.View
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.google.android.material.datepicker.MaterialDatePicker
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.timepicker.MaterialTimePicker
import com.google.android.material.timepicker.TimeFormat
import com.hiretrack.app.R
import com.hiretrack.app.data.local.JobApplication
import com.hiretrack.app.databinding.FragmentDetailBinding
import com.hiretrack.app.domain.ApplicationStatus
import com.hiretrack.app.domain.Validator
import com.hiretrack.app.domain.next
import com.hiretrack.app.ui.AppViewModelFactory
import com.hiretrack.app.ui.collectWhenStarted
import com.hiretrack.app.ui.edit.EditApplicationActivity
import com.hiretrack.app.ui.formatDateTime
import com.hiretrack.app.ui.labelRes
import com.hiretrack.app.ui.launchSafely

class DetailFragment : Fragment(R.layout.fragment_detail) {
    private val viewModel: DetailViewModel by viewModels { AppViewModelFactory }

    // Reminders are optional, so a refusal needs no follow-up.
    private val notificationPermission =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { }

    // A ViewBinding must not outlive the Fragment's view.
    private var _binding: FragmentDetailBinding? = null
    private val binding get() = checkNotNull(_binding)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        _binding = FragmentDetailBinding.bind(view)
        reattachPickers()
        collectWhenStarted(viewModel.state) { state ->
            binding.content.isVisible = state is DetailState.Loaded
            when (state) {
                is DetailState.Loaded -> render(state.item)
                DetailState.Missing -> {
                    val nav = findNavController()
                    if (nav.currentDestination?.id == R.id.detailFragment) nav.popBackStack()
                }
                DetailState.Loading -> Unit
            }
        }
    }

    override fun onDestroyView() {
        _binding = null
        super.onDestroyView()
    }

    private fun renderStages(item: JobApplication) {
        val next = item.status.next()
        binding.stageProgress.setProgressCompat(
            if (item.status == ApplicationStatus.REJECTED) 0 else item.status.ordinal + 1, true
        )
        binding.advanceButton.isVisible = next != null
        binding.rejectButton.isVisible = item.status != ApplicationStatus.REJECTED
        if (next != null) {
            binding.advanceButton.text = getString(R.string.move_to, getString(next.labelRes))
        }
        binding.advanceButton.setOnClickListener {
            if (next == ApplicationStatus.OFFER) binding.confetti.burst()
            viewModel.advance()
        }
        binding.rejectButton.setOnClickListener { viewModel.reject() }
    }

    private fun pickDate() {
        val picker = MaterialDatePicker.Builder.datePicker()
            .setTitleText(R.string.schedule_interview)
            .build()
        listenForDate(picker)
        picker.show(childFragmentManager, TAG_DATE)
    }

    private fun listenForDate(picker: MaterialDatePicker<Long>) {
        picker.addOnPositiveButtonClickListener { date ->
            viewModel.pendingDate = date
            val format = if (DateFormat.is24HourFormat(requireContext())) TimeFormat.CLOCK_24H else TimeFormat.CLOCK_12H
            val time = MaterialTimePicker.Builder().setTimeFormat(format).setHour(10).setMinute(0).build()
            listenForTime(time)
            time.show(childFragmentManager, TAG_TIME)
        }
    }

    private fun listenForTime(picker: MaterialTimePicker) {
        picker.addOnPositiveButtonClickListener {
            viewModel.scheduleInterview(picker.hour, picker.minute)
            askForNotifications()
        }
    }

    /** Listeners are lost when the screen rotates, so attach them again. */
    @Suppress("UNCHECKED_CAST")
    private fun reattachPickers() {
        (childFragmentManager.findFragmentByTag(TAG_DATE) as? MaterialDatePicker<Long>)?.let(::listenForDate)
        (childFragmentManager.findFragmentByTag(TAG_TIME) as? MaterialTimePicker)?.let(::listenForTime)
    }

    private fun askForNotifications() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.POST_NOTIFICATIONS) !=
            PackageManager.PERMISSION_GRANTED
        ) {
            notificationPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    private fun addToCalendar(item: JobApplication) {
        val start = item.interviewAt ?: return
        val intent = Intent(Intent.ACTION_INSERT, CalendarContract.Events.CONTENT_URI)
            .putExtra(CalendarContract.EXTRA_EVENT_BEGIN_TIME, start)
            .putExtra(CalendarContract.EXTRA_EVENT_END_TIME, start + 3_600_000L)
            .putExtra(CalendarContract.Events.TITLE, getString(R.string.reminder_title, item.company))
            .putExtra(CalendarContract.Events.DESCRIPTION, item.role)
        requireContext().launchSafely(intent)
    }

    private fun render(item: JobApplication) {
        binding.role.text = item.role
        binding.company.text = item.company
        binding.status.setText(item.status.labelRes)
        renderStages(item)
        binding.interviewTime.text =
            item.interviewAt?.let(::formatDateTime) ?: getString(R.string.no_interview)
        binding.scheduleButton.setOnClickListener { pickDate() }
        binding.calendarButton.isVisible = item.interviewAt != null
        binding.clearInterviewButton.isVisible = item.interviewAt != null
        binding.calendarButton.setOnClickListener { addToCalendar(item) }
        binding.clearInterviewButton.setOnClickListener { viewModel.clearInterview() }
        binding.location.text = item.location
        binding.location.isVisible = item.location.isNotBlank()
        binding.notes.text = item.notes.ifBlank { getString(R.string.no_notes) }

        binding.openButton.isVisible = Validator.isWebUrl(item.jobUrl)
        binding.openButton.setOnClickListener {
            requireContext().launchSafely(Intent(Intent.ACTION_VIEW, Uri.parse(item.jobUrl)))
        }
        binding.emailButton.isVisible = item.recruiterEmail.isNotBlank()
        binding.emailButton.setOnClickListener {
            val intent = Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:"))
                .putExtra(Intent.EXTRA_EMAIL, arrayOf(item.recruiterEmail))
                .putExtra(Intent.EXTRA_SUBJECT, getString(R.string.email_subject, item.role))
            requireContext().launchSafely(intent)
        }
        binding.shareButton.setOnClickListener {
            val text = getString(R.string.share_text, item.role, item.company, item.jobUrl).trim()
            val send = Intent(Intent.ACTION_SEND)
                .setType("text/plain")
                .putExtra(Intent.EXTRA_TEXT, text)
            startActivity(Intent.createChooser(send, getString(R.string.share)))
        }
        binding.editButton.setOnClickListener {
            startActivity(EditApplicationActivity.intent(requireContext(), item.id))
        }
        binding.deleteButton.setOnClickListener {
            MaterialAlertDialogBuilder(requireContext())
                .setTitle(R.string.delete_confirm)
                .setNegativeButton(R.string.cancel, null)
                .setPositiveButton(R.string.delete) { _, _ -> viewModel.delete(item) }
                .show()
        }
    }

    private companion object {
        const val TAG_DATE = "interview_date"
        const val TAG_TIME = "interview_time"
    }
}
