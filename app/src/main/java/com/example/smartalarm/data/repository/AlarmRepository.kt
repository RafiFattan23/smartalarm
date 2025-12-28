package com.example.smartalarm.data.repository

import com.example.smartalarm.data.db.AlarmDao
import com.example.smartalarm.data.model.Alarm
import com.example.smartalarm.domain.mapper.AlarmMapper
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class AlarmRepository(private val alarmDao: AlarmDao) {

    val allAlarms: Flow<List<Alarm>> = alarmDao.getAllAlarms()
        .map { entities -> entities.map { AlarmMapper.toDomain(it) } }

    val enabledAlarms: Flow<List<Alarm>> = alarmDao.getEnabledAlarms()
        .map { entities -> entities.map { AlarmMapper.toDomain(it) } }

    suspend fun getAlarmById(id: Long): Alarm? {
        return alarmDao.getAlarmById(id)?.let { AlarmMapper.toDomain(it) }
    }

    suspend fun insertAlarm(alarm: Alarm): Long {
        return alarmDao.insertAlarm(AlarmMapper.toEntity(alarm))
    }

    suspend fun updateAlarm(alarm: Alarm) {
        alarmDao.updateAlarm(AlarmMapper.toEntity(alarm))
    }

    suspend fun deleteAlarm(alarm: Alarm) {
        alarmDao.deleteAlarm(AlarmMapper.toEntity(alarm))
    }

    suspend fun deleteAlarmById(id: Long) {
        alarmDao.deleteAlarmById(id)
    }

    suspend fun updateAlarmEnabled(id: Long, enabled: Boolean) {
        alarmDao.updateAlarmEnabled(id, enabled)
    }
}