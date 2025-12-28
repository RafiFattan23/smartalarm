// ui/statistics/StatisticsFragment.kt
package com.example.smartalarm.ui.statistics

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import com.example.smartalarm.databinding.FragmentStatisticsBinding
import com.example.smartalarm.viewmodels.StatisticsViewModel
import java.util.concurrent.TimeUnit

class StatisticsFragment : Fragment() {

    private var _binding: FragmentStatisticsBinding? = null
    private val binding get() = _binding!!

    private lateinit var viewModel: StatisticsViewModel

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentStatisticsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        viewModel = ViewModelProvider(this)[StatisticsViewModel::class.java]

        setupUI()
        observeViewModel()
        loadStatistics()
    }

    private fun setupUI() {
        binding.chipWeek.setOnClickListener {
            loadStatistics(7)
        }

        binding.chipMonth.setOnClickListener {
            loadStatistics(30)
        }

        binding.chipAll.setOnClickListener {
            loadStatistics()
        }
    }

    private fun loadStatistics(days: Int? = null) {
        if (days != null) {
            val startTime = System.currentTimeMillis() - TimeUnit.DAYS.toMillis(days.toLong())
            viewModel.loadStatisticsSince(startTime)
        } else {
            // Load all statistics
            viewModel.loadStatisticsSince(0)
        }
    }

    private fun observeViewModel() {
        viewModel.summaryData.observe(viewLifecycleOwner) { summary ->
            binding.tvTotalAlarms.text = summary.totalAlarms.toString()
            binding.tvTotalSnoozes.text = summary.totalSnoozes.toString()
            binding.tvShakeStops.text = summary.shakeStops.toString()
            binding.tvAvgDuration.text = "${summary.averageDurationMinutes} min"
        }

        viewModel.allStatistics.observe(viewLifecycleOwner) { statistics ->
            // Could show a chart here using MPAndroidChart
            updateChart(statistics)
        }
    }

    private fun updateChart(statistics: List<com.example.smartalarm.data.model.Statistics>) {
        // TODO: Implement chart visualization
        // This would use MPAndroidChart library
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}