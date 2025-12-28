// ui/alarm/AlarmDetailFragment.kt
package com.example.smartalarm.ui.alarm

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.fragment.findNavController
import com.example.smartalarm.R
import com.example.smartalarm.databinding.FragmentAlarmDetailBinding
import com.example.smartalarm.utils.TimeFormatter
import com.example.smartalarm.viewmodels.AlarmViewModel
import com.google.android.material.dialog.MaterialAlertDialogBuilder

class AlarmDetailFragment : Fragment() {

    private var _binding: FragmentAlarmDetailBinding? = null
    private val binding get() = _binding!!

    private lateinit var viewModel: AlarmViewModel

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentAlarmDetailBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        viewModel = ViewModelProvider(requireActivity())[AlarmViewModel::class.java]

        setupUI()
        observeViewModel()
    }

    private fun setupUI() {
        binding.btnEdit.setOnClickListener {
            findNavController().navigate(R.id.action_alarmDetail_to_alarmEdit)
        }

        binding.btnDelete.setOnClickListener {
            showDeleteConfirmation()
        }
    }

    private fun observeViewModel() {
        viewModel.selectedAlarm.observe(viewLifecycleOwner) { alarm ->
            if (alarm != null) {
                binding.tvTime.text = alarm.getTimeString()
                binding.tvLabel.text = alarm.label.ifEmpty { "Alarm" }
                binding.tvRepeatDays.text = alarm.getRepeatDaysString()
                binding.tvTimeUntil.text = "Rings in ${TimeFormatter.getTimeUntilAlarm(alarm.hour, alarm.minute)}"

                binding.switchEnabled.isChecked = alarm.isEnabled
                binding.switchVibrate.isChecked = alarm.vibrate
                binding.switchShakeToStop.isChecked = alarm.shakeToStop
                binding.switchGradualMode.isChecked = alarm.gradualMode
                binding.switchSnooze.isChecked = alarm.snoozeEnabled

                if (alarm.shakeToStop) {
                    binding.tvShakeIntensity.visibility = View.VISIBLE
                    binding.tvShakeIntensity.text = "Shake Intensity: ${alarm.shakeIntensity}"
                } else {
                    binding.tvShakeIntensity.visibility = View.GONE
                }

                binding.switchEnabled.setOnCheckedChangeListener { _, isChecked ->
                    viewModel.toggleAlarm(alarm.id, isChecked)
                }
            }
        }
    }

    private fun showDeleteConfirmation() {
        val alarm = viewModel.selectedAlarm.value ?: return

        MaterialAlertDialogBuilder(requireContext())
            .setTitle("Delete Alarm")
            .setMessage("Are you sure you want to delete this alarm?")
            .setPositiveButton("Delete") { _, _ ->
                viewModel.deleteAlarm(alarm)
                findNavController().navigateUp()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
