package com.hiretrack.app.ui.account

import android.os.Bundle
import android.view.View
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import com.google.android.material.snackbar.Snackbar
import com.hiretrack.app.R
import com.hiretrack.app.databinding.FragmentAccountBinding
import com.hiretrack.app.ui.AppViewModelFactory
import com.hiretrack.app.ui.collectWhenStarted

class AccountFragment : Fragment(R.layout.fragment_account) {
    private val viewModel: AccountViewModel by viewModels { AppViewModelFactory }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val binding = FragmentAccountBinding.bind(view)
        fun email() = binding.email.text.toString()
        fun password() = binding.password.text.toString()

        binding.signInButton.setOnClickListener { viewModel.signIn(email(), password()) }
        binding.registerButton.setOnClickListener { viewModel.register(email(), password()) }
        binding.backupButton.setOnClickListener { viewModel.backup() }
        binding.restoreButton.setOnClickListener { viewModel.restore() }
        binding.signOutButton.setOnClickListener { viewModel.signOut() }

        collectWhenStarted(viewModel.state) { state ->
            val signedIn = state.email != null
            binding.notConfigured.isVisible = !state.configured
            binding.signInGroup.isVisible = state.configured && !signedIn
            binding.signedInGroup.isVisible = state.configured && signedIn
            binding.signedInAs.text = getString(R.string.signed_in_as, state.email.orEmpty())
            binding.progress.isVisible = state.busy
            listOf(
                binding.signInButton, binding.registerButton, binding.backupButton,
                binding.restoreButton, binding.signOutButton
            ).forEach { it.isEnabled = !state.busy }

            state.message?.let { message ->
                val text = when (message) {
                    Message.BackupDone -> getString(R.string.backup_done)
                    Message.MissingFields -> getString(R.string.error_credentials)
                    is Message.Restored -> getString(R.string.restore_done, message.count)
                    is Message.Failed -> message.reason ?: getString(R.string.something_wrong)
                }
                Snackbar.make(binding.root, text, Snackbar.LENGTH_LONG).show()
                viewModel.messageShown()
            }
        }
    }
}
