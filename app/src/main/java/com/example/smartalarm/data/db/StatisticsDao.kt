package com.example.smartalarm.data.db

import androidx.room.*
import com.example.smartalarm.data.db.entities.StatisticsEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface StatisticsDao {
    @Query("SELECT * FROM statistics ORDER BY triggeredAt DESC LIMIT 100")
    fun getAllStatistics(): Flow<List<StatisticsEntity>>

    @Query("SELECT * FROM statistics WHERE alarmId = :alarmId ORDER BY triggeredAt DESC")
    fun getStatisticsByAlarmId(alarmId: Long): Flow<List<StatisticsEntity>>

    @Query("SELECT * FROM statistics WHERE triggeredAt >= :startTime")
    fun getStatisticsSince(startTime: Long): Flow<List<StatisticsEntity>>

    @Insert
    suspend fun insertStatistics(stats: StatisticsEntity): Long

    @Update
    suspend fun updateStatistics(stats: StatisticsEntity)

    @Query("DELETE FROM statistics WHERE triggeredAt < :beforeTime")
    suspend fun deleteOldStatistics(beforeTime: Long)

    @Query("SELECT COUNT(*) FROM statistics WHERE alarmId = :alarmId AND stopMethod = 'shake'")
    suspend fun getShakeStopCount(alarmId: Long): Int

    @Query("SELECT AVG(snoozedCount) FROM statistics WHERE alarmId = :alarmId")
    suspend fun getAverageSnoozedCount(alarmId: Long): Float?
}