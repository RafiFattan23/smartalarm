// viewmodel/AlarmViewModel.kt
package com.example.smartalarm.viewmodels

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.asLiveData
import androidx.lifecycle.viewModelScope
import com.example.smartalarm.data.db.AlarmDatabase
import com.example.smartalarm.data.model.Alarm
import com.example.smartalarm.data.repository.AlarmRepository
import com.example.smartalarm.domain.usecase.*
import com.example.smartalarm.service.AlarmScheduler
import kotlinx.coroutines.launch

class AlarmViewModel(application: Application) : AndroidViewModel(application) {

    private val database = AlarmDatabase.getDatabase(application)
    private val repository = AlarmRepository(database.alarmDao())

    private val getAllAlarmsUseCase = GetAllAlarmsUseCase(repository)
    private val addAlarmUseCase = AddAlarmUseCase(repository)
    private val updateAlarmUseCase = UpdateAlarmUseCase(repository)
    private val deleteAlarmUseCase = DeleteAlarmUseCase(repository)

    private val scheduler = AlarmScheduler(application)

    val allAlarms: LiveData<List<Alarm>> = getAllAlarmsUseCase().asLiveData()
    val enabledAlarms: LiveData<List<Alarm>> = getAllAlarmsUseCase.getEnabled().asLiveData()

    private val _selectedAlarm = MutableLiveData<Alarm?>()
    val selectedAlarm: LiveData<Alarm?> = _selectedAlarm

    private val _operationStatus = MutableLiveData<OperationStatus>()
    val operationStatus: LiveData<OperationStatus> = _operationStatus

    fun addAlarm(alarm: Alarm) {
        viewModelScope.launch {
            try {
                val id = addAlarmUseCase(alarm)
                if (alarm.isEnabled) {
                    scheduler.scheduleAlarm(alarm.copy(id = id))
                }
                _operationStatus.value = OperationStatus.Success("Alarm added")
            } catch (e: Exception) {
                _operationStatus.value = OperationStatus.Error(e.message ?: "Failed to add alarm")
            }
        }
    }

    fun updateAlarm(alarm: Alarm) {
        viewModelScope.launch {
            try {
                updateAlarmUseCase(alarm)
                scheduler.cancelAlarm(alarm.id)
                if (alarm.isEnabled) {
                    scheduler.scheduleAlarm(alarm)
                }
                _operationStatus.value = OperationStatus.Success("Alarm updated")
            } catch (e: Exception) {
                _operationStatus.value = OperationStatus.Error(e.message ?: "Failed to update alarm")
            }
        }
    }

    fun deleteAlarm(alarm: Alarm) {
        viewModelScope.launch {
            try {
                deleteAlarmUseCase(alarm)
                scheduler.cancelAlarm(alarm.id)
                _operationStatus.value = OperationStatus.Success("Alarm deleted")
            } catch (e: Exception) {
                _operationStatus.value = OperationStatus.Error(e.message ?: "Failed to delete alarm")
            }
        }
    }

    fun toggleAlarm(alarmId: Long, enabled: Boolean) {
        viewModelScope.launch {
            try {
                repository.updateAlarmEnabled(alarmId, enabled)
                val alarm = repository.getAlarmById(alarmId)
                if (alarm != null) {
                    if (enabled) {
                        scheduler.scheduleAlarm(alarm)
                    } else {
                        scheduler.cancelAlarm(alarmId)
                    }
                }
            } catch (e: Exception) {
                _operationStatus.value = OperationStatus.Error(e.message ?: "Failed to toggle alarm")
            }
        }
    }

    fun selectAlarm(alarm: Alarm?) {
        _selectedAlarm.value = alarm
    }

    fun getAlarmById(id: Long) {
        viewModelScope.launch {
            val alarm = repository.getAlarmById(id)
            _selectedAlarm.value = alarm
        }
    }

    sealed class OperationStatus {
        data class Success(val message: String) : OperationStatus()
        data class Error(val message: String) : OperationStatus()
    }
}