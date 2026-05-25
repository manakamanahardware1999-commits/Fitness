package com.example.data.repository

import com.example.data.database.CompletedWorkout
import com.example.data.database.DailyWellnessLog
import com.example.data.database.LooksmaxScan
import com.example.data.database.WorkoutDao
import com.example.data.database.WellnessDao
import com.example.data.database.LooksmaxDao
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.text.SimpleDateFormat
import java.util.*

class FitnessRepository(
    private val workoutDao: WorkoutDao,
    private val wellnessDao: WellnessDao,
    private val looksmaxDao: LooksmaxDao
) {
    val allCompletedWorkouts: Flow<List<CompletedWorkout>> = workoutDao.getAllCompleted()
    val allWellnessLogs: Flow<List<DailyWellnessLog>> = wellnessDao.getAllLogs()
    val allLooksmaxScans: Flow<List<LooksmaxScan>> = looksmaxDao.getAllScans()

    // Calculate workout streak from completed dates

    val streakFlow: Flow<Int> = allCompletedWorkouts.map { completedList ->
        calculateStreak(completedList.map { it.date })
    }

    suspend fun completeWorkout(dayNumber: Int, date: String) {
        val completed = CompletedWorkout(dayNumber = dayNumber, date = date)
        workoutDao.insertCompleted(completed)
    }

    suspend fun uncompleteWorkout(dayNumber: Int) {
        workoutDao.deleteCompletedByDay(dayNumber)
    }

    fun getWellnessLogFlow(date: String): Flow<DailyWellnessLog?> {
        return wellnessDao.getLogFlowForDate(date)
    }

    suspend fun getWellnessLog(date: String): DailyWellnessLog {
        return wellnessDao.getLogForDate(date) ?: DailyWellnessLog(date = date)
    }

    suspend fun saveWellnessLog(log: DailyWellnessLog) {
        wellnessDao.upsertLog(log)
    }

    // Helper algorithm to calculate the current consecutive-day streak
    private fun calculateStreak(completedDates: List<String>): Int {
        if (completedDates.isEmpty()) return 0

        // Parse unique, sorted dates in descending order (newest first)
        val format = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        val parsedDates = completedDates.mapNotNull {
            try {
                format.parse(it)
            } catch (e: Exception) {
                null
            }
        }.distinct().sortedDescending()

        if (parsedDates.isEmpty()) return 0

        val calendar = Calendar.getInstance()
        val today = calendar.time

        // Remove time parts for accurate date comparison
        fun resetTime(date: Date): Date {
            val cal = Calendar.getInstance()
            cal.time = date
            cal.set(Calendar.HOUR_OF_DAY, 0)
            cal.set(Calendar.MINUTE, 0)
            cal.set(Calendar.SECOND, 0)
            cal.set(Calendar.MILLISECOND, 0)
            return cal.time
        }

        val todayReset = resetTime(today)
        
        calendar.add(Calendar.DAY_OF_YEAR, -1)
        val yesterdayReset = resetTime(calendar.time)

        val latestDateReset = resetTime(parsedDates[0])

        // If the latest completed date is neither today nor yesterday, streak is broken (0)
        if (latestDateReset != todayReset && latestDateReset != yesterdayReset) {
            return 0
        }

        var streak = 1
        var currentRef = latestDateReset

        for (i in 1 until parsedDates.size) {
            val prevDateReset = resetTime(parsedDates[i])
            
            // Check if prevDateReset is exactly 1 day before currentRef
            val checkCal = Calendar.getInstance()
            checkCal.time = currentRef
            checkCal.add(Calendar.DAY_OF_YEAR, -1)
            val expectedPrevDay = resetTime(checkCal.time)

            if (prevDateReset == expectedPrevDay) {
                streak++
                currentRef = prevDateReset
            } else if (prevDateReset == currentRef) {
                // Same day, continue without breaking or incrementing
                continue
            } else {
                // Gap exists, streak ends here
                break
            }
        }

        return streak
    }

    suspend fun saveLooksmaxScan(scan: LooksmaxScan) {
        looksmaxDao.insertScan(scan)
    }

    suspend fun deleteLooksmaxScanById(id: Int) {
        looksmaxDao.deleteScanById(id)
    }

    suspend fun clearAllLooksmaxScans() {
        looksmaxDao.deleteAllScans()
    }
}

