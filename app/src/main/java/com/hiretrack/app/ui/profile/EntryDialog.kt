package com.hiretrack.app.ui.profile

import android.app.Dialog
import android.os.Bundle
import androidx.appcompat.app.AlertDialog
import androidx.core.os.bundleOf
import androidx.fragment.app.DialogFragment
import androidx.fragment.app.viewModels
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.hiretrack.app.R
import com.hiretrack.app.databinding.DialogEntryBinding
import com.hiretrack.app.domain.Entry
import com.hiretrack.app.ui.AppViewModelFactory

/** Adds or edits one experience or education entry. */
class EntryDialog : DialogFragment() {
    private val viewModel: ProfileViewModel by viewModels({ requireParentFragment() }) { AppViewModelFactory }

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        val section = Section.valueOf(requireArguments().getString(ARG_SECTION)!!)
        val index = requireArguments().getInt(ARG_INDEX)
        val binding = DialogEntryBinding.inflate(requireActivity().layoutInflater)
        val education = section == Section.EDUCATION
        binding.titleLayout.setHint(if (education) R.string.degree else R.string.role)
        binding.organizationLayout.setHint(if (education) R.string.institute else R.string.company)
        viewModel.entry(section, index)?.let {
            binding.title.setText(it.title)
            binding.organization.setText(it.organization)
            binding.period.setText(it.period)
            binding.description.setText(it.description)
        }

        val dialog = MaterialAlertDialogBuilder(requireContext())
            .setTitle(if (education) R.string.education else R.string.experience)
            .setView(binding.root)
            .setNegativeButton(R.string.cancel, null)
            .setPositiveButton(R.string.save, null)
            .create()
        // Set the click listener after showing, so an invalid form keeps the dialog open.
        dialog.setOnShowListener {
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener {
                val title = binding.title.text.toString().trim()
                if (title.isEmpty()) {
                    binding.titleLayout.error = getString(R.string.error_required)
                } else {
                    viewModel.saveEntry(
                        section, index,
                        Entry(
                            title,
                            binding.organization.text.toString().trim(),
                            binding.period.text.toString().trim(),
                            binding.description.text.toString().trim()
                        )
                    )
                    dismiss()
                }
            }
        }
        return dialog
    }

    companion object {
        private const val ARG_SECTION = "section"
        private const val ARG_INDEX = "index"

        fun create(section: Section, index: Int) = EntryDialog().apply {
            arguments = bundleOf(ARG_SECTION to section.name, ARG_INDEX to index)
        }
    }
}
