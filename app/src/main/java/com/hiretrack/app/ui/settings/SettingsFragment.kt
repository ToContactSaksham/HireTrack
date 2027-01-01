package com.hiretrack.app.ui.settings

import android.os.Bundle
import android.view.View
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatDelegate
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.google.android.material.snackbar.Snackbar
import com.hiretrack.app.HireTrackApp
import com.hiretrack.app.R
import com.hiretrack.app.databinding.FragmentSettingsBinding
import com.hiretrack.app.ui.AppViewModelFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.IOException

class SettingsFragment : Fragment(R.layout.fragment_settings) {
    private val viewModel: SettingsViewModel by viewModels { AppViewModelFactory }

    // The system file picker grants access to one file, so no storage permission is needed.
    private val createFile =
        registerForActivityResult(ActivityResultContracts.CreateDocument("text/csv")) { uri ->
            if (uri == null) return@registerForActivityResult
            val resolver = requireContext().contentResolver
            lifecycleScope.launch {
                val message = try {
                    val csv = viewModel.csv()
                    withContext(Dispatchers.IO) {
                        val stream = resolver.openOutputStream(uri) ?: throw IOException()
                        stream.use { it.write(csv.toByteArray()) }
                    }
                    R.string.export_done
                } catch (e: IOException) {
                    R.string.something_wrong
                }
                view?.let { Snackbar.make(it, message, Snackbar.LENGTH_SHORT).show() }
            }
        }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val binding = FragmentSettingsBinding.bind(view)
        val prefs = (requireActivity().application as HireTrackApp).prefs
        binding.themeGroup.check(
            when (prefs.themeMode) {
                AppCompatDelegate.MODE_NIGHT_NO -> R.id.themeLight
                AppCompatDelegate.MODE_NIGHT_YES -> R.id.themeDark
                else -> R.id.themeSystem
            }
        )
        binding.themeGroup.addOnButtonCheckedListener { _, checkedId, isChecked ->
            if (isChecked) {
                prefs.themeMode = when (checkedId) {
                    R.id.themeLight -> AppCompatDelegate.MODE_NIGHT_NO
                    R.id.themeDark -> AppCompatDelegate.MODE_NIGHT_YES
                    else -> AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM
                }
            }
        }
        binding.exportButton.setOnClickListener { createFile.launch("hiretrack.csv") }
        binding.cloudButton.setOnClickListener {
            findNavController().navigate(R.id.action_settings_to_account)
        }
    }
}
