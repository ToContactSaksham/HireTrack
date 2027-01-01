package com.hiretrack.app.ui.jobs

import android.os.Bundle
import android.view.View
import androidx.core.view.isVisible
import androidx.core.widget.doAfterTextChanged
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.snackbar.Snackbar
import com.hiretrack.app.R
import com.hiretrack.app.databinding.FragmentJobsBinding
import com.hiretrack.app.ui.AppViewModelFactory
import com.hiretrack.app.ui.collectWhenStarted

class JobsFragment : Fragment(R.layout.fragment_jobs) {
    private val viewModel: JobsViewModel by viewModels { AppViewModelFactory }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val binding = FragmentJobsBinding.bind(view)
        val adapter = JobAdapter(
            onOpen = { job ->
                viewModel.selected = job
                JobPreviewSheet().show(childFragmentManager, "job_preview")
            },
            onSave = viewModel::save
        )
        binding.list.adapter = adapter
        binding.search.doAfterTextChanged { viewModel.setQuery(it?.toString().orEmpty()) }
        binding.remoteChip.setOnCheckedChangeListener { _, checked -> viewModel.setRemoteOnly(checked) }
        binding.matchChip.setOnCheckedChangeListener { _, checked -> viewModel.setBestMatch(checked) }
        binding.list.addOnScrollListener(object : RecyclerView.OnScrollListener() {
            override fun onScrolled(recyclerView: RecyclerView, dx: Int, dy: Int) {
                val layout = recyclerView.layoutManager as LinearLayoutManager
                if (dy > 0 && layout.findLastVisibleItemPosition() >= adapter.itemCount - 5) {
                    viewModel.loadMore()
                }
            }
        })
        binding.retryButton.setOnClickListener { viewModel.refresh() }
        binding.swipeRefresh.setOnRefreshListener {
            binding.swipeRefresh.isRefreshing = false
            viewModel.refresh()
        }

        collectWhenStarted(viewModel.state) { state ->
            binding.progress.isVisible = state is JobsState.Loading
            binding.errorGroup.isVisible = state is JobsState.Error
            val success = state as? JobsState.Success
            binding.offlineBanner.isVisible = success?.offline == true
            val jobs = success?.jobs
            binding.emptyText.isVisible = jobs != null && jobs.isEmpty()
            adapter.submitList(jobs.orEmpty())
        }
        collectWhenStarted(viewModel.messages) { message ->
            Snackbar.make(binding.root, message, Snackbar.LENGTH_SHORT).show()
        }
    }
}
