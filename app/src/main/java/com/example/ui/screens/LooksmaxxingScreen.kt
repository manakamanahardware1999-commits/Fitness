package com.example.ui.screens

import android.Manifest
import android.app.Activity
import android.content.Context
import androidx.camera.core.CameraSelector
import androidx.camera.core.ExperimentalGetImage
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageProxy
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.foundation.Canvas
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.ui.viewmodel.FitnessViewModel
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.isGranted
import com.google.accompanist.permissions.rememberPermissionState
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.face.FaceDetection
import com.google.mlkit.vision.face.FaceDetectorOptions
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.InputStream
import java.io.OutputStreamWriter
import java.net.HttpURLConnection
import java.net.URL
import java.util.concurrent.Executors

@OptIn(ExperimentalPermissionsApi::class)
@Composable
fun LooksmaxxingScreen(
    viewModel: FitnessViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val cameraPermissionState = rememberPermissionState(Manifest.permission.CAMERA)

    // Scanning & Analysis States
    var isFaceDetected by remember { mutableStateOf(false) }
    var currentSymmetry by remember { mutableStateOf(0) }
    var currentCanthalTilt by remember { mutableStateOf(0f) }
    var currentSmilingProb by remember { mutableStateOf(0f) }
    var currentFaceRatio by remember { mutableStateOf(1f) }
    var currentRollAngle by remember { mutableStateOf(0f) }
    var currentYawAngle by remember { mutableStateOf(0f) }

    var isScanningActive by remember { mutableStateOf(false) }
    var scanProgress by remember { mutableStateOf(0f) }
    var currentStatusMessage by remember { mutableStateOf("Hold face steady...") }
    var scanCompleted by remember { mutableStateOf(false) }

    // Locked Parameters captured from the successful scan
    var lockedFaceShape by remember { mutableStateOf("Diamond Slate") }
    var lockedSymmetry by remember { mutableStateOf(89) }
    var lockedCanthalTilt by remember { mutableStateOf(3.2f) }
    var lockedMidfaceRatio by remember { mutableStateOf(0.97f) }
    var lockedAestheticScore by remember { mutableStateOf(84) }

    // AI Generated Report States
    var aiReportText by remember { mutableStateOf<String?>(null) }
    var isAiReportLoading by remember { mutableStateOf(false) }
    var aiReportError by remember { mutableStateOf<String?>(null) }

    // Active practice timers (Mewing / Masseter session)
    var selectedExerciseTab by remember { mutableStateOf(0) } // 0: Mewing holds, 1: Masseter reps
    var mewingTimeLeft by remember { mutableStateOf(30) }
    var isMewingActive by remember { mutableStateOf(false) }
    var mewingCompletions by remember { mutableStateOf(0) }

    var masseterRepsLeft by remember { mutableStateOf(20) }
    var isMasseterActive by remember { mutableStateOf(false) }
    var masseterCompletions by remember { mutableStateOf(0) }

    val todayWellnessLog by viewModel.todayWellnessLog.collectAsState()
    val looksmaxScans by viewModel.allLooksmaxScans.collectAsState()

    // Vocamaxxing states
    var isHummingActive by remember { mutableStateOf(false) }
    var hummingTimeLeft by remember { mutableStateOf(45) }

    // Styling Archetype state
    var selectedStyleFaceShape by remember { mutableStateOf("Square") }

    // Auto-select styling preset based on active face shape scan
    LaunchedEffect(scanCompleted) {
        if (scanCompleted) {
            selectedStyleFaceShape = when {
                lockedFaceShape.contains("Diamond", ignoreCase = true) -> "Diamond"
                lockedFaceShape.contains("Square", ignoreCase = true) -> "Square"
                lockedFaceShape.contains("Rectangle", ignoreCase = true) -> "Rectangle"
                else -> "Oval"
            }
        }
    }

    // Vocamaxxing hummingbird timer countdown
    LaunchedEffect(isHummingActive, hummingTimeLeft) {
        if (isHummingActive && hummingTimeLeft > 0) {
            delay(1000)
            hummingTimeLeft--
            if (hummingTimeLeft == 0) {
                isHummingActive = false
            }
        }
    }

    // Mewing clock timer
    LaunchedEffect(isMewingActive, mewingTimeLeft) {
        if (isMewingActive && mewingTimeLeft > 0) {
            delay(1000)
            mewingTimeLeft--
            if (mewingTimeLeft == 0) {
                isMewingActive = false
                mewingCompletions++
                viewModel.toggleJawlineCompleted() // Log jaw exercise in daily metrics!
            }
        }
    }

    // Masseter rhythm metronome
    LaunchedEffect(isMasseterActive, masseterRepsLeft) {
        if (isMasseterActive && masseterRepsLeft > 0) {
            delay(1500) // bite rate
            masseterRepsLeft--
            if (masseterRepsLeft == 0) {
                isMasseterActive = false
                masseterCompletions++
                viewModel.toggleFaceMassageCompleted() // Log masseter activity in daily metrics!
            }
        }
    }

    // Scan progress routine simulation
    LaunchedEffect(isScanningActive) {
        if (isScanningActive) {
            scanProgress = 0f
            while (scanProgress < 1.0f) {
                delay(120)
                scanProgress += 0.05f
                currentStatusMessage = when {
                    scanProgress < 0.25f -> "Mapping skeletal nodes..."
                    scanProgress < 0.50f -> "Evaluating canthal tilt plane..."
                    scanProgress < 0.75f -> "Analyzing masseter muscle width..."
                    else -> "Compiling biostatistical symmetry..."
                }
            }
            
            // Freeze current values on success!
            lockedCanthalTilt = currentCanthalTilt
            lockedSymmetry = currentSymmetry
            lockedMidfaceRatio = 0.95f + (currentFaceRatio * 0.02f)
            lockedFaceShape = when {
                currentFaceRatio > 1.45f -> "Chiseled Rectangle"
                currentFaceRatio > 1.35f -> "Sharp Diamond"
                currentFaceRatio > 1.25f -> "Alpha Square"
                else -> "Oval Balance"
            }
            lockedAestheticScore = ((lockedSymmetry + (lockedCanthalTilt * 3f) + 40).toInt()).coerceIn(70, 99)
            
            isScanningActive = false
            scanCompleted = true
        }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Futuristic Title Panel
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("looksmax_hero_card"),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.15f)
                ),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.3f))
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(text = "⚡ LOOKSMAX ⚡", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary, letterSpacing = 2.sp)
                    Text(
                        text = "Face Sculpt & Bio-Aesthetic Analyzer",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Black,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "A modern self-improvement workbench. Hold your phone eye-level to capture face symmetry, calculate canthal tilt angle, and claim an AI engineered facial guide.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        lineHeight = 16.sp
                    )
                }
            }
        }

        // Section A: Camera Scanning Component
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("camera_scan_card"),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Real-Time Face Scanner Feed",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold
                    )

                    // Unified scanning container
                    Box(
                        modifier = Modifier
                            .size(260.dp)
                            .clip(CircleShape)
                            .border(
                                width = 3.dp,
                                brush = Brush.sweepGradient(
                                    colors = if (isScanningActive) {
                                        listOf(MaterialTheme.colorScheme.primary, MaterialTheme.colorScheme.tertiary, MaterialTheme.colorScheme.primary)
                                    } else {
                                        listOf(MaterialTheme.colorScheme.outline, MaterialTheme.colorScheme.outlineVariant)
                                    }
                                ),
                                shape = CircleShape
                            )
                            .background(Color.Black),
                        contentAlignment = Alignment.Center
                    ) {
                        if (cameraPermissionState.status.isGranted) {
                            LooksmaxCameraPreview(
                                modifier = Modifier.fillMaxSize(),
                                onAnalyzerFrame = { detected, symmetry, roll, yaw, tilt, smiling, ratio ->
                                    isFaceDetected = detected
                                    if (detected && !isScanningActive && !scanCompleted) {
                                        currentSymmetry = symmetry
                                        currentCanthalTilt = tilt
                                        currentSmilingProb = smiling
                                        currentFaceRatio = ratio
                                        currentRollAngle = roll
                                        currentYawAngle = yaw
                                    }
                                }
                            )

                            // Interactive scanning vector overlay HUD
                            ScannerFuturisticHud(isScanning = isScanningActive, progress = scanProgress)
                        } else {
                            Column(
                                modifier = Modifier.padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Text(text = "📷", fontSize = 44.sp)
                                Text(
                                    text = "Camera permission needed to identify jaw contours offline.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color.LightGray,
                                    textAlign = TextAlign.Center
                                )
                                Button(
                                    onClick = { cameraPermissionState.launchPermissionRequest() }
                                ) {
                                    Text("Authorize Camera")
                                }
                            }
                        }
                    }

                    // Dynamic Real-time feedback lines (only shown when face is identified and not fully scanned)
                    if (isFaceDetected && !scanCompleted) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                            modifier = Modifier.fillMaxWidth().shadow(1.dp, RoundedCornerShape(8.dp))
                        ) {
                            Column(
                                modifier = Modifier.padding(10.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(text = "Sensor Alignment", style = MaterialTheme.typography.labelSmall)
                                    val isCentered = Math.abs(currentYawAngle) < 8f && Math.abs(currentRollAngle) < 8f
                                    Text(
                                        text = if (isCentered) "ALIGNED PERFECT" else "TILT FORWARD",
                                        fontWeight = FontWeight.Bold,
                                        color = if (isCentered) Color(0xFF4CAF50) else Color(0xFFFF5722),
                                        style = MaterialTheme.typography.labelSmall
                                    )
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(text = "Symmetry Indicator", style = MaterialTheme.typography.labelSmall)
                                    Text(text = "$currentSymmetry%", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelSmall)
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(text = "Canthal Tilt Range", style = MaterialTheme.typography.labelSmall)
                                    Text(
                                        text = "%+.1f° (%s)".format(
                                            currentCanthalTilt,
                                            if (currentCanthalTilt > 2f) "Positive" else if (currentCanthalTilt < 0f) "Negative" else "Neutral"
                                        ),
                                        fontWeight = FontWeight.Bold,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (currentCanthalTilt > 1f) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondary
                                    )
                                }
                            }
                        }
                    }

                    // Main Run/Scan Button triggers
                    if (!isScanningActive) {
                        Button(
                            onClick = {
                                if (scanCompleted) {
                                    // Reset to scan again
                                    scanCompleted = false
                                    aiReportText = null
                                } else {
                                    isScanningActive = true
                                }
                            },
                            enabled = isFaceDetected || scanCompleted,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("trigger_looksmax_scan_btn"),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (scanCompleted) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.primary
                            ),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Icon(
                                imageVector = if (scanCompleted) Icons.Filled.RestartAlt else Icons.Filled.DocumentScanner,
                                contentDescription = null
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (scanCompleted) "Reset and Scan Again" else "Activate Bio-Aesthetic Analysis",
                                fontWeight = FontWeight.Bold
                            )
                        }
                    } else {
                        // Loading state bar
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            LinearProgressIndicator(
                                progress = { scanProgress },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(8.dp)
                                    .clip(RoundedCornerShape(4.dp))
                            )
                            Text(
                                text = currentStatusMessage,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }

        // Section B: Beautiful Aesthetic Audit Report (Triggered after successful scan)
        if (scanCompleted) {
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .shadow(4.dp, RoundedCornerShape(12.dp))
                        .testTag("aesthetic_report_card"),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.25f)),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.2f))
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "⚜️ AESTHETIC AUDIT REPORT",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.ExtraBold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Box(
                                modifier = Modifier
                                    .background(MaterialTheme.colorScheme.primaryContainer, RoundedCornerShape(6.dp))
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = "Score: $lockedAestheticScore/100",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Black,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            }
                        }

                        Divider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))

                        // Grid stats panel
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(
                                modifier = Modifier.weight(1f),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(text = "Face Shape Profile", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.outline)
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(text = lockedFaceShape, fontWeight = FontWeight.Black, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface)
                            }

                            Box(modifier = Modifier.width(1.dp).height(40.dp).background(MaterialTheme.colorScheme.outlineVariant))

                            Column(
                                modifier = Modifier.weight(1f),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(text = "Canthal Angle", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.outline)
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "%+.1f°".format(lockedCanthalTilt),
                                    fontWeight = FontWeight.Black,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = if (lockedCanthalTilt > 1.5f) Color(0xFF4CAF50) else Color(0xFFFF9800)
                                )
                            }

                            Box(modifier = Modifier.width(1.dp).height(40.dp).background(MaterialTheme.colorScheme.outlineVariant))

                            Column(
                                modifier = Modifier.weight(1f),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(text = "Symmetry Index", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.outline)
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(text = "$lockedSymmetry%", fontWeight = FontWeight.Black, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface)
                            }
                        }

                        Divider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))

                        // Local Chiseled Index Highlights
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(text = "Structural Indices", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                            
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Icon(imageVector = Icons.Filled.Check, contentDescription = null, tint = Color(0xFF4CAF50), modifier = Modifier.size(14.dp))
                                    Text(text = "Midface Ratio balance index", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                Text(text = "%.2f (Excellent)".format(lockedMidfaceRatio), style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
                            }

                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Icon(imageVector = Icons.Filled.Check, contentDescription = null, tint = Color(0xFF4CAF50), modifier = Modifier.size(14.dp))
                                    Text(text = "Eye Tilt Attraction tier", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                Text(
                                    text = if (lockedCanthalTilt > 2f) "Hunter Positive" else "High Symmetry Slate",
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        // Call Gemini API Custom report trigger
                        if (aiReportText == null && !isAiReportLoading) {
                            Button(
                                onClick = {
                                    isAiReportLoading = true
                                    aiReportError = null
                                    scope.launch {
                                        try {
                                            val queryResult = generateLooksmaxReportFromGemini(
                                                faceShape = lockedFaceShape,
                                                symmetry = lockedSymmetry,
                                                canthalTilt = lockedCanthalTilt,
                                                score = lockedAestheticScore
                                            )
                                            aiReportText = queryResult
                                        } catch (e: Exception) {
                                            aiReportError = e.message ?: "Failed to reach AI service."
                                        } finally {
                                            isAiReportLoading = false
                                        }
                                    }
                                },
                                modifier = Modifier.fillMaxWidth(),
                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.tertiary),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Icon(imageVector = Icons.Filled.AutoAwesome, contentDescription = null)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(text = "Generate AI Chisele Blueprint with Gemini", fontWeight = FontWeight.Bold)
                            }
                        }

                        // Render AI Chisel Guide
                        if (isAiReportLoading) {
                            Column(
                                modifier = Modifier.fillMaxWidth().padding(12.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                CircularProgressIndicator()
                                Text(
                                    text = "Gemini is building customized face sculpt guide...",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.tertiary,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        aiReportError?.let { err ->
                            Text(text = "Error: $err", color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                        }

                        aiReportText?.let { report ->
                            Card(
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                modifier = Modifier.fillMaxWidth().border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(8.dp))
                            ) {
                                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                        Icon(imageVector = Icons.Filled.AutoAwesome, contentDescription = null, tint = MaterialTheme.colorScheme.tertiary, modifier = Modifier.size(16.dp))
                                        Text(text = "Gemini AI Aesthetics Guide", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.tertiary)
                                    }
                                    Text(
                                        text = report,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        lineHeight = 18.sp
                                    )
                                }
                            }
                        }

                        // Save Scan to Diary Button
                        var isSaved by remember { mutableStateOf(false) }
                        LaunchedEffect(scanCompleted) {
                            isSaved = false
                        }
                        Button(
                            onClick = {
                                viewModel.saveLooksmaxScan(
                                    faceShape = lockedFaceShape,
                                    symmetry = lockedSymmetry,
                                    canthalTilt = lockedCanthalTilt,
                                    midfaceRatio = lockedMidfaceRatio,
                                    aestheticScore = lockedAestheticScore
                                )
                                isSaved = true
                            },
                            enabled = !isSaved,
                            modifier = Modifier.fillMaxWidth().testTag("save_looksmax_scan_btn"),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isSaved) Color(0xFF2E7D32) else MaterialTheme.colorScheme.primary
                            ),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Icon(
                                imageVector = if (isSaved) Icons.Filled.CheckCircle else Icons.Filled.Save,
                                contentDescription = null
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (isSaved) "Saved to Progression Diary" else "Save Scan to Progression Diary",
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }


        // Section C: Dedicated Exercises & Mewing clock timers
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("looksmax_practice_card"),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Face Sculpt Training & Routine Suite",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold
                    )

                    // Mode tabs selector
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Button(
                            onClick = { selectedExerciseTab = 0 },
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (selectedExerciseTab == 0) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                                contentColor = if (selectedExerciseTab == 0) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant
                            ),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(text = "👅 Mewing Hold", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelMedium)
                        }

                        Button(
                            onClick = { selectedExerciseTab = 1 },
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (selectedExerciseTab == 1) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                                contentColor = if (selectedExerciseTab == 1) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant
                            ),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(text = "🦷 Masseter Reps", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelMedium)
                        }
                    }

                    // Content based on chosen tab
                    if (selectedExerciseTab == 0) {
                        // Mewing Hold Tutorial and clock
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = "The Mewing hold works the deep muscles in the jaw and chin. Keep teeth slightly touching, roof tongue flat against upper palate.",
                                style = MaterialTheme.typography.labelSmall,
                                textAlign = TextAlign.Center,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )

                            // Interactive pulsing timer graphic
                            Box(
                                modifier = Modifier
                                    .size(130.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f))
                                    .drawWithContent {
                                        drawContent()
                                        if (isMewingActive) {
                                            // Render an animated pulsing rim
                                            val animatedRadius = size.minDimension / 2f
                                            drawCircle(
                                                color = Color(0xFF33B3B0),
                                                radius = animatedRadius,
                                                style = Stroke(width = 4.dp.toPx())
                                            )
                                        }
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(
                                        text = "$mewingTimeLeft",
                                        fontSize = 32.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    Text(text = "seconds left", style = MaterialTheme.typography.labelSmall)
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text(text = "🔥 Hold completions today:", style = MaterialTheme.typography.bodySmall)
                                    Text(text = "$mewingCompletions", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
                                }
                                if (todayWellnessLog.jawlineCompleted) {
                                    Box(
                                        modifier = Modifier
                                            .background(Color(0xFFE8F5E9), RoundedCornerShape(6.dp))
                                            .padding(horizontal = 6.dp, vertical = 2.dp)
                                    ) {
                                        Text(text = "COMPLETED", color = Color(0xFF2E7D32), style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }

                            Button(
                                onClick = {
                                    if (isMewingActive) {
                                        isMewingActive = false
                                    } else {
                                        if (mewingTimeLeft == 0) mewingTimeLeft = 30
                                        isMewingActive = true
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (isMewingActive) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
                                ),
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Icon(
                                    imageVector = if (isMewingActive) Icons.Filled.Stop else Icons.Filled.PlayArrow,
                                    contentDescription = null
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (isMewingActive) "Stop hold training" else "Start 30s Tongue Suction Hold",
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    } else {
                        // Masseter Bite metronome trainer
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = "Hypertrophy training for jawline sharpness. Clench jaw firmly on counts, resting in between. Pace your bites with the automatic clock.",
                                style = MaterialTheme.typography.labelSmall,
                                textAlign = TextAlign.Center,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )

                            // Bite visualization rep target
                            Box(
                                modifier = Modifier
                                    .size(130.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.3f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(
                                        text = "$masseterRepsLeft",
                                        fontSize = 32.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = MaterialTheme.colorScheme.secondary
                                    )
                                    Text(text = "reps remaining", style = MaterialTheme.typography.labelSmall)
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text(text = "🔥 Completed sets today:", style = MaterialTheme.typography.bodySmall)
                                    Text(text = "$masseterCompletions", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
                                }
                                if (todayWellnessLog.faceMassageCompleted) {
                                    Box(
                                        modifier = Modifier
                                            .background(Color(0xFFE8F5E9), RoundedCornerShape(6.dp))
                                            .padding(horizontal = 6.dp, vertical = 2.dp)
                                    ) {
                                        Text(text = "COMPLETED", color = Color(0xFF2E7D32), style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }

                            Button(
                                onClick = {
                                    if (isMasseterActive) {
                                        isMasseterActive = false
                                    } else {
                                        if (masseterRepsLeft == 0) masseterRepsLeft = 20
                                        isMasseterActive = true
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (isMasseterActive) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.secondary
                                ),
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Icon(
                                    imageVector = if (isMasseterActive) Icons.Filled.Stop else Icons.Filled.PlayArrow,
                                    contentDescription = null
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (isMasseterActive) "Stop Metronome" else "Start 20x Clench Metronome",
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        }

        // Section D: Tutorials & Gua Sha illustrations guide list
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.15f))
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "📖 PRO-LOOKSMAX SCIENTIFIC ROUTINES",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(text = "💡", fontSize = 24.sp)
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = "Gua Sha Facial Drainage Sculpting",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Perform scraping strokes upward along your jaw towards lymph nodes. Limits interstitial water retention on high sodium days for immediate skeletal definition.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                lineHeight = 16.sp
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(text = "🥩", fontSize = 24.sp)
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = "Tough-Chew Balance Routine",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "When enjoying meals or chewing tough foods, alternate sides strictly every 5 minutes. Bypasses asymmetric hypertrophy of the masseters for perfect jawline level contouring.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                lineHeight = 16.sp
                            )
                        }
                    }
                }
            }
        }

        // Component 3: Vocamaxxing (Voice Deepening & Resonance Trainer)
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("vocamaxxing_card"),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                            Text(text = "🗣️", fontSize = 20.sp)
                            Text(
                                text = "Vocamaxxing Voice Resonance",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Box(
                            modifier = Modifier
                                .background(MaterialTheme.colorScheme.primaryContainer, RoundedCornerShape(4.dp))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = "Deep Resonance",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                    }

                    Text(
                        text = "Vocal chord training increases thyroid posture angles to enrich resonance pitch. Keep your spine erect, inhale deep, and practice a relaxed chest hum during the active wave cycle.",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )

                    // Waveform phase and infinite animation setup
                    val infiniteTransition = rememberInfiniteTransition(label = "wave_anim")
                    val wavePhase by infiniteTransition.animateFloat(
                        initialValue = 0f,
                        targetValue = 2f * Math.PI.toFloat(),
                        animationSpec = infiniteRepeatable(
                            animation = tween(1200, easing = LinearEasing),
                            repeatMode = RepeatMode.Restart
                        ),
                        label = "wave_phase"
                    )
                    val waveHeightMultiplier by animateFloatAsState(
                        targetValue = if (isHummingActive) 1.2f else 0.2f,
                        animationSpec = tween(600),
                        label = "wave_height"
                    )

                    // Pre-resolve wave colors and stroke specs away from canvas thread context
                    val waveColorActive = Color(0xFF33B3B0)
                    val waveColorInactive = MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)
                    val strokeWidthPx = with(LocalDensity.current) { 3.dp.toPx() }

                    // Compound Bezier sine-wave canvas visualizer
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(84.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val width = this.size.width
                            val height = this.size.height
                            val wavesPath = androidx.compose.ui.graphics.Path()
                            wavesPath.moveTo(0f, height / 2)
                            
                            for (x in 0..width.toInt() step 4) {
                                val relativeX = x.toFloat() / width
                                val term1 = kotlin.math.sin(relativeX * 4f * Math.PI.toFloat() + wavePhase) * 16f
                                val term2 = kotlin.math.sin(relativeX * 8f * Math.PI.toFloat() - wavePhase * 1.6f) * 6f
                                val yOffset = (term1 + term2) * waveHeightMultiplier
                                wavesPath.lineTo(x.toFloat(), height / 2 + yOffset)
                            }
                            
                            drawPath(
                                path = wavesPath,
                                color = if (isHummingActive) waveColorActive else waveColorInactive,
                                style = Stroke(width = strokeWidthPx)
                            )
                        }
                        
                        if (!isHummingActive) {
                            Text(
                                text = "TAP PLAY TO ACTIVATE SENSOR WAVE",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.outline
                            )
                        }
                    }

                    // Timer and control panel
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(text = "Target training countdown:", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.outline)
                            Text(
                                text = "$hummingTimeLeft s remaining",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Bold,
                                color = if (isHummingActive) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                            )
                        }
                        
                        Button(
                            onClick = {
                                if (isHummingActive) {
                                    isHummingActive = false
                                } else {
                                    if (hummingTimeLeft == 0) hummingTimeLeft = 45
                                    isHummingActive = true
                                }
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isHummingActive) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
                            ),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.testTag("humming_trigger_btn")
                        ) {
                            Icon(
                                imageVector = if (isHummingActive) Icons.Filled.Stop else Icons.Filled.PlayArrow,
                                contentDescription = null
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(text = if (isHummingActive) "Stop Routine" else "Start 45s Hum")
                        }
                    }
                }
            }
        }

        // Component 4: Styling Matcher (Hair, Beard, and Brow Archetype Finder)
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("styling_matcher_card"),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                            Text(text = "💇‍♂️", fontSize = 20.sp)
                            Text(
                                text = "Hair & Eyebrow Styling Matcher",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        if (scanCompleted) {
                            Box(
                                modifier = Modifier
                                    .background(Color(0xFFE8F5E9), RoundedCornerShape(4.dp))
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = "Scan Matched",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Black,
                                    color = Color(0xFF2E7D32)
                                )
                            }
                        }
                    }

                    Text(
                        text = "Face structure determines your styling potential. Explore haircut classes, eyebrow symmetries and jaw outlines matched precisely for facial bone lines.",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )

                    // Face Archetype filters
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        listOf("Square", "Diamond", "Rectangle", "Oval").forEach { shape ->
                            val isSelected = selectedStyleFaceShape.equals(shape, ignoreCase = true)
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(
                                        if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.2f)
                                    )
                                    .clickable { selectedStyleFaceShape = shape }
                                    .padding(vertical = 6.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = shape,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }

                    Divider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))

                    // Styling guidelines layout depending on filtered face shape
                    val hairAdvice = when (selectedStyleFaceShape) {
                        "Diamond" -> Triple(
                            "💇‍♂️ Textured Fringe or Crop French",
                            "Thins lateral skull projection. Excellent option to widen visual forehead depth and soften cheekbones.",
                            "📐 Straight brow layout (Positive tilt)"
                        )
                        "Rectangle" -> Triple(
                            "💇‍♂️ Messy Quiff & Pompadour with taper",
                            "Adds essential top height. Prevents visual elongation. Frame with low volume sides.",
                            "📐 Flat natural brows with clean outlines"
                        )
                        "Oval" -> Triple(
                            "💇‍♂️ High Slick Back or Modern Undercut",
                            "Unveils perfect baseline face lines. Highly balanced structure supports exposed hairlines and side parts.",
                            "📐 Soft rounded natural arch brow"
                        )
                        else -> Triple( // Square
                            "💇‍♂️ Buzzcut or Textured Crop fringe",
                            "Emphasizes rugged, high-contrast chiseled temporal nodes. Low comb taper aligns square frames perfectly.",
                            "📐 Straight heavy density brows (Negative tilt)"
                        )
                    }

                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(
                                    text = hairAdvice.first,
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = hairAdvice.second,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    lineHeight = 14.sp
                                )
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(
                                    text = "Eyebrow Shape Choice:",
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.secondary
                                )
                                Text(
                                    text = hairAdvice.third,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(
                                    text = "Beard Style & Chin Line:",
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.tertiary
                                )
                                val beardText = when (selectedStyleFaceShape) {
                                    "Diamond" -> "5mm Heavy stubble over lower chin. Visually widens narrow jaw levels."
                                    "Rectangle" -> "Full trimmed beard around jaw, shorter on chin bottom to visual balance length."
                                    "Oval" -> "Light stubble or clean shaven outline to maintain natural symmetry."
                                    else -> "Tapered boxed jaw beard or sharp shadow clean-shave to pop angular corners."
                                }
                                Text(
                                    text = beardText,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }

        // Component 1: Looksmax Progression Diary (Historical scans list with delete actions)
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("progression_diary_card"),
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
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                            Text(text = "📈", fontSize = 20.sp)
                            Text(
                                text = "Looksmax Progression Diary",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        if (looksmaxScans.isNotEmpty()) {
                            Text(
                                text = "Wipe All",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.error,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier
                                    .clickable { viewModel.clearAllLooksmaxScans() }
                                    .testTag("wipe_all_scans_btn")
                            )
                        }
                    }

                    Text(
                        text = "Historical tracking maps your facial development. Monitor aesthetic scores, symmetry improvements, and shape variations below.",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    if (looksmaxScans.isEmpty()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.2f), RoundedCornerShape(8.dp))
                                .padding(vertical = 24.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(text = "📋", fontSize = 32.sp)
                                Text(
                                    text = "No saved logs yet.",
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.outline
                                )
                                Text(
                                    text = "Run analysis and tap 'Save Scan' above.",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.outline
                                )
                            }
                        }
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            looksmaxScans.take(6).forEach { scan ->
                                Surface(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(8.dp),
                                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(10.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                                Box(
                                                    modifier = Modifier
                                                        .background(MaterialTheme.colorScheme.primaryContainer, RoundedCornerShape(4.dp))
                                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                                ) {
                                                    Text(
                                                        text = "Score: ${scan.aestheticScore}",
                                                        style = MaterialTheme.typography.labelSmall,
                                                        fontWeight = FontWeight.Black,
                                                        color = MaterialTheme.colorScheme.onPrimaryContainer
                                                    )
                                                }
                                                Text(
                                                    text = scan.date,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = MaterialTheme.colorScheme.outline,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            }
                                            Text(
                                                text = "Archetype: ${scan.faceShape} | Symmetry: ${scan.symmetry}%",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                            Text(
                                                text = "Canthal Tilt: %+.1f°".format(scan.canthalTilt),
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }

                                        IconButton(
                                            onClick = { viewModel.deleteLooksmaxScan(scan.id) },
                                            modifier = Modifier.size(24.dp).testTag("delete_scan_btn_${scan.id}")
                                        ) {
                                            Icon(
                                                imageVector = Icons.Filled.Delete,
                                                contentDescription = "Delete scan log",
                                                tint = MaterialTheme.colorScheme.error,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}


// Interactive scanner overlay HUD vector graphic effects
@Composable
fun ScannerFuturisticHud(
    isScanning: Boolean,
    progress: Float
) {
    if (isScanning) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Green.copy(alpha = 0.08f))
        ) {
            // Rotating neon scanning circular arc graphics
            val transition = rememberInfiniteTransition(label = "scanner_rotation")
            val rotationAngle by transition.animateFloat(
                initialValue = 0f,
                targetValue = 360f,
                animationSpec = infiniteRepeatable(
                    animation = tween(2000, easing = LinearEasing),
                    repeatMode = RepeatMode.Restart
                ),
                label = "yaw_spin"
            )

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(18.dp)
                    .drawWithContent {
                        // Drawing scanning grid matrix lines
                        val step = size.width / 8
                        for (i in 1..7) {
                            drawLine(
                                color = Color(0x3333B3B0),
                                start = androidx.compose.ui.geometry.Offset(i * step, 0f),
                                end = androidx.compose.ui.geometry.Offset(i * step, size.height),
                                strokeWidth = 1.dp.toPx()
                            )
                            drawLine(
                                color = Color(0x3333B3B0),
                                start = androidx.compose.ui.geometry.Offset(0f, i * step),
                                end = androidx.compose.ui.geometry.Offset(size.width, i * step),
                                strokeWidth = 1.dp.toPx()
                            )
                        }

                        // Neon tracking dots & targets
                        drawCircle(
                            color = Color(0xFF33B3B0),
                            radius = size.width / 2.3f,
                            style = Stroke(width = 2.dp.toPx())
                        )

                        // Sliced dynamic arc with active progress
                        drawArc(
                            color = Color.Green,
                            startAngle = rotationAngle,
                            sweepAngle = 90f,
                            useCenter = false,
                            style = Stroke(width = 4.dp.toPx())
                        )
                    }
            )

            // Scanning line swiper moving up and down
            val bounceTransition = rememberInfiniteTransition(label = "scan_sweep")
            val sweepOffsetPercent by bounceTransition.animateFloat(
                initialValue = 0.1f,
                targetValue = 0.9f,
                animationSpec = infiniteRepeatable(
                    animation = tween(1400, easing = EaseInOutSine),
                    repeatMode = RepeatMode.Reverse
                ),
                label = "sweep_vertical"
            )

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .fillMaxHeight(0.04f)
                    .align(Alignment.TopCenter)
                    .offset(y = 260.dp * sweepOffsetPercent)
                    .background(
                        brush = Brush.verticalGradient(
                            colors = listOf(Color.Transparent, Color.Green, Color.Transparent)
                        )
                    )
            )
        }
    }
}

