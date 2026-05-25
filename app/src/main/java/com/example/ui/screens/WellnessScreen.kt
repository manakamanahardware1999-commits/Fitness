package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.SelfCareTip
import com.example.data.model.WorkoutCatalog
import com.example.ui.viewmodel.FitnessViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WellnessScreen(
    viewModel: FitnessViewModel,
    modifier: Modifier = Modifier
) {
    val logState by viewModel.todayWellnessLog.collectAsState()
    val completedDays by viewModel.completedDayNumbersList.collectAsState()
    var displayTipDetail by remember { mutableStateOf<SelfCareTip?>(null) }
    var currentJournalText by remember { mutableStateOf("") }

    // Sync input box when log state loads
    LaunchedEffect(logState.confidenceNote) {
        if (currentJournalText != logState.confidenceNote) {
            currentJournalText = logState.confidenceNote
        }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        contentPadding = PaddingValues(bottom = 80.dp)
    ) {
        // Welcome and Section Intro text
        item {
            Column(modifier = Modifier.padding(top = 16.dp)) {
                Text(
                    text = "Appearance & Self-Care Hub",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "Nurture natural confidence through premium alignment, hydration, and facial release.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // COACH INSIGHTS PANEL (Dynamic AI-style Coach)
        item {
            val coachAdvice = remember(logState, completedDays) {
                val advices = mutableListOf<String>()

                // Completed workouts count
                val completedCount = completedDays.size
                when {
                    completedCount == 0 -> {
                        advices.add("🔥 Start Strong: Launch Day 1 workout! Start building high physical alignment & active posture.")
                    }
                    completedCount in 1..4 -> {
                        advices.add("🔥 Momentum Active: You've completed $completedCount workouts. Consistency is forming.")
                    }
                    completedCount in 5..14 -> {
                        advices.add("🔥 Spinal Integrity: $completedCount days complete! Shoulders are beginning to drop and expand naturally.")
                    }
                    else -> {
                        advices.add("🔥 Elite Athlete: $completedCount days complete! Perfect consistency is showing in your daily posture tracker.")
                    }
                }

                // Hydration
                when {
                    logState.waterGlasses == 0 -> {
                        advices.add("💧 Hydrate First: Drink 2 glasses of water right now to trigger lymph drainage and refresh facial skin tissue.")
                    }
                    logState.waterGlasses < 5 -> {
                        advices.add("💧 Low Hydration (${logState.waterGlasses} glasses): Staying fully hydrated is key to avoiding puffy facial fascia and muscle stiffness.")
                    }
                    logState.waterGlasses in 5..7 -> {
                        advices.add("💧 Steady Progress: ${logState.waterGlasses} glasses. Excellent internal cellular hydration underway.")
                    }
                    else -> {
                        advices.add("🌱 Optimal Fluid Balance: Awesome 8+ glasses! Your metabolic clearance & muscular hydration are fully operating.")
                    }
                }

                // Sleep hours
                when {
                    logState.sleepHours < 7.0f -> {
                        advices.add("🌙 Low Sleep Recovery (${"%.1f".format(logState.sleepHours)}h): Focus today on active chest-posture alignment over heavyweight sets to prevent exhaustion.")
                    }
                    logState.sleepHours in 7.0f..9.0f -> {
                        advices.add("🌙 Perfect Sleep (${"%.1f".format(logState.sleepHours)}h): Circadian restore successfully achieved! High recovery maximizes today's athletic repair.")
                    }
                    else -> {
                        advices.add("🌙 Generous Circadian Sleep: Extra hours give solid energy! Keep spinal discs happy with an upper neck extension.")
                    }
                }

                // Calories and Protein advice
                when {
                    logState.caloriesConsumed == 0 -> {
                        advices.add("🍽️ Target Nutrition: Log today's food calorie input. Keeping macro logs aligns cellular healing with workout output.")
                    }
                    logState.proteinGrams < 60 -> {
                        advices.add("🍽️ Protein Recovery: Protein is low (${logState.proteinGrams}g). Log complex proteins (chicken breast, egg white, or almonds) to build toned skeletal lines.")
                    }
                    else -> {
                        advices.add("🍽️ Metabolic Fuel: Your macronutrients (P: ${logState.proteinGrams}g | C: ${logState.carbsGrams}g) perfectly sustain athletic repair.")
                    }
                }

                advices
            }

            var expanded by remember { mutableStateOf(false) }

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("coach_insights_panel"),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f)
                ),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.3f))
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(text = "✨", fontSize = 18.sp)
                            Text(
                                text = "Coach Aura • Personal Insights",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }

                        TextButton(
                            onClick = { expanded = !expanded },
                            contentPadding = PaddingValues(0.dp)
                        ) {
                            Text(
                                text = if (expanded) "Collapse" else "Expand Advice",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    // Main display advice
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Text(text = "💡", fontSize = 16.sp)
                        Text(
                            text = coachAdvice.firstOrNull() ?: "Stay dedicated to today's routines for complete appearance and core wellness.",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }

                    if (expanded) {
                        HorizontalDivider(
                            modifier = Modifier.padding(vertical = 4.dp),
                            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)
                        )

                        coachAdvice.drop(1).forEach { tip ->
                            Row(
                                modifier = Modifier.padding(vertical = 4.dp),
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                Text(
                                    text = "⚡",
                                    fontSize = 12.sp,
                                    modifier = Modifier.padding(top = 2.dp),
                                    color = MaterialTheme.colorScheme.secondary
                                )
                                Text(
                                    text = tip,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }

        // Hydration tracker (Interactive Glass Counter)
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Skin Care Hydration Tracker",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Hydration Graphic using simple drawing
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.size(100.dp)
                        ) {
                            val primaryColor = MaterialTheme.colorScheme.primary
                            val outlineColor = MaterialTheme.colorScheme.outlineVariant
                            val progress = (logState.waterGlasses / 8f).coerceAtMost(1f)
                            val animatedProgress by animateFloatAsState(targetValue = progress, label = "water_progress")

                            androidx.compose.foundation.Canvas(modifier = Modifier.fillMaxSize()) {
                                // Background circle
                                drawCircle(
                                    color = outlineColor,
                                    radius = size.width / 2.2f,
                                    style = Stroke(width = 8.dp.toPx())
                                )
                                // Active water fill circle arc
                                drawArc(
                                    color = primaryColor,
                                    startAngle = -90f,
                                    sweepAngle = 360f * animatedProgress,
                                    useCenter = false,
                                    style = Stroke(width = 8.dp.toPx(), cap = StrokeCap.Round)
                                )
                            }
                            
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = "${logState.waterGlasses}",
                                    style = MaterialTheme.typography.headlineMedium,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = "of 8 glasses",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        // Hydration controls
                        Column(
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                IconButton(
                                    onClick = { viewModel.decrementWater() },
                                    modifier = Modifier
                                        .background(
                                            color = MaterialTheme.colorScheme.surfaceVariant,
                                            shape = MaterialTheme.shapes.small
                                        )
                                        .testTag("decrement_water_button")
                                ) {
                                    Icon(imageVector = Icons.Filled.Remove, contentDescription = "Less Water")
                                }

                                IconButton(
                                    onClick = { viewModel.incrementWater() },
                                    modifier = Modifier
                                        .background(
                                            color = MaterialTheme.colorScheme.primaryContainer,
                                            shape = MaterialTheme.shapes.small
                                        )
                                        .testTag("increment_water_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Add,
                                        contentDescription = "More Water",
                                        tint = MaterialTheme.colorScheme.onPrimaryContainer
                                    )
                                }
                            }

                            Text(
                                text = "1 Glass = 250ml",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.outline
                            )
                        }
                    }

                    AnimatedVisibility(visible = logState.waterGlasses >= 8) {
                        Surface(
                            color = MaterialTheme.colorScheme.primaryContainer,
                            shape = MaterialTheme.shapes.small,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "🌟 Hydro-Max achieved! Clear, healthy skin unlocked.",
                                modifier = Modifier.padding(8.dp),
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }
        }

        // DAILY CALORIE & MACRONUTRIENT TRACKER
        item {
            var showCustomFoodDialog by remember { mutableStateOf(false) }

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("nutrition_tracker_card"),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "Daily Nutrition Tracker",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = "Ideal Target: 2,000 kcal | Balance muscle repair",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.outline
                            )
                        }

                        // Reset Macro Button
                        IconButton(
                            onClick = { viewModel.resetCaloriesAndMacros() }
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Refresh,
                                contentDescription = "Reset nutrition log",
                                tint = MaterialTheme.colorScheme.outline
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Calorie Circle representation
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.size(90.dp)
                        ) {
                            val primaryColor = MaterialTheme.colorScheme.primary
                            val trackColor = MaterialTheme.colorScheme.outlineVariant
                            val currentCalories = logState.caloriesConsumed
                            val progress = (currentCalories / 2000f).coerceIn(0f, 1f)
                            val animatedProgress by animateFloatAsState(targetValue = progress, label = "macro_progress")

                            androidx.compose.foundation.Canvas(modifier = Modifier.fillMaxSize()) {
                                drawCircle(
                                    color = trackColor,
                                    radius = size.width / 2.3f,
                                    style = androidx.compose.ui.graphics.drawscope.Stroke(width = 6.dp.toPx())
                                )
                                drawArc(
                                    color = primaryColor,
                                    startAngle = -90f,
                                    sweepAngle = 360f * animatedProgress,
                                    useCenter = false,
                                    style = androidx.compose.ui.graphics.drawscope.Stroke(width = 6.dp.toPx(), cap = androidx.compose.ui.graphics.StrokeCap.Round)
                                )
                            }

                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = "$currentCalories",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "/2000 kcal",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        // Macro Line Bars Column
                        Column(
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.width(180.dp)
                        ) {
                            // Protein Progress
                            Column {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = "Protein",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "${logState.proteinGrams}g / 130g",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.outline
                                    )
                                }
                                LinearProgressIndicator(
                                    progress = { (logState.proteinGrams / 130f).coerceIn(0f, 1f) },
                                    modifier = Modifier.fillMaxWidth().height(4.dp).clip(MaterialTheme.shapes.small),
                                    color = Color(0xFFE07A5F),
                                    trackColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f)
                                )
                            }

                            // Carbs Progress
                            Column {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = "Carbs",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "${logState.carbsGrams}g / 220g",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.outline
                                    )
                                }
                                LinearProgressIndicator(
                                    progress = { (logState.carbsGrams / 220f).coerceIn(0f, 1f) },
                                    modifier = Modifier.fillMaxWidth().height(4.dp).clip(MaterialTheme.shapes.small),
                                    color = Color(0xFFF4F1DE),
                                    trackColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f)
                                )
                            }

                            // Fats Progress
                            Column {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = "Fats",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "${logState.fatGrams}g / 70g",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.outline
                                    )
                                }
                                LinearProgressIndicator(
                                    progress = { (logState.fatGrams / 70f).coerceIn(0f, 1f) },
                                    modifier = Modifier.fillMaxWidth().height(4.dp).clip(MaterialTheme.shapes.small),
                                    color = Color(0xFF3D5A80),
                                    trackColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f)
                                )
                            }
                        }
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))

                    Text(
                        text = "Quick Food Additions:",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.secondary
                    )

                    // Quick buttons grid
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = { viewModel.addCaloriesAndMacros(320, 18, 40, 8) },
                            modifier = Modifier.weight(1f).height(36.dp),
                            contentPadding = PaddingValues(0.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.surfaceVariant, contentColor = MaterialTheme.colorScheme.onSurfaceVariant),
                            shape = MaterialTheme.shapes.small
                        ) {
                            Text(text = "🍳 Eggs Toast", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                        }

                        Button(
                            onClick = { viewModel.addCaloriesAndMacros(410, 32, 12, 14) },
                            modifier = Modifier.weight(1f).height(36.dp),
                            contentPadding = PaddingValues(0.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.surfaceVariant, contentColor = MaterialTheme.colorScheme.onSurfaceVariant),
                            shape = MaterialTheme.shapes.small
                        ) {
                            Text(text = "🥗 Chicken Sal", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = { viewModel.addCaloriesAndMacros(220, 30, 8, 3) },
                            modifier = Modifier.weight(1f).height(36.dp),
                            contentPadding = PaddingValues(0.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.surfaceVariant, contentColor = MaterialTheme.colorScheme.onSurfaceVariant),
                            shape = MaterialTheme.shapes.small
                        ) {
                            Text(text = "🥛 Shake P", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                        }

                        Button(
                            onClick = { showCustomFoodDialog = true },
                            modifier = Modifier.weight(1f).height(36.dp),
                            contentPadding = PaddingValues(0.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primaryContainer, contentColor = MaterialTheme.colorScheme.onPrimaryContainer),
                            shape = MaterialTheme.shapes.small
                        ) {
                            Text(text = "➕ Custom", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            // Custom Food Addition Dialog
            if (showCustomFoodDialog) {
                var customKcal by remember { mutableStateOf("300") }
                var customProt by remember { mutableStateOf("20") }
                var customCarb by remember { mutableStateOf("35") }
                var customFat by remember { mutableStateOf("8") }

                AlertDialog(
                    onDismissRequest = { showCustomFoodDialog = false },
                    confirmButton = {
                        Button(
                            onClick = {
                                val calVal = customKcal.toIntOrNull() ?: 0
                                val protVal = customProt.toIntOrNull() ?: 0
                                val carbVal = customCarb.toIntOrNull() ?: 0
                                val fatVal = customFat.toIntOrNull() ?: 0
                                viewModel.addCaloriesAndMacros(calVal, protVal, carbVal, fatVal)
                                showCustomFoodDialog = false
                            }
                        ) {
                            Text("Add Fuel")
                        }
                    },
                    dismissButton = {
                        TextButton(onClick = { showCustomFoodDialog = false }) {
                            Text("Cancel")
                        }
                    },
                    title = {
                        Text(text = "Log Custom Food", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    },
                    text = {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            OutlinedTextField(
                                value = customKcal,
                                onValueChange = { customKcal = it },
                                label = { Text("Calories (kcal)") },
                                modifier = Modifier.fillMaxWidth(),
                                textStyle = MaterialTheme.typography.bodyMedium
                            )
                            OutlinedTextField(
                                value = customProt,
                                onValueChange = { customProt = it },
                                label = { Text("Protein (grams)") },
                                modifier = Modifier.fillMaxWidth(),
                                textStyle = MaterialTheme.typography.bodyMedium
                            )
                            OutlinedTextField(
                                value = customCarb,
                                onValueChange = { customCarb = it },
                                label = { Text("Carbohydrates (grams)") },
                                modifier = Modifier.fillMaxWidth(),
                                textStyle = MaterialTheme.typography.bodyMedium
                            )
                            OutlinedTextField(
                                value = customFat,
                                onValueChange = { customFat = it },
                                label = { Text("Fats (grams)") },
                                modifier = Modifier.fillMaxWidth(),
                                textStyle = MaterialTheme.typography.bodyMedium
                            )
                        }
                    }
                )
            }
        }

        // Checklist of daily wellness & self-care habits
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "Daily Self-Care Routine",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Complete these non-gym habits to support appearance & confidence.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.outline
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    // Habit 1: Posture Tucks
                    HabitCheckItem(
                        title = "Spinal Alignment / Posture Tucks",
                        isChecked = logState.postureCompleted,
                        onCheckedChange = { viewModel.togglePostureCompleted() },
                        icon = Icons.Filled.Accessibility,
                        tag = "habit_posture"
                    )

                    // Habit 2: Facial Smooth Massage
                    HabitCheckItem(
                        title = "Facial De-Stress Massage",
                        isChecked = logState.faceMassageCompleted,
                        onCheckedChange = { viewModel.toggleFaceMassageCompleted() },
                        icon = Icons.Filled.Spa,
                        tag = "habit_massage"
                    )

                    // Habit 3: Skincare
                    HabitCheckItem(
                        title = "Skincare & Morning Hydrase",
                        isChecked = logState.skincareCompleted,
                        onCheckedChange = { viewModel.toggleSkincareCompleted() },
                        icon = Icons.Filled.Face,
                        tag = "habit_skincare"
                    )

                    // Habit 4: Jawline posture alignment
                    HabitCheckItem(
                        title = "Jawline & Neck Extensions",
                        isChecked = logState.jawlineCompleted,
                        onCheckedChange = { viewModel.toggleJawlineCompleted() },
                        icon = Icons.Filled.SelfImprovement,
                        tag = "habit_jawline"
                    )
                }
            }
        }

        // Rest and Sleep Hour Slider
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "Circadian Rest Tracker",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Last night's sleep duration:",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "${"%.1f".format(logState.sleepHours)} Hours",
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }

                    Slider(
                        value = logState.sleepHours,
                        onValueChange = { viewModel.setSleepHours(it) },
                        valueRange = 4f..12f,
                        steps = 15,
                        modifier = Modifier.testTag("sleep_hours_slider")
                    )

                    // Contextual recommendation message based on actual sleep hours
                    val recMsg = remember(logState.sleepHours) {
                        when {
                            logState.sleepHours < 7f -> "A bit short for complete hormone recovery. Target 7.5 to 8.5 hours next time."
                            logState.sleepHours in 7.0f..9.0f -> "Perfect cell renewal range! Mind feels balanced, skin glowing."
                            else -> "Generous circadian sleep. Ensure you perform a stretching flow to release sluggish feelings."
                        }
                    }
                    val recColor = when {
                        logState.sleepHours < 7f -> MaterialTheme.colorScheme.error
                        logState.sleepHours in 7.0f..9.0f -> MaterialTheme.colorScheme.primary
                        else -> MaterialTheme.colorScheme.secondary
                    }

                    Text(
                        text = recMsg,
                        style = MaterialTheme.typography.bodySmall,
                        color = recColor,
                        fontWeight = FontWeight.Medium,
                        lineHeight = 16.sp
                    )
                }
            }
        }

        // Mindful Confidence Reflection Journal Box
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "Confidence Intention Prompt",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Write down one healthy habit, posture, or confidence highlight you appreciated about yourself today:",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    OutlinedTextField(
                        value = currentJournalText,
                        onValueChange = {
                            currentJournalText = it
                            viewModel.updateConfidenceNote(it)
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(96.dp)
                            .testTag("confidence_log_input"),
                        placeholder = { Text("E.g., I stood straight during meetings today and felt highly energetic.") },
                        textStyle = MaterialTheme.typography.bodyMedium
                    )
                }
            }
        }

        // Static Guidelines section featuring detailed instructions
        item {
            Text(
                text = "Natural Appearance & Posture Guides",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(vertical = 4.dp)
            )
        }

        items(WorkoutCatalog.selfCareHabits) { habit ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { displayTipDetail = habit }
                    .testTag("detail_card_${habit.title.replace(" ", "_").lowercase()}"),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    val habitIcon = when (habit.category) {
                        "Posture Alignment" -> Icons.Filled.AccessibilityNew
                        "Appearance & Self-Care" -> Icons.Filled.ContentCut
                        "Healthy Habits" -> Icons.Filled.LocalActivity
                        "Lifestyle & Sleep" -> Icons.Filled.BrightnessMedium
                        "Appearance & Posture" -> Icons.Filled.Portrait
                        else -> Icons.Filled.ThumbUp
                    }

                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .background(
                                color = MaterialTheme.colorScheme.primaryContainer,
                                shape = MaterialTheme.shapes.small
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = habitIcon,
                            contentDescription = habit.category,
                            tint = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = habit.title,
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = habit.category,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Medium
                        )
                    }

                    Icon(
                        imageVector = Icons.Filled.ChevronRight,
                        contentDescription = "Read guide",
                        tint = MaterialTheme.colorScheme.outline
                    )
                }
            }
        }
    }

    // Detail modal for guidelines
    displayTipDetail?.let { tip ->
        AlertDialog(
            onDismissRequest = { displayTipDetail = null },
            confirmButton = {
                Button(onClick = { displayTipDetail = null }) {
                    Text("Got it")
                }
            },
            title = {
                Text(
                    text = tip.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = tip.category.uppercase(),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold
                    )
                    
                    Text(
                        text = tip.description,
                        style = MaterialTheme.typography.bodyMedium,
                        lineHeight = 20.sp
                    )
                    
                    Divider()
                    
                    Text(
                        text = "Actionable Steps:",
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    tip.cues.forEach { step ->
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Star,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.tertiary,
                                modifier = Modifier
                                    .size(16.dp)
                                    .padding(top = 2.dp)
                            )
                            Text(
                                text = step,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            },
            modifier = Modifier.testTag("guideline_dialog")
        )
    }
}

@Composable
fun HabitCheckItem(
    title: String,
    isChecked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    tag: String
) {
    Surface(
        onClick = { onCheckedChange(!isChecked) },
        modifier = Modifier
            .fillMaxWidth()
            .testTag(tag),
        shape = MaterialTheme.shapes.small,
        color = if (isChecked) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f) else Color.Transparent
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .background(
                        color = if (isChecked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                        shape = MaterialTheme.shapes.small
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = if (isChecked) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(18.dp)
                )
            }

            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = if (isChecked) FontWeight.Bold else FontWeight.Normal,
                modifier = Modifier.weight(1f)
            )

            Checkbox(
                checked = isChecked,
                onCheckedChange = { onCheckedChange(it) },
                colors = CheckboxDefaults.colors(
                    checkedColor = MaterialTheme.colorScheme.primary
                )
            )
        }
    }
}
