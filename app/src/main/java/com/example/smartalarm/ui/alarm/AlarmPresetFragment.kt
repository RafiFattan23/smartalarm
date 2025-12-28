// ui/alarm/AlarmPresetFragment.kt
package com.example.smartalarm.ui.alarm

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.smartalarm.databinding.FragmentAlarmPresetBinding
import com.example.smartalarm.viewmodels.AlarmViewModel
import com.example.smartalarm.viewmodels.PresetViewModel
import com.example.smartalarm.data.model.Alarm

class AlarmPresetFragment : Fragment() {

    private var _binding: FragmentAlarmPresetBinding? = null
    private val binding get() = _binding!!

    private lateinit var presetViewModel: PresetViewModel
    private lateinit var alarmViewModel: AlarmViewModel
    private lateinit var adapter: PresetAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentAlarmPresetBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        presetViewModel = ViewModelProvider(this)[PresetViewModel::class.java]
        alarmViewModel = ViewModelProvider(requireActivity())[AlarmViewModel::class.java]

        setupRecyclerView()
        observeViewModel()
    }

    private fun setupRecyclerView() {
        adapter = PresetAdapter { preset ->
            // Convert preset to alarm and add it
            val alarm = Alarm(
                hour = preset.hour,
                minute = preset.minute,
                label = preset.label,
                repeatDays = preset.repeatDays,
                shakeToStop = preset.shakeToStop,
                gradualMode = preset.gradualMode
            )
            alarmViewModel.addAlarm(alarm)
            findNavController().navigateUp()
        }

        binding.recyclerView.layoutManager = LinearLayoutManager(requireContext())
        binding.recyclerView.adapter = adapter
    }

    private fun observeViewModel() {
        presetViewModel.presets.observe(viewLifecycleOwner) { presets ->
            adapter.submitList(presets)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
