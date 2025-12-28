// ui/alarm/PresetAdapter.kt
package com.example.smartalarm.ui.alarm

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.smartalarm.data.model.AlarmPreset
import com.example.smartalarm.databinding.ItemPresetBinding

class PresetAdapter(
    private val onPresetClick: (AlarmPreset) -> Unit
) : ListAdapter<AlarmPreset, PresetAdapter.PresetViewHolder>(PresetDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PresetViewHolder {
        val binding = ItemPresetBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return PresetViewHolder(binding)
    }

    override fun onBindViewHolder(holder: PresetViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class PresetViewHolder(
        private val binding: ItemPresetBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(preset: AlarmPreset) {
            binding.tvPresetName.text = preset.name
            binding.tvPresetTime.text = String.format("%02d:%02d", preset.hour, preset.minute)
            binding.tvPresetLabel.text = preset.label

            val days = preset.repeatDays.sorted().joinToString(", ") {
                listOf("Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat")[it]
            }
            binding.tvPresetDays.text = if (days.isEmpty()) "Once" else days

            binding.root.setOnClickListener {
                onPresetClick(preset)
            }
        }
    }

    class PresetDiffCallback : DiffUtil.ItemCallback<AlarmPreset>() {
        override fun areItemsTheSame(oldItem: AlarmPreset, newItem: AlarmPreset): Boolean {
            return oldItem.name == newItem.name
        }

        override fun areContentsTheSame(oldItem: AlarmPreset, newItem: AlarmPreset): Boolean {
            return oldItem == newItem
        }
    }
}
