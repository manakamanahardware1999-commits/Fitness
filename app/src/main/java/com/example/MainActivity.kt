package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Alarm
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Spa
import androidx.compose.material.icons.outlined.Alarm
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.FitnessCenter
import androidx.compose.material.icons.outlined.Spa
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ui.screens.AlarmScreen
import com.example.ui.screens.AlarmAlertOverlay
import com.example.ui.screens.HistoryScreen
import com.example.ui.screens.WellnessScreen
import com.example.ui.screens.WorkoutScreen
import com.example.ui.screens.LooksmaxxingScreen
import androidx.compose.material.icons.filled.Face
import androidx.compose.material.icons.outlined.Face
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf
import com.example.ui.screens.SplashScreen
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.viewmodel.FitnessViewModel
import com.example.ui.viewmodel.FitnessViewModelFactory

class MainActivity : ComponentActivity() {
    private val viewModel: FitnessViewModel by viewModels {
        FitnessViewModelFactory(application)
    }

    @OptIn(ExperimentalMaterial3Api::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Edge-to-edge support for pristine fullscreen feel
        enableEdgeToEdge()

        setContent {
            MyApplicationTheme {
                var isSplashLoading by remember { mutableStateOf(true) }

                if (isSplashLoading) {
                    SplashScreen(onLoadingComplete = { isSplashLoading = false })
                } else {
                    val currentScreen by viewModel.currentScreen.collectAsState()
                    val isAlarmTriggered by viewModel.isAlarmTriggered.collectAsState()

                    Scaffold(
                        modifier = Modifier
                            .fillMaxSize()
                            .testTag("main_scaffold"),
                        topBar = {
                            CenterAlignedTopAppBar(
                                title = {
                                    Text(
                                        text = when (currentScreen) {
                                            "workout" -> "Beginner Fit"
                                            "wellness" -> "Self-Care & Confidence"
                                            "alarm" -> "Face Track Alarm"
                                            "looksmax" -> "Looksmax Facemaxxing"
                                            "history" -> "My Analytics"
                                            else -> "Beginner Wellness"
                                        },
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                },
                                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                                    containerColor = MaterialTheme.colorScheme.background
                                ),
                                modifier = Modifier.statusBarsPadding()
                            )
                        },
                        bottomBar = {
                            NavigationBar(
                                modifier = Modifier
                                    .navigationBarsPadding()
                                    .testTag("bottom_nav_bar")
                            ) {
                                NavigationBarItem(
                                    selected = currentScreen == "workout",
                                    onClick = { viewModel.navigateTo("workout") },
                                    label = { Text("Workouts") },
                                    icon = {
                                        Icon(
                                            imageVector = if (currentScreen == "workout") Icons.Filled.FitnessCenter else Icons.Outlined.FitnessCenter,
                                            contentDescription = "Beginner Workouts"
                                        )
                                    },
                                    modifier = Modifier.testTag("nav_btn_workout")
                                )

                                NavigationBarItem(
                                    selected = currentScreen == "wellness",
                                    onClick = { viewModel.navigateTo("wellness") },
                                    label = { Text("Self-Care") },
                                    icon = {
                                        Icon(
                                            imageVector = if (currentScreen == "wellness") Icons.Filled.Spa else Icons.Outlined.Spa,
                                            contentDescription = "Cosmic Self-Care"
                                        )
                                    },
                                    modifier = Modifier.testTag("nav_btn_wellness")
                                )

                                NavigationBarItem(
                                    selected = currentScreen == "alarm",
                                    onClick = { viewModel.navigateTo("alarm") },
                                    label = { Text("Alarm") },
                                    icon = {
                                        Icon(
                                            imageVector = if (currentScreen == "alarm") Icons.Filled.Alarm else Icons.Outlined.Alarm,
                                            contentDescription = "Face Track Alarm"
                                        )
                                    },
                                    modifier = Modifier.testTag("nav_btn_alarm")
                                )

                                NavigationBarItem(
                                    selected = currentScreen == "looksmax",
                                    onClick = { viewModel.navigateTo("looksmax") },
                                    label = { Text("Looksmax") },
                                    icon = {
                                        Icon(
                                            imageVector = if (currentScreen == "looksmax") Icons.Filled.Face else Icons.Outlined.Face,
                                            contentDescription = "Looksmax Facemaxxing"
                                        )
                                    },
                                    modifier = Modifier.testTag("nav_btn_looksmax")
                                )

                                NavigationBarItem(
                                    selected = currentScreen == "history",
                                    onClick = { viewModel.navigateTo("history") },
                                    label = { Text("Analytics") },
                                    icon = {
                                        Icon(
                                            imageVector = if (currentScreen == "history") Icons.Filled.BarChart else Icons.Outlined.BarChart,
                                            contentDescription = "Habits & History Stats"
                                        )
                                    },
                                    modifier = Modifier.testTag("nav_btn_stats")
                                )
                            }
                        },
                        containerColor = MaterialTheme.colorScheme.background
                    ) { innerPadding ->
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(innerPadding)
                        ) {
                            when (currentScreen) {
                                "workout" -> WorkoutScreen(viewModel = viewModel)
                                "wellness" -> WellnessScreen(viewModel = viewModel)
                                "alarm" -> AlarmScreen(viewModel = viewModel)
                                "looksmax" -> LooksmaxxingScreen(viewModel = viewModel)
                                "history" -> HistoryScreen(viewModel = viewModel)
                            }
                        }
                    }

                    // Global Active ringing trigger overlay!
                    if (isAlarmTriggered) {
                        AlarmAlertOverlay(viewModel = viewModel)
                    }
                }
            }
        }
    }
}
