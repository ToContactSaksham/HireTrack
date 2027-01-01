package com.hiretrack.app.ui.jobs

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.text.HtmlCompat
import androidx.core.view.isVisible
import androidx.fragment.app.viewModels
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.google.android.material.chip.Chip
import com.hiretrack.app.R
import com.hiretrack.app.databinding.SheetJobBinding
import com.hiretrack.app.domain.Validator
import com.hiretrack.app.ui.AppViewModelFactory
import com.hiretrack.app.ui.launchSafely

/** Shares the parent screen's ViewModel, so Save behaves exactly like the list button. */
class JobPreviewSheet : BottomSheetDialogFragment() {
    private val viewModel: JobsViewModel by viewModels({ requireParentFragment() }) { AppViewModelFactory }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View =
        SheetJobBinding.inflate(inflater, container, false).root

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        // Nothing to show if the app process was restarted.
        val job = viewModel.selected ?: return dismiss()
        val binding = SheetJobBinding.bind(view)
        binding.title.text = job.title
        binding.company.text = listOf(job.company, job.location).filter { it.isNotBlank() }.joinToString(" · ")
        val matched = viewModel.matchesFor(job)
        binding.match.isVisible = matched.isNotEmpty()
        binding.match.text = getString(R.string.your_matches, matched.joinToString(", "))
        job.tags.forEach { tag ->
            binding.tags.addView(Chip(requireContext()).apply { text = tag })
        }
        binding.description.text =
            HtmlCompat.fromHtml(job.description, HtmlCompat.FROM_HTML_MODE_COMPACT).toString().trim()
        binding.openButton.isVisible = Validator.isWebUrl(job.url)
        binding.openButton.setOnClickListener {
            requireContext().launchSafely(Intent(Intent.ACTION_VIEW, Uri.parse(job.url)))
        }
        binding.saveButton.setOnClickListener {
            viewModel.save(job)
            dismiss()
        }
    }
}
