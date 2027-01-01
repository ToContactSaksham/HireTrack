package com.hiretrack.app.ui.auth

import android.content.Intent
import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.isVisible
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.google.android.material.snackbar.Snackbar
import com.google.android.material.textfield.TextInputLayout
import com.hiretrack.app.R
import com.hiretrack.app.databinding.ActivityAuthBinding
import com.hiretrack.app.domain.FieldError
import com.hiretrack.app.ui.AppViewModelFactory
import com.hiretrack.app.ui.MainActivity
import com.hiretrack.app.ui.applySystemBarPadding
import kotlinx.coroutines.launch

/** Log in and create account, on one screen. */
class AuthActivity : AppCompatActivity() {
    private val viewModel: AuthViewModel by viewModels { AppViewModelFactory }
    private lateinit var binding: ActivityAuthBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        binding = ActivityAuthBinding.inflate(layoutInflater)
        setContentView(binding.root)
        binding.root.applySystemBarPadding()

        binding.submitButton.setOnClickListener {
            viewModel.submit(
                binding.name.text.toString(),
                binding.email.text.toString(),
                binding.password.text.toString(),
                binding.confirm.text.toString()
            )
        }
        binding.switchButton.setOnClickListener { viewModel.toggleMode() }

        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.state.collect { render(it) }
            }
        }
    }

    private fun render(state: AuthState) {
        if (state.signedIn) {
            startActivity(Intent(this, MainActivity::class.java))
            finish()
            return
        }
        binding.title.setText(if (state.registering) R.string.create_account_title else R.string.welcome_back)
        binding.nameLayout.isVisible = state.registering
        binding.confirmLayout.isVisible = state.registering
        binding.submitButton.setText(if (state.registering) R.string.register else R.string.sign_in)
        binding.switchButton.setText(if (state.registering) R.string.have_account else R.string.no_account)
        binding.submitButton.isEnabled = !state.busy
        binding.switchButton.isEnabled = !state.busy
        binding.progress.isVisible = state.busy

        binding.nameLayout.show(state.errors.name)
        binding.emailLayout.show(state.errors.email)
        binding.passwordLayout.show(state.errors.password)
        binding.confirmLayout.show(state.errors.confirm)

        state.message?.let {
            Snackbar.make(binding.root, it, Snackbar.LENGTH_LONG).show()
            viewModel.messageShown()
        }
    }

    private fun TextInputLayout.show(fieldError: FieldError?) {
        error = fieldError?.let {
            getString(
                when (it) {
                    FieldError.REQUIRED -> R.string.error_required
                    FieldError.INVALID_EMAIL -> R.string.error_email
                    FieldError.INVALID_URL -> R.string.error_url
                    FieldError.WEAK_PASSWORD -> R.string.error_weak_password
                    FieldError.MISMATCH -> R.string.error_mismatch
                }
            )
        }
    }
}
