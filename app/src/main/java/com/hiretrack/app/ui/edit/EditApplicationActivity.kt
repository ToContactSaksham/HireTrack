package com.hiretrack.app.ui.edit

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.google.android.material.textfield.TextInputLayout
import com.hiretrack.app.R
import com.hiretrack.app.data.local.JobApplication
import com.hiretrack.app.databinding.ActivityEditApplicationBinding
import com.hiretrack.app.domain.ApplicationStatus
import com.hiretrack.app.domain.FieldError
import com.hiretrack.app.ui.AppViewModelFactory
import com.hiretrack.app.ui.applySystemBarPadding
import kotlinx.coroutines.launch

/** Creates a new application, or edits one when started with [intent]. */
class EditApplicationActivity : AppCompatActivity() {
    private val viewModel: EditViewModel by viewModels { AppViewModelFactory }
    private lateinit var binding: ActivityEditApplicationBinding
    private var populated = false

    private val statusChips = mapOf(
        ApplicationStatus.SAVED to R.id.chipSaved,
        ApplicationStatus.APPLIED to R.id.chipApplied,
        ApplicationStatus.INTERVIEW to R.id.chipInterview,
        ApplicationStatus.OFFER to R.id.chipOffer,
        ApplicationStatus.REJECTED to R.id.chipRejected
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        binding = ActivityEditApplicationBinding.inflate(layoutInflater)
        setContentView(binding.root)
        binding.root.applySystemBarPadding()
        populated = savedInstanceState?.getBoolean(KEY_POPULATED) ?: false

        binding.toolbar.setTitle(if (viewModel.isNew) R.string.add_application else R.string.edit_application)
        binding.toolbar.setNavigationOnClickListener { finish() }
        binding.saveButton.setOnClickListener { viewModel.save(readForm()) }

        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.state.collect { render(it) }
            }
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putBoolean(KEY_POPULATED, populated)
    }

    private fun render(state: EditState) {
        if (state.done) {
            finish()
            return
        }
        binding.saveButton.isEnabled = state.ready
        // Fill the form once only, so rotating the screen keeps the user's edits.
        val original = state.original
        if (original != null && !populated) {
            populate(original)
            populated = true
        }
        binding.companyLayout.show(state.errors.company)
        binding.roleLayout.show(state.errors.role)
        binding.emailLayout.show(state.errors.email)
        binding.urlLayout.show(state.errors.url)
    }

    private fun populate(item: JobApplication) {
        binding.company.setText(item.company)
        binding.role.setText(item.role)
        binding.location.setText(item.location)
        binding.url.setText(item.jobUrl)
        binding.email.setText(item.recruiterEmail)
        binding.notes.setText(item.notes)
        binding.statusChips.check(statusChips.getValue(item.status))
    }

    private fun readForm() = Form(
        company = binding.company.text.toString(),
        role = binding.role.text.toString(),
        location = binding.location.text.toString(),
        jobUrl = binding.url.text.toString(),
        recruiterEmail = binding.email.text.toString(),
        notes = binding.notes.text.toString(),
        status = statusChips.entries.firstOrNull { it.value == binding.statusChips.checkedChipId }?.key
            ?: ApplicationStatus.SAVED
    )

    private fun TextInputLayout.show(fieldError: FieldError?) {
        error = fieldError?.let {
            getString(
                when (it) {
                    FieldError.REQUIRED -> R.string.error_required
                    FieldError.INVALID_EMAIL -> R.string.error_email
                    FieldError.INVALID_URL -> R.string.error_url
                    FieldError.WEAK_PASSWORD, FieldError.MISMATCH -> R.string.something_wrong
                }
            )
        }
    }

    companion object {
        const val EXTRA_ID = "com.hiretrack.app.extra.APPLICATION_ID"
        private const val KEY_POPULATED = "populated"

        fun intent(context: Context, id: Long): Intent =
            Intent(context, EditApplicationActivity::class.java).putExtra(EXTRA_ID, id)
    }
}
