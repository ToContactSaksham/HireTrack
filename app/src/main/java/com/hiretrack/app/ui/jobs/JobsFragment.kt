package com.hiretrack.app.ui.jobs

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.View
import androidx.core.view.isVisible
import androidx.core.widget.doAfterTextChanged
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import com.google.android.material.snackbar.Snackbar
import com.hiretrack.app.R
import com.hiretrack.app.databinding.FragmentJobsBinding
import com.hiretrack.app.domain.Validator
import com.hiretrack.app.ui.AppViewModelFactory
import com.hiretrack.app.ui.collectWhenStarted
import com.hiretrack.app.ui.launchSafely

class JobsFragment : Fragment(R.layout.fragment_jobs) {
    private val viewModel: JobsViewModel by viewModels { AppViewModelFactory }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val binding = FragmentJobsBinding.bind(view)
        val adapter = JobAdapter(
            onOpen = { job ->
                // The URL comes from the network, so only open web links.
                if (Validator.isWebUrl(job.url)) {
                    requireContext().launchSafely(Intent(Intent.ACTION_VIEW, Uri.parse(job.url)))
                }
            },
            onSave = viewModel::save
        )
        binding.list.adapter = adapter
        binding.search.doAfterTextChanged { viewModel.setQuery(it?.toString().orEmpty()) }
        binding.remoteChip.setOnCheckedChangeListener { _, checked -> viewModel.setRemoteOnly(checked) }
        binding.retryButton.setOnClickListener { viewModel.refresh() }

        collectWhenStarted(viewModel.state) { state ->
            binding.progress.isVisible = state is JobsState.Loading
            binding.errorGroup.isVisible = state is JobsState.Error
            val jobs = (state as? JobsState.Success)?.jobs
            binding.emptyText.isVisible = jobs != null && jobs.isEmpty()
            adapter.submitList(jobs.orEmpty())
        }
        collectWhenStarted(viewModel.saved) { added ->
            val message = if (added) R.string.job_saved else R.string.job_already_saved
            Snackbar.make(binding.root, message, Snackbar.LENGTH_SHORT).show()
        }
    }
}
