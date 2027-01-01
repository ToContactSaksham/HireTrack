package com.hiretrack.app.ui.dashboard

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import com.hiretrack.app.R
import com.hiretrack.app.databinding.FragmentDashboardBinding
import com.hiretrack.app.ui.AppViewModelFactory
import com.hiretrack.app.ui.collectWhenStarted
import com.hiretrack.app.ui.edit.EditApplicationActivity

class DashboardFragment : Fragment(R.layout.fragment_dashboard) {
    private val viewModel: DashboardViewModel by viewModels { AppViewModelFactory }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val binding = FragmentDashboardBinding.bind(view)
        binding.addButton.setOnClickListener {
            startActivity(Intent(requireContext(), EditApplicationActivity::class.java))
        }
        collectWhenStarted(viewModel.stats) { stats ->
            binding.totalCount.text = stats.total.toString()
            binding.savedCount.text = stats.saved.toString()
            binding.appliedCount.text = stats.applied.toString()
            binding.interviewCount.text = stats.interview.toString()
            binding.offerCount.text = stats.offer.toString()
            binding.rejectedCount.text = stats.rejected.toString()
            binding.responseRate.text = getString(R.string.response_rate, stats.responseRate)
            binding.responseProgress.setProgressCompat(stats.responseRate, true)
        }
    }
}
