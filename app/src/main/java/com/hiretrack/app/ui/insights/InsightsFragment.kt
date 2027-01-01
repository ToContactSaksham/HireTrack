package com.hiretrack.app.ui.insights

import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import com.hiretrack.app.R
import com.hiretrack.app.databinding.FragmentInsightsBinding
import com.hiretrack.app.ui.AppViewModelFactory
import com.hiretrack.app.ui.collectWhenStarted

class InsightsFragment : Fragment(R.layout.fragment_insights) {
    private val viewModel: InsightsViewModel by viewModels { AppViewModelFactory }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val binding = FragmentInsightsBinding.bind(view)
        collectWhenStarted(viewModel.insights) { insights ->
            if (insights == null) return@collectWhenStarted
            binding.weeklyChart.values = insights.weekly
            binding.weeklyChart.contentDescription =
                getString(R.string.weekly_description, insights.weekly.joinToString())
            binding.appliedText.text = getString(R.string.funnel_applied, insights.applied)
            binding.interviewText.text =
                getString(R.string.funnel_interview, insights.interviewed, insights.interviewRate)
            binding.offerText.text = getString(R.string.funnel_offer, insights.offers, insights.offerRate)
            binding.interviewBar.setProgressCompat(insights.interviewRate, true)
            binding.offerBar.setProgressCompat(insights.offerRate, true)
        }
    }
}
