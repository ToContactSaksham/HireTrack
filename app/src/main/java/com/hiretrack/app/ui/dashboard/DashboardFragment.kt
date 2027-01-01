package com.hiretrack.app.ui.dashboard

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.core.content.ContextCompat
import androidx.core.os.bundleOf
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.hiretrack.app.R
import com.hiretrack.app.databinding.FragmentDashboardBinding
import com.hiretrack.app.domain.ApplicationStatus
import com.hiretrack.app.ui.AppViewModelFactory
import com.hiretrack.app.ui.FilterRequestViewModel
import com.hiretrack.app.ui.collectWhenStarted
import com.hiretrack.app.ui.colorRes
import com.hiretrack.app.ui.detail.DetailViewModel
import com.hiretrack.app.ui.edit.EditApplicationActivity
import com.hiretrack.app.ui.formatDateTime
import java.util.Calendar

class DashboardFragment : Fragment(R.layout.fragment_dashboard) {
    private val viewModel: DashboardViewModel by viewModels { AppViewModelFactory }
    private val filterRequest: FilterRequestViewModel by activityViewModels()

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val binding = FragmentDashboardBinding.bind(view)
        binding.greeting.setText(
            when (Calendar.getInstance().get(Calendar.HOUR_OF_DAY)) {
                in 5..11 -> R.string.good_morning
                in 12..16 -> R.string.good_afternoon
                else -> R.string.good_evening
            }
        )
        binding.addButton.setOnClickListener {
            startActivity(Intent(requireContext(), EditApplicationActivity::class.java))
        }
        binding.goalCard.setOnClickListener { chooseGoal() }
        binding.insightsButton.setOnClickListener {
            findNavController().navigate(R.id.action_dashboard_to_insights)
        }

        val cards = mapOf(
            ApplicationStatus.SAVED to binding.savedCard,
            ApplicationStatus.APPLIED to binding.appliedCard,
            ApplicationStatus.INTERVIEW to binding.interviewCard,
            ApplicationStatus.OFFER to binding.offerCard,
            ApplicationStatus.REJECTED to binding.rejectedCard
        )
        cards.forEach { (status, card) ->
            card.setOnClickListener {
                filterRequest.request(status)
                requireActivity().findViewById<BottomNavigationView>(R.id.bottomNav)
                    .selectedItemId = R.id.applicationsFragment
            }
        }

        collectWhenStarted(viewModel.state) { state ->
            val stats = state.stats
            binding.savedCount.text = stats.saved.toString()
            binding.appliedCount.text = stats.applied.toString()
            binding.interviewCount.text = stats.interview.toString()
            binding.offerCount.text = stats.offer.toString()
            binding.rejectedCount.text = stats.rejected.toString()
            binding.responseRate.text = getString(R.string.response_rate, stats.responseRate)
            binding.totalLabel.text = getString(R.string.tracked_count, stats.total)

            val counts = listOf(stats.saved, stats.applied, stats.interview, stats.offer, stats.rejected)
            binding.chart.setSegments(
                ApplicationStatus.entries.mapIndexed { index, status ->
                    com.hiretrack.app.ui.views.DonutChartView.Segment(
                        ContextCompat.getColor(requireContext(), status.colorRes), counts[index]
                    )
                }
            )
            binding.chart.contentDescription = getString(R.string.tracked_count, stats.total)

            binding.goalText.text =
                getString(R.string.goal_progress, state.appliedThisWeek, state.weeklyGoal)
            binding.goalProgress.max = state.weeklyGoal
            binding.goalProgress.setProgressCompat(minOf(state.appliedThisWeek, state.weeklyGoal), true)
            binding.goalDone.isVisible = state.appliedThisWeek >= state.weeklyGoal

            val next = state.nextInterview
            binding.nextCard.isVisible = next != null
            if (next != null) {
                binding.nextTitle.text = getString(R.string.title_at_company, next.role, next.company)
                binding.nextTime.text = next.interviewAt?.let(::formatDateTime).orEmpty()
                binding.nextCard.setOnClickListener {
                    findNavController().navigate(
                        R.id.action_global_detail, bundleOf(DetailViewModel.ARG_ID to next.id)
                    )
                }
            }
        }
    }

    private fun chooseGoal() {
        val options = intArrayOf(3, 5, 10, 15, 20)
        MaterialAlertDialogBuilder(requireContext())
            .setTitle(R.string.weekly_goal)
            .setItems(options.map { it.toString() }.toTypedArray()) { _, which ->
                viewModel.setWeeklyGoal(options[which])
            }
            .show()
    }
}
