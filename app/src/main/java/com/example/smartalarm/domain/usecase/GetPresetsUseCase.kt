package com.example.smartalarm.domain.usecase

import com.example.smartalarm.data.model.AlarmPreset

class GetPresetsUseCase {
    operator fun invoke(): List<AlarmPreset> {
        return AlarmPreset.getDefaultPresets()
    }
}