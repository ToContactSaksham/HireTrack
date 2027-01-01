package com.hiretrack.app.ui.applications

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.core.os.bundleOf
import androidx.core.view.isVisible
import androidx.core.widget.doAfterTextChanged
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.ItemTouchHelper
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.snackbar.Snackbar
import com.hiretrack.app.R
import com.hiretrack.app.databinding.FragmentApplicationsBinding
import com.hiretrack.app.domain.ApplicationStatus
import com.hiretrack.app.ui.AppViewModelFactory
import com.hiretrack.app.ui.collectWhenStarted
import com.hiretrack.app.ui.detail.DetailViewModel
import com.hiretrack.app.ui.edit.EditApplicationActivity

class ApplicationsFragment : Fragment(R.layout.fragment_applications) {
    private val viewModel: ApplicationsViewModel by viewModels { AppViewModelFactory }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val binding = FragmentApplicationsBinding.bind(view)
        val adapter = ApplicationAdapter { item ->
            findNavController().navigate(
                R.id.action_applications_to_detail,
                bundleOf(DetailViewModel.ARG_ID to item.id)
            )
        }
        binding.list.adapter = adapter

        binding.search.doAfterTextChanged { viewModel.setQuery(it?.toString().orEmpty()) }
        binding.statusChips.setOnCheckedStateChangeListener { _, checked ->
            viewModel.setStatus(
                when (checked.firstOrNull()) {
                    R.id.chipSaved -> ApplicationStatus.SAVED
                    R.id.chipApplied -> ApplicationStatus.APPLIED
                    R.id.chipInterview -> ApplicationStatus.INTERVIEW
                    R.id.chipOffer -> ApplicationStatus.OFFER
                    R.id.chipRejected -> ApplicationStatus.REJECTED
                    else -> null
                }
            )
        }
        binding.addButton.setOnClickListener {
            startActivity(Intent(requireContext(), EditApplicationActivity::class.java))
        }

        ItemTouchHelper(object : ItemTouchHelper.SimpleCallback(0, ItemTouchHelper.LEFT or ItemTouchHelper.RIGHT) {
            override fun onMove(
                recyclerView: RecyclerView,
                viewHolder: RecyclerView.ViewHolder,
                target: RecyclerView.ViewHolder
            ) = false

            override fun onSwiped(viewHolder: RecyclerView.ViewHolder, direction: Int) {
                val item = adapter.currentList.getOrNull(viewHolder.bindingAdapterPosition) ?: return
                viewModel.delete(item)
                Snackbar.make(binding.root, R.string.application_deleted, Snackbar.LENGTH_LONG)
                    .setAction(R.string.undo) { viewModel.restore(item) }
                    .show()
            }
        }).attachToRecyclerView(binding.list)

        collectWhenStarted(viewModel.items) { items ->
            adapter.submitList(items.orEmpty())
            binding.emptyText.isVisible = items != null && items.isEmpty()
        }
    }
}
