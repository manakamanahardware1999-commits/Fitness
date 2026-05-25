package com.example.ui.viewmodel

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.database.AppDatabase
import com.example.data.database.DailyWellnessLog
import com.example.data.database.LooksmaxScan
import com.example.data.repository.FitnessRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

class FitnessViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: FitnessRepository
    private val prefs = application.getSharedPreferences("face_alarm_prefs", Context.MODE_PRIVATE)

    private val _alarmHour = MutableStateFlow(prefs.getInt("alarm_hour", 7))
    val alarmHour: StateFlow<Int> = _alarmHour.asStateFlow()

    private val _alarmMinute = MutableStateFlow(prefs.getInt("alarm_minute", 0))
    val alarmMinute: StateFlow<Int> = _alarmMinute.asStateFlow()

    private val _alarmEnabled = MutableStateFlow(prefs.getBoolean("alarm_enabled", false))
    val alarmEnabled: StateFlow<Boolean> = _alarmEnabled.asStateFlow()

    private val _isAlarmTriggered = MutableStateFlow(false)
    val isAlarmTriggered: StateFlow<Boolean> = _isAlarmTriggered.asStateFlow()
    
    init {
        val database = AppDatabase.getDatabase(application)
        repository = FitnessRepository(database.workoutDao, database.wellnessDao, database.looksmaxDao)

        // Background monitor for scheduled alarm
        viewModelScope.launch {
            var lastTriggeredMinute = -1
            while (true) {
                val calendar = Calendar.getInstance()
                val currentHour = calendar.get(Calendar.HOUR_OF_DAY)
                val currentMinute = calendar.get(Calendar.MINUTE)
                
                if (_alarmEnabled.value) {
                    if (currentHour == _alarmHour.value && currentMinute == _alarmMinute.value) {
                        if (lastTriggeredMinute != currentMinute) {
                            _isAlarmTriggered.value = true
                            lastTriggeredMinute = currentMinute
                        }
                    }
                }
                
                if (currentMinute != _alarmMinute.value) {
                    if (lastTriggeredMinute == _alarmMinute.value) {
                        lastTriggeredMinute = -1
                    }
                }
                
                kotlinx.coroutines.delay(10000) // check every 10 seconds
            }
        }
    }

    // Today's date in yyyy-MM-dd format
    val todayDateString: String = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())

    // Currently selected day in the 30-Day program
    private val _selectedDayNumber = MutableStateFlow(1)
    val selectedDayNumber: StateFlow<Int> = _selectedDayNumber.asStateFlow()

    // Completed workout day numbers list (e.g. [1, 2, 4])
    val completedDayNumbersList: StateFlow<List<Int>> = repository.allCompletedWorkouts
        .map { list -> list.map { it.dayNumber } }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // Current workout streak derived reactively
    val currentStreak: StateFlow<Int> = repository.streakFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = 0
        )

    val allWellnessLogs: StateFlow<List<DailyWellnessLog>> = repository.allWellnessLogs
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // Reactive Flow for today's wellness log
    val todayWellnessLog: StateFlow<DailyWellnessLog> = repository.getWellnessLogFlow(todayDateString)
        .map { it ?: DailyWellnessLog(date = todayDateString) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = DailyWellnessLog(date = todayDateString)
        )

    // Dynamic scan history records flow for the Looksmax workbench
    val allLooksmaxScans: StateFlow<List<LooksmaxScan>> = repository.allLooksmaxScans
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // Navigation screen identifier state
    private val _currentScreen = MutableStateFlow("workout") // "workout", "wellness", "history"
    val currentScreen: StateFlow<String> = _currentScreen.asStateFlow()

    fun selectDay(day: Int) {
        _selectedDayNumber.value = day
    }

    fun navigateTo(screen: String) {
        _currentScreen.value = screen
    }

    // Toggle workout day completion
    fun toggleWorkoutCompletion(dayNumber: Int) {
        viewModelScope.launch {
            val completedList = completedDayNumbersList.value
            if (completedList.contains(dayNumber)) {
                repository.uncompleteWorkout(dayNumber)
            } else {
                repository.completeWorkout(dayNumber, todayDateString)
            }
        }
    }

    // Increments hydration water glass
    fun incrementWater() {
        viewModelScope.launch {
            val currentLog = todayWellnessLog.value
            val updatedLog = currentLog.copy(waterGlasses = currentLog.waterGlasses + 1)
            repository.saveWellnessLog(updatedLog)
        }
    }

    // Decrements hydration water glass (clamp to 0)
    fun decrementWater() {
        viewModelScope.launch {
            val currentLog = todayWellnessLog.value
            if (currentLog.waterGlasses > 0) {
                val updatedLog = currentLog.copy(waterGlasses = currentLog.waterGlasses - 1)
                repository.saveWellnessLog(updatedLog)
            }
        }
    }

    // Set Sleep Hours
    fun setSleepHours(hours: Float) {
        viewModelScope.launch {
            val currentLog = todayWellnessLog.value
            val updatedLog = currentLog.copy(sleepHours = hours)
            repository.saveWellnessLog(updatedLog)
        }
    }

    // Toggles posture routine completion
    fun togglePostureCompleted() {
        viewModelScope.launch {
            val currentLog = todayWellnessLog.value
            val updatedLog = currentLog.copy(postureCompleted = !currentLog.postureCompleted)
            repository.saveWellnessLog(updatedLog)
        }
    }

    // Toggles facial relaxation massage completion
    fun toggleFaceMassageCompleted() {
        viewModelScope.launch {
            val currentLog = todayWellnessLog.value
            val updatedLog = currentLog.copy(faceMassageCompleted = !currentLog.faceMassageCompleted)
            repository.saveWellnessLog(updatedLog)
        }
    }

    // Toggles skin hydration routine completion
    fun toggleSkincareCompleted() {
        viewModelScope.launch {
            val currentLog = todayWellnessLog.value
            val updatedLog = currentLog.copy(skincareCompleted = !currentLog.skincareCompleted)
            repository.saveWellnessLog(updatedLog)
        }
    }

    // Toggles jawline & neck stretch completion
    fun toggleJawlineCompleted() {
        viewModelScope.launch {
            val currentLog = todayWellnessLog.value
            val updatedLog = currentLog.copy(jawlineCompleted = !currentLog.jawlineCompleted)
            repository.saveWellnessLog(updatedLog)
        }
    }

    private var saveNoteJob: kotlinx.coroutines.Job? = null

    // Updates daily reflection or confidence note with a 500ms debounce to prevent spamming database writes
    fun updateConfidenceNote(note: String) {
        saveNoteJob?.cancel()
        saveNoteJob = viewModelScope.launch {
            kotlinx.coroutines.delay(500)
            val currentLog = todayWellnessLog.value
            val updatedLog = currentLog.copy(confidenceNote = note)
            repository.saveWellnessLog(updatedLog)
        }
    }

    // Increments calorie and macronutrient counts
    fun addCaloriesAndMacros(calories: Int, protein: Int, carbs: Int, fat: Int) {
        viewModelScope.launch {
            val currentLog = todayWellnessLog.value
            val updatedLog = currentLog.copy(
                caloriesConsumed = currentLog.caloriesConsumed + calories,
                proteinGrams = currentLog.proteinGrams + protein,
                carbsGrams = currentLog.carbsGrams + carbs,
                fatGrams = currentLog.fatGrams + fat
            )
            repository.saveWellnessLog(updatedLog)
        }
    }

    // Resets calorie and macro logs of today
    fun resetCaloriesAndMacros() {
        viewModelScope.launch {
            val currentLog = todayWellnessLog.value
            val updatedLog = currentLog.copy(
                caloriesConsumed = 0,
                proteinGrams = 0,
                carbsGrams = 0,
                fatGrams = 0
            )
            repository.saveWellnessLog(updatedLog)
        }
    }

    // Update Alarm Hour and Minute
    fun updateAlarmTime(hour: Int, minute: Int) {
        _alarmHour.value = hour
        _alarmMinute.value = minute
        prefs.edit()
            .putInt("alarm_hour", hour)
            .putInt("alarm_minute", minute)
            .apply()
    }

    // Enable/Disable programmed alarm
    fun toggleAlarm(enabled: Boolean) {
        _alarmEnabled.value = enabled
        prefs.edit()
            .putBoolean("alarm_enabled", enabled)
            .apply()
    }

    // Triggers alarm immediately for custom simulation / test run
    fun triggerAlarmImmediately() {
        _isAlarmTriggered.value = true
    }

    // Soft turn-off requested by user after completing eye challenge
    fun turnOffAlarm() {
        _isAlarmTriggered.value = false
    }

    fun saveLooksmaxScan(faceShape: String, symmetry: Int, canthalTilt: Float, midfaceRatio: Float, aestheticScore: Int) {
        viewModelScope.launch {
            val scan = LooksmaxScan(
                date = todayDateString,
                faceShape = faceShape,
                symmetry = symmetry,
                canthalTilt = canthalTilt,
                midfaceRatio = midfaceRatio,
                aestheticScore = aestheticScore
            )
            repository.saveLooksmaxScan(scan)
        }
    }

    fun deleteLooksmaxScan(id: Int) {
        viewModelScope.launch {
            repository.deleteLooksmaxScanById(id)
        }
    }

    fun clearAllLooksmaxScans() {
        viewModelScope.launch {
            repository.clearAllLooksmaxScans()
        }
    }
}


class FitnessViewModelFactory(private val application: Application) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(FitnessViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return FitnessViewModel(application) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
