// ui/alarm/AlarmAdapter.kt
package com.example.smartalarm.ui.alarm

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.smartalarm.data.model.Alarm
import com.example.smartalarm.databinding.ItemAlarmBinding
import com.example.smartalarm.utils.TimeFormatter

class AlarmAdapter(
    private val onAlarmClick: (Alarm) -> Unit,
    private val onToggleClick: (Alarm, Boolean) -> Unit,
    private val onDeleteClick: (Alarm) -> Unit
) : ListAdapter<Alarm, AlarmAdapter.AlarmViewHolder>(AlarmDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): AlarmViewHolder {
        val binding = ItemAlarmBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return AlarmViewHolder(binding)
    }

    override fun onBindViewHolder(holder: AlarmViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class AlarmViewHolder(
        private val binding: ItemAlarmBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(alarm: Alarm) {
            binding.tvTime.text = alarm.getTimeString()
            binding.tvLabel.text = alarm.label.ifEmpty { "Alarm" }
            binding.tvRepeatDays.text = alarm.getRepeatDaysString()
            binding.tvTimeUntil.text = TimeFormatter.getTimeUntilAlarm(alarm.hour, alarm.minute)

            binding.switchEnabled.isChecked = alarm.isEnabled
            binding.switchEnabled.setOnCheckedChangeListener { _, isChecked ->
                onToggleClick(alarm, isChecked)
            }

            binding.root.setOnClickListener {
                onAlarmClick(alarm)
            }

            binding.btnDelete.setOnClickListener {
                onDeleteClick(alarm)
            }

            // Show badges
            if (alarm.shakeToStop) {
                binding.badgeShake.visibility = android.view.View.VISIBLE
            } else {
                binding.badgeShake.visibility = android.view.View.GONE
            }

            if (alarm.gradualMode) {
                binding.badgeGradual.visibility = android.view.View.VISIBLE
            } else {
                binding.badgeGradual.visibility = android.view.View.GONE
            }
        }
    }

    class AlarmDiffCallback : DiffUtil.ItemCallback<Alarm>() {
        override fun areItemsTheSame(oldItem: Alarm, newItem: Alarm): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: Alarm, newItem: Alarm): Boolean {
            return oldItem == newItem
        }
    }
}
