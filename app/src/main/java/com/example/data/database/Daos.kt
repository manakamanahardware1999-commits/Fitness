package com.example.data.database

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface WorkoutDao {
    @Query("SELECT * FROM completed_workouts ORDER BY timestamp DESC")
    fun getAllCompleted(): Flow<List<CompletedWorkout>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCompleted(completed: CompletedWorkout)

    @Query("DELETE FROM completed_workouts WHERE dayNumber = :dayNumber")
    suspend fun deleteCompletedByDay(dayNumber: Int)

    @Query("DELETE FROM completed_workouts WHERE id = :id")
    suspend fun deleteById(id: Int)
}

@Dao
interface WellnessDao {
    @Query("SELECT * FROM daily_wellness_logs ORDER BY date DESC")
    fun getAllLogs(): Flow<List<DailyWellnessLog>>

    @Query("SELECT * FROM daily_wellness_logs WHERE date = :date LIMIT 1")
    suspend fun getLogForDate(date: String): DailyWellnessLog?

    @Query("SELECT * FROM daily_wellness_logs WHERE date = :date LIMIT 1")
    fun getLogFlowForDate(date: String): Flow<DailyWellnessLog?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertLog(log: DailyWellnessLog)
}

@Dao
interface LooksmaxDao {
    @Query("SELECT * FROM looksmax_scans ORDER BY timestamp DESC")
    fun getAllScans(): Flow<List<LooksmaxScan>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertScan(scan: LooksmaxScan)

    @Query("DELETE FROM looksmax_scans WHERE id = :id")
    suspend fun deleteScanById(id: Int)

    @Query("DELETE FROM looksmax_scans")
    suspend fun deleteAllScans()
}

