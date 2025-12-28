// ui/alarm/AlarmListFragment.kt
package com.example.smartalarm.ui.alarm

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.smartalarm.R
import com.example.smartalarm.databinding.FragmentAlarmListBinding
import com.example.smartalarm.viewmodels.AlarmViewModel
import com.google.android.material.snackbar.Snackbar

class AlarmListFragment : Fragment() {

    private var _binding: FragmentAlarmListBinding? = null
    private val binding get() = _binding!!

    private lateinit var viewModel: AlarmViewModel
    private lateinit var adapter: AlarmAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentAlarmListBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        viewModel = ViewModelProvider(requireActivity())[AlarmViewModel::class.java]

        setupRecyclerView()
        setupFab()
        observeViewModel()
    }

    private fun setupRecyclerView() {
        adapter = AlarmAdapter(
            onAlarmClick = { alarm ->
                viewModel.selectAlarm(alarm)
                findNavController().navigate(R.id.action_alarmList_to_alarmDetail)
            },
            onToggleClick = { alarm, isEnabled ->
                viewModel.toggleAlarm(alarm.id, isEnabled)
            },
            onDeleteClick = { alarm ->
                viewModel.deleteAlarm(alarm)
            }
        )

        binding.recyclerView.layoutManager = LinearLayoutManager(requireContext())
        binding.recyclerView.adapter = adapter
    }

    private fun setupFab() {
        binding.fabAddAlarm.setOnClickListener {
            viewModel.selectAlarm(null)
            findNavController().navigate(R.id.action_alarmList_to_alarmEdit)
        }
    }

    private fun observeViewModel() {
        viewModel.allAlarms.observe(viewLifecycleOwner) { alarms ->
            adapter.submitList(alarms)

            if (alarms.isEmpty()) {
                binding.emptyView.visibility = View.VISIBLE
                binding.recyclerView.visibility = View.GONE
            } else {
                binding.emptyView.visibility = View.GONE
                binding.recyclerView.visibility = View.VISIBLE
            }
        }

        viewModel.operationStatus.observe(viewLifecycleOwner) { status ->
            when (status) {
                is AlarmViewModel.OperationStatus.Success -> {
                    Snackbar.make(binding.root, status.message, Snackbar.LENGTH_SHORT).show()
                }
                is AlarmViewModel.OperationStatus.Error -> {
                    Snackbar.make(binding.root, status.message, Snackbar.LENGTH_LONG).show()
                }
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
