package com.hiretrack.app.ui.prep

import android.os.Bundle
import android.view.View
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import com.hiretrack.app.R
import com.hiretrack.app.databinding.FragmentPrepBinding
import com.hiretrack.app.ui.AppViewModelFactory
import com.hiretrack.app.ui.collectWhenStarted

class PrepFragment : Fragment(R.layout.fragment_prep) {
    private val viewModel: PrepViewModel by viewModels { AppViewModelFactory }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val binding = FragmentPrepBinding.bind(view)
        binding.card.cameraDistance = 8000 * resources.displayMetrics.density
        binding.card.setOnClickListener { card ->
            card.isClickable = false
            card.animate().rotationY(90f).setDuration(150).withEndAction {
                viewModel.flip()
                card.rotationY = -90f
                card.animate().rotationY(0f).setDuration(150).withEndAction { card.isClickable = true }.start()
            }.start()
        }
        binding.gotItButton.setOnClickListener { viewModel.gotIt() }
        binding.againButton.setOnClickListener { viewModel.again() }
        binding.resetButton.setOnClickListener { viewModel.reset() }

        collectWhenStarted(viewModel.state) { state ->
            val card = state.card
            binding.progressText.text = getString(R.string.cards_learned, state.known, state.total)
            binding.progress.max = state.total
            binding.progress.setProgressCompat(state.known, true)
            binding.topic.text = card?.topic.orEmpty()
            binding.body.text = when {
                card == null -> getString(R.string.all_learned)
                state.showingAnswer -> card.answer
                else -> card.question
            }
            binding.hint.isVisible = card != null
            binding.hint.setText(if (state.showingAnswer) R.string.tap_question else R.string.tap_answer)
            binding.gotItButton.isEnabled = card != null
            binding.againButton.isEnabled = card != null
        }
    }
}
