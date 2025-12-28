package com.example.smartalarm.data.model

data class AlarmPreset(
    val name: String,
    val hour: Int,
    val minute: Int,
    val label: String,
    val repeatDays: List<Int>,
    val shakeToStop: Boolean = false,
    val gradualMode: Boolean = false
) {
    companion object {
        fun getDefaultPresets(): List<AlarmPreset> {
            return listOf(
                AlarmPreset("Morning", 6, 30, "Wake Up", listOf(1, 2, 3, 4, 5), true, true),
                AlarmPreset("Work Start", 8, 0, "Work Time", listOf(1, 2, 3, 4, 5), false, false),
                AlarmPreset("Lunch", 12, 0, "Lunch Break", listOf(1, 2, 3, 4, 5), false, false),
                AlarmPreset("Afternoon Nap", 14, 0, "Power Nap", emptyList(), false, false),
                AlarmPreset("Evening", 18, 0, "Finish Work", listOf(1, 2, 3, 4, 5), false, false),
                AlarmPreset("Night", 22, 0, "Sleep Time", emptyList(), false, true)
            )
        }
    }
}