package com.example.data.database

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "completed_workouts")
data class CompletedWorkout(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val dayNumber: Int,
    val date: String, // format: "yyyy-MM-dd"
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "daily_wellness_logs")
data class DailyWellnessLog(
    @PrimaryKey val date: String, // format: "yyyy-MM-dd"
    val waterGlasses: Int = 0,
    val postureCompleted: Boolean = false,
    val faceMassageCompleted: Boolean = false,
    val skincareCompleted: Boolean = false,
    val jawlineCompleted: Boolean = false,
    val sleepHours: Float = 8.0f,
    val confidenceNote: String = "",
    val caloriesConsumed: Int = 0,
    val proteinGrams: Int = 0,
    val carbsGrams: Int = 0,
    val fatGrams: Int = 0
)

@Entity(tableName = "looksmax_scans")
data class LooksmaxScan(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val date: String, // format: "yyyy-MM-dd"
    val timestamp: Long = System.currentTimeMillis(),
    val faceShape: String,
    val symmetry: Int,
    val canthalTilt: Float,
    val midfaceRatio: Float,
    val aestheticScore: Int
)