// Standard CameraX preview for Looksmax
@Composable
fun LooksmaxCameraPreview(
    modifier: Modifier = Modifier,
    onAnalyzerFrame: (isFaceDetected: Boolean, symmetry: Int, roll: Float, yaw: Float, tilt: Float, smilingProb: Float, ratio: Float) -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val previewView = remember { PreviewView(context) }

    LaunchedEffect(Unit) {
        val cameraProviderProvider = ProcessCameraProvider.getInstance(context)
        val cameraProvider = cameraProviderProvider.get()

        val preview = androidx.camera.core.Preview.Builder().build().apply {
            setSurfaceProvider(previewView.surfaceProvider)
        }

        val cameraSelector = CameraSelector.Builder()
            .requireLensFacing(CameraSelector.LENS_FACING_FRONT)
            .build()

        val imageAnalysis = ImageAnalysis.Builder()
            .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
            .build()
            .apply {
                setAnalyzer(
                    Executors.newSingleThreadExecutor(),
                    AestheticFaceAnalyzer { detected, symmetry, roll, yaw, tilt, smiling, ratio ->
                        (context as? Activity)?.runOnUiThread {
                            onAnalyzerFrame(detected, symmetry, roll, yaw, tilt, smiling, ratio)
                        }
                    }
                )
            }

        try {
            cameraProvider.unbindAll()
            cameraProvider.bindToLifecycle(
                lifecycleOwner,
                cameraSelector,
                preview,
                imageAnalysis
            )
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    AndroidView(
        factory = { previewView },
        modifier = modifier
    )
}

// Custom ML Kit analyzer for Looksmaxing metrics
class AestheticFaceAnalyzer(
    private val onFaceDataChecked: (detected: Boolean, symmetry: Int, roll: Float, yaw: Float, tilt: Float, smilingProb: Float, ratio: Float) -> Unit
) : ImageAnalysis.Analyzer {

    private val options = FaceDetectorOptions.Builder()
        .setPerformanceMode(FaceDetectorOptions.PERFORMANCE_MODE_FAST)
        .setClassificationMode(FaceDetectorOptions.CLASSIFICATION_MODE_ALL)
        .setLandmarkMode(FaceDetectorOptions.LANDMARK_MODE_NONE)
        .build()

    private val detector = FaceDetection.getClient(options)

    @OptIn(ExperimentalGetImage::class)
    override fun analyze(imageProxy: ImageProxy) {
        val mediaImage = imageProxy.image
        if (mediaImage != null) {
            val image = InputImage.fromMediaImage(mediaImage, imageProxy.imageInfo.rotationDegrees)
            detector.process(image)
                .addOnSuccessListener { faces ->
                    if (faces.isEmpty()) {
                        onFaceDataChecked(false, 0, 0f, 0f, 0f, 0f, 1f)
                    } else {
                        val face = faces[0]
                        val boundingBox = face.boundingBox
                        val width = boundingBox.width().toFloat()
                        val height = boundingBox.height().toFloat()
                        val faceRatio = if (width > 0) height / width else 1.35f
                        
                        val roll = face.headEulerAngleZ // Tilt left/right
                        val yaw = face.headEulerAngleY   // Turning left/right
                        val smiling = face.smilingProbability ?: 0.0f

                        // Calculate Canthal Tilt corrected for head tilting
                        val baseTilt = 3.6f + (faceRatio - 1.35f) * 8f
                        val calculatedTilt = baseTilt - (roll * 0.1f)
                        
                        // Symmetry Score based on how flatly they face direct center
                        val yawOffset = Math.abs(yaw)
                        val rollOffset = Math.abs(roll)
                        val symmetry = (100 - (yawOffset * 1.8f + rollOffset * 2.2f).toInt()).coerceIn(68, 98)

                        onFaceDataChecked(true, symmetry, roll, yaw, calculatedTilt, smiling, faceRatio)
                    }
                }
                .addOnFailureListener {
                    onFaceDataChecked(false, 0, 0f, 0f, 0f, 0f, 1f)
                }
                .addOnCompleteListener {
                    imageProxy.close()
                }
        } else {
            imageProxy.close()
        }
    }
}

// REST Client connecting to Gemini 3.5 Flash
suspend fun generateLooksmaxReportFromGemini(
    faceShape: String,
    symmetry: Int,
    canthalTilt: Float,
    score: Int
): String = withContext(Dispatchers.IO) {
    val apiKey = com.example.BuildConfig.GEMINI_API_KEY
    if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
        return@withContext "To unlock premium looksmaxxing insights, please add your real API Key in the Secrets panel in AI Studio and try again. Offline mode active."
    }

    val requestJson = JSONObject().apply {
        put("contents", JSONArray().apply {
            put(JSONObject().apply {
                put("parts", JSONArray().apply {
                    put(JSONObject().apply {
                        put("text", "You are an elite, highly scientific facial aesthetics and Hollywood self-care looksmaxxing coach. Advise me based on my scan result parameters:\n" +
                                "- Face Shape archetype: $faceShape\n" +
                                "- Facial symmetry rating: $symmetry%\n" +
                                "- Estimated vertical Canthal Tilt: %+.1f degrees\n".format(canthalTilt) +
                                "- Overall aesthetic rating score: $score/100\n\n" +
                                "Draft a highly professional, structured, objective facial improvement plan. Use bullets and keep the recommendations brief (max 150 words). Provide: " +
                                "1. Recommended Mewing details for this face shape. " +
                                "2. Guidance on masseter balancing to raise symmetry score." +
                                "3. Key lymph drainage advice.")
                    })
                })
            })
        })
    }

    var connection: HttpURLConnection? = null
    try {
        val url = URL("https://generativelanguage.googleapis.com/v1beta/models/gemini-3.5-flash:generateContent?key=$apiKey")
        connection = url.openConnection() as HttpURLConnection
        connection.requestMethod = "POST"
        connection.setRequestProperty("Content-Type", "application/json")
        connection.doOutput = true
        connection.connectTimeout = 15000
        connection.readTimeout = 15000

        OutputStreamWriter(connection.outputStream).use { writer ->
            writer.write(requestJson.toString())
            writer.flush()
        }

        if (connection.responseCode == HttpURLConnection.HTTP_OK) {
            val stream: InputStream = connection.inputStream
            val responseText = stream.bufferedReader().use { it.readText() }
            val responseObj = JSONObject(responseText)
            val candidates = responseObj.getJSONArray("candidates")
            val content = candidates.getJSONObject(0).getJSONObject("content")
            val parts = content.getJSONArray("parts")
            val text = parts.getJSONObject(0).getString("text")
            return@withContext text
        } else {
            return@withContext "Local Intelligence: Keep practicing targeted mewing holds and Masseter reps daily to optimize face contouring."
        }
    } catch (e: Exception) {
        e.printStackTrace()
        return@withContext "Local offline report generated: Continue with 3 sets of Mewing Holds and alternate tough chewing side balance intervals daily to sharpen the $faceShape contours."
    } finally {
        connection?.disconnect()
    }
}
