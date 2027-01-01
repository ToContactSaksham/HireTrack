package com.hiretrack.app.ui.detail

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.View
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.hiretrack.app.R
import com.hiretrack.app.data.local.JobApplication
import com.hiretrack.app.databinding.FragmentDetailBinding
import com.hiretrack.app.domain.Validator
import com.hiretrack.app.ui.AppViewModelFactory
import com.hiretrack.app.ui.collectWhenStarted
import com.hiretrack.app.ui.edit.EditApplicationActivity
import com.hiretrack.app.ui.labelRes
import com.hiretrack.app.ui.launchSafely

class DetailFragment : Fragment(R.layout.fragment_detail) {
    private val viewModel: DetailViewModel by viewModels { AppViewModelFactory }

    // A ViewBinding must not outlive the Fragment's view.
    private var _binding: FragmentDetailBinding? = null
    private val binding get() = checkNotNull(_binding)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        _binding = FragmentDetailBinding.bind(view)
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

    private fun render(item: JobApplication) {
        binding.role.text = item.role
        binding.company.text = item.company
        binding.status.setText(item.status.labelRes)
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
}
