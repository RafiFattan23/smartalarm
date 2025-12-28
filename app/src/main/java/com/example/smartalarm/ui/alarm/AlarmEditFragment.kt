// ui/alarm/AlarmEditFragment.kt
package com.example.smartalarm.ui.alarm

import android.app.TimePickerDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.SeekBar
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.fragment.findNavController
import com.example.smartalarm.data.model.Alarm
import com.example.smartalarm.databinding.FragmentAlarmEditBinding
import com.example.smartalarm.viewmodels.AlarmViewModel
import com.google.android.material.chip.Chip
import java.util.*

class AlarmEditFragment : Fragment() {

    private var _binding: FragmentAlarmEditBinding? = null
    private val binding get() = _binding!!

    private lateinit var viewModel: AlarmViewModel
    private var editingAlarm: Alarm? = null

    private var selectedHour = 8
    private var selectedMinute = 0
    private val selectedDays = mutableSetOf<Int>()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentAlarmEditBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        viewModel = ViewModelProvider(requireActivity())[AlarmViewModel::class.java]

        setupUI()
        observeViewModel()
    }

    private fun setupUI() {
        // Set current time as default
        val calendar = Calendar.getInstance()
        selectedHour = calendar.get(Calendar.HOUR_OF_DAY)
        selectedMinute = calendar.get(Calendar.MINUTE)

        updateTimeDisplay()

        binding.btnPickTime.setOnClickListener {
            showTimePicker()
        }

        setupDayChips()
        setupShakeIntensitySeekBar()
        setupSaveButton()
    }

    private fun showTimePicker() {
        TimePickerDialog(
            requireContext(),
            { _, hourOfDay, minute ->
                selectedHour = hourOfDay
                selectedMinute = minute
                updateTimeDisplay()
            },
            selectedHour,
            selectedMinute,
            true
        ).show()
    }

    private fun updateTimeDisplay() {
        binding.tvSelectedTime.text = String.format("%02d:%02d", selectedHour, selectedMinute)
    }

    private fun setupDayChips() {
        val days = listOf("Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat")

        days.forEachIndexed { index, day ->
            val chip = Chip(requireContext()).apply {
                text = day
                isCheckable = true
                setOnCheckedChangeListener { _, isChecked ->
                    if (isChecked) {
                        selectedDays.add(index)
                    } else {
                        selectedDays.remove(index)
                    }
                }
            }
            binding.chipGroupDays.addView(chip)
        }
    }

    private fun setupShakeIntensitySeekBar() {
        binding.seekBarShakeIntensity.max = 5
        binding.seekBarShakeIntensity.progress = 3

        binding.seekBarShakeIntensity.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                val intensity = maxOf(1, progress)
                binding.tvShakeIntensity.text = "Intensity: $intensity"
            }

            override fun onStartTrackingTouch(seekBar: SeekBar?) {}
            override fun onStopTrackingTouch(seekBar: SeekBar?) {}
        })

        // Show/hide shake settings
        binding.switchShakeToStop.setOnCheckedChangeListener { _, isChecked ->
            binding.layoutShakeSettings.visibility = if (isChecked) View.VISIBLE else View.GONE
        }
    }

    private fun setupSaveButton() {
        binding.btnSave.setOnClickListener {
            saveAlarm()
        }

        binding.btnCancel.setOnClickListener {
            findNavController().navigateUp()
        }
    }

    private fun saveAlarm() {
        val label = binding.etLabel.text.toString()
        val vibrate = binding.switchVibrate.isChecked
        val shakeToStop = binding.switchShakeToStop.isChecked
        val gradualMode = binding.switchGradualMode.isChecked
        val snoozeEnabled = binding.switchSnooze.isChecked

        val shakeIntensity = if (shakeToStop) {
            maxOf(1, binding.seekBarShakeIntensity.progress)
        } else 3

        val alarm = if (editingAlarm != null) {
            editingAlarm!!.copy(
                hour = selectedHour,
                minute = selectedMinute,
                label = label,
                repeatDays = selectedDays.toList(),
                vibrate = vibrate,
                shakeToStop = shakeToStop,
                shakeIntensity = shakeIntensity,
                gradualMode = gradualMode,
                snoozeEnabled = snoozeEnabled
            )
        } else {
            Alarm(
                hour = selectedHour,
                minute = selectedMinute,
                label = label,
                repeatDays = selectedDays.toList(),
                vibrate = vibrate,
                shakeToStop = shakeToStop,
                shakeIntensity = shakeIntensity,
                gradualMode = gradualMode,
                snoozeEnabled = snoozeEnabled
            )
        }

        if (editingAlarm != null) {
            viewModel.updateAlarm(alarm)
        } else {
            viewModel.addAlarm(alarm)
        }

        findNavController().navigateUp()
    }

    private fun observeViewModel() {
        viewModel.selectedAlarm.observe(viewLifecycleOwner) { alarm ->
            if (alarm != null) {
                editingAlarm = alarm
                populateFields(alarm)
            }
        }
    }

    private fun populateFields(alarm: Alarm) {
        selectedHour = alarm.hour
        selectedMinute = alarm.minute
        updateTimeDisplay()

        binding.etLabel.setText(alarm.label)
        binding.switchVibrate.isChecked = alarm.vibrate
        binding.switchShakeToStop.isChecked = alarm.shakeToStop
        binding.switchGradualMode.isChecked = alarm.gradualMode
        binding.switchSnooze.isChecked = alarm.snoozeEnabled
        binding.seekBarShakeIntensity.progress = alarm.shakeIntensity

        // Set repeat days
        alarm.repeatDays.forEach { dayIndex ->
            selectedDays.add(dayIndex)
            (binding.chipGroupDays.getChildAt(dayIndex) as? Chip)?.isChecked = true
        }

        binding.layoutShakeSettings.visibility = if (alarm.shakeToStop) View.VISIBLE else View.GONE
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
