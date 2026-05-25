package com.example.ui.screens

import android.Manifest
import android.app.Activity
import android.content.Context
import android.media.AudioManager
import android.media.MediaPlayer
import android.media.RingtoneManager
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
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
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.ui.viewmodel.FitnessViewModel
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.isGranted
import com.google.accompanist.permissions.rememberPermissionState
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.face.FaceDetection
import com.google.mlkit.vision.face.FaceDetectorOptions
import kotlinx.coroutines.delay
import java.util.concurrent.Executors

@OptIn(ExperimentalPermissionsApi::class)
@Composable
fun AlarmScreen(
    viewModel: FitnessViewModel,
    modifier: Modifier = Modifier
) {
    val alarmHour by viewModel.alarmHour.collectAsState()
    val alarmMinute by viewModel.alarmMinute.collectAsState()
    val alarmEnabled by viewModel.alarmEnabled.collectAsState()

    var showTimeEditDialog by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Hero visual panel
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("alarm_hero_banner"),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f)
                ),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.2f))
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(text = "👁️👁️", fontSize = 64.sp)
                    Text(
                        text = "Face Track Smart Alarm",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "Designed for deep sleep recoverers. This cognitive lock system prevents sleeping in, requiring your camera to verify you are awake with alert research posture & open eyes.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        lineHeight = 18.sp
                    )
                }
            }
        }

        // Active Alarm configuration Card
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("alarm_settings_card"),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .background(
                                        color = if (alarmEnabled) MaterialTheme.colorScheme.primary.copy(alpha = 0.1f) else MaterialTheme.colorScheme.surfaceVariant,
                                        shape = RoundedCornerShape(8.dp)
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = if (alarmEnabled) Icons.Filled.NotificationsActive else Icons.Filled.NotificationsOff,
                                    contentDescription = null,
                                    tint = if (alarmEnabled) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
                                )
                            }
                            Column {
                                Text(
                                    text = "Daily Wake Up Time",
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "Triggers daily face challenge",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.outline
                                )
                            }
                        }

                        Switch(
                            checked = alarmEnabled,
                            onCheckedChange = { viewModel.toggleAlarm(it) },
                            modifier = Modifier.testTag("alarm_enabled_switch")
                        )
                    }

                    // Large Time Visualizer Button
                    Surface(
                        onClick = { showTimeEditDialog = true },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(100.dp)
                            .testTag("time_edit_trigger_btn"),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = "%02d : %02d".format(alarmHour, alarmMinute),
                                    fontSize = 44.sp,
                                    fontWeight = FontWeight.Black,
                                    color = if (alarmEnabled) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Column {
                                    Text(
                                        text = if (alarmHour >= 12) "PM" else "AM",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp,
                                        color = MaterialTheme.colorScheme.secondary
                                    )
                                    IconButton(
                                        onClick = { showTimeEditDialog = true },
                                        modifier = Modifier.size(24.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.Edit,
                                            contentDescription = "Edit alarm time",
                                            modifier = Modifier.size(14.dp),
                                            tint = MaterialTheme.colorScheme.outline
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Action Testing Simulation Card
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("alarm_simulator_card"),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(text = "🛡️", fontSize = 24.sp)
                        Column {
                            Text(
                                text = "Cognitive Wake Up Dry-Run",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Test camera feed & eye tracking validation instantly",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.outline
                            )
                        }
                    }

                    Button(
                        onClick = { viewModel.triggerAlarmImmediately() },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("simulate_alarm_btn"),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.secondary
                        ),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Icon(imageVector = Icons.Filled.PlayArrow, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(text = "Start Interactive Simulator (Now)", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // AI Advice details
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.15f))
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Icon(
                        imageVector = Icons.Filled.Shield,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = "Privacy Guarantee",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "Aesthetic Eye Tracking uses standard ML Kit Local Core, running offline. Frame buffers are processed instantaneously in hardware RAM and never uploaded.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            lineHeight = 16.sp
                        )
                    }
                }
            }
        }
    }

    // Time Edit AlertDialog
    if (showTimeEditDialog) {
        var hourVal by remember { mutableStateOf(alarmHour) }
        var minVal by remember { mutableStateOf(alarmMinute) }

        AlertDialog(
            onDismissRequest = { showTimeEditDialog = false },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.updateAlarmTime(hourVal, minVal)
                        showTimeEditDialog = false
                    }
                ) {
                    Text(text = "Save Configuration")
                }
            },
            dismissButton = {
                TextButton(onClick = { showTimeEditDialog = false }) {
                    Text("Discard")
                }
            },
            title = {
                Text(
                    text = "Configure Clock Trigger",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        // Hour Controls
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            IconButton(onClick = { hourVal = (hourVal + 1) % 24 }) {
                                Icon(imageVector = Icons.Filled.ArrowDropUp, contentDescription = "Add Hour", modifier = Modifier.size(36.dp))
                            }
                            Text(
                                text = "%02d".format(hourVal),
                                fontSize = 36.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            IconButton(onClick = { hourVal = if (hourVal == 0) 23 else hourVal - 1 }) {
                                Icon(imageVector = Icons.Filled.ArrowDropDown, contentDescription = "Minus Hour", modifier = Modifier.size(36.dp))
                            }
                            Text(text = "Hour", style = MaterialTheme.typography.labelSmall)
                        }

                        Text(text = ":", fontSize = 36.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.outline)

                        // Minute Controls
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            IconButton(onClick = { minVal = (minVal + 1) % 60 }) {
                                Icon(imageVector = Icons.Filled.ArrowDropUp, contentDescription = "Add Minute", modifier = Modifier.size(36.dp))
                            }
                            Text(
                                text = "%02d".format(minVal),
                                fontSize = 36.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            IconButton(onClick = { minVal = if (minVal == 0) 59 else minVal - 1 }) {
                                Icon(imageVector = Icons.Filled.ArrowDropDown, contentDescription = "Minus Minute", modifier = Modifier.size(36.dp))
                            }
                            Text(text = "Min", style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }
            }
        )
    }
}

// Fullscreen Camera Tracker Ringing Modal
@OptIn(ExperimentalPermissionsApi::class)
@Composable
fun AlarmAlertOverlay(
    viewModel: FitnessViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var isFaceDetected by remember { mutableStateOf(false) }
    var bothEyesOpen by remember { mutableStateOf(false) }
    var leftOpenProbability by remember { mutableStateOf(0.0f) }
    var rightOpenProbability by remember { mutableStateOf(0.0f) }

    val cameraPermissionState = rememberPermissionState(Manifest.permission.CAMERA)

    // Setup active loop ringing triggers
    val mediaPlayer = remember {
        MediaPlayer().apply {
            try {
                val alarmUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
                    ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_RINGTONE)
                setDataSource(context, alarmUri)
                setAudioStreamType(AudioManager.STREAM_ALARM)
                isLooping = true
                prepare()
            } catch (e: Exception) {
                // Ignore preparation error and fallback
            }
        }
    }

    val vibrator = remember { context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator }

    // Fire audio and vibrations immediately on load
    LaunchedEffect(Unit) {
        try {
            mediaPlayer.start()
        } catch (e: Exception) {
            e.printStackTrace()
        }
        
        if (vibrator != null && vibrator.hasVibrator()) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vibrator.vibrate(VibrationEffect.createWaveform(longArrayOf(0, 600, 400), 0))
            } else {
                @Suppress("DEPRECATION")
                vibrator.vibrate(longArrayOf(0, 600, 400), 0)
            }
        }
    }

    // Stop signals upon cleanup
    DisposableEffect(Unit) {
        onDispose {
            try {
                if (mediaPlayer.isPlaying) {
                    mediaPlayer.stop()
                }
                mediaPlayer.release()
            } catch (e: Exception) {
                e.printStackTrace()
            }
            vibrator?.cancel()
        }
    }

    Dialog(
        onDismissRequest = { /* Force face recognition - no dismiss on back */ },
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            dismissOnBackPress = false,
            dismissOnClickOutside = false
        )
    ) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = Color(0xFF070B19) // dark background
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp)
                    .statusBarsPadding()
                    .navigationBarsPadding(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                // Head Info
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "⚡ COGNITIVE WAKE TRIGGER ⚡",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.primary,
                        letterSpacing = 2.sp
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = "Face & Eyes Sensor Challenge",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Black,
                        color = Color.White,
                        textAlign = TextAlign.Center
                    )

                    Text(
                        text = "Lock is active. Alarm will deactivate ONLY when your front camera identifies both eyes open.",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.LightGray,
                        textAlign = TextAlign.Center,
                        lineHeight = 16.sp
                    )
                }

                // Camera/Permissions Block in the center
                Box(
                    modifier = Modifier
                        .size(280.dp)
                        .clip(CircleShape)
                        .border(
                            width = 4.dp,
                            brush = Brush.radialGradient(
                                colors = if (bothEyesOpen) {
                                    listOf(Color.Green, Color(0xFF33B3B0))
                                } else {
                                    listOf(Color.Red, Color.DarkGray)
                                }
                            ),
                            shape = CircleShape
                        )
                        .background(Color.Black),
                    contentAlignment = Alignment.Center
                ) {
                    if (cameraPermissionState.status.isGranted) {
                        CameraPreviewView(
                            modifier = Modifier.fillMaxSize(),
                            onAnalyzerFrame = { detected, eyesOpen, leftProb, rightProb ->
                                isFaceDetected = detected
                                bothEyesOpen = eyesOpen
                                leftOpenProbability = leftProb
                                rightOpenProbability = rightProb
                            }
                        )
                    } else {
                        Column(
                            modifier = Modifier.padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text(text = "📷", fontSize = 42.sp)
                            Text(
                                text = "Camera Access Required",
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                textAlign = TextAlign.Center
                            )
                            Button(
                                onClick = { cameraPermissionState.launchPermissionRequest() },
                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                            ) {
                                Text("Grant Permission")
                            }
                        }
                    }

                    // Success Feedback Overlay
                    if (bothEyesOpen) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(Color.Green.copy(alpha = 0.2f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.CheckCircle,
                                contentDescription = "Verification success",
                                tint = Color.Green,
                                modifier = Modifier.size(72.dp)
                            )
                        }
                    }
                }

                // Eye States Stats Panel
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF131B31)),
                    border = BorderStroke(1.dp, Color(0xFF202C4E))
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        // Face Detected Status Row
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Face Detection Sensor",
                                style = MaterialTheme.typography.labelMedium,
                                color = Color.LightGray
                            )
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(10.dp)
                                        .background(
                                            color = if (isFaceDetected) Color.Green else Color.Red,
                                            shape = CircleShape
                                        )
                                )
                                Text(
                                    text = if (isFaceDetected) "LOCKED ON" else "LOOKING...",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isFaceDetected) Color.Green else Color.Red
                                )
                            }
                        }

                        // Left Eye Status Progress
                        Column {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(text = "Left Eye Open Stat", style = MaterialTheme.typography.labelSmall, color = Color.Gray)
                                Text(
                                    text = "${(leftOpenProbability * 100).toInt()}%",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = if (leftOpenProbability > 0.65f) Color.Green else Color.LightGray
                                )
                            }
                            LinearProgressIndicator(
                                progress = { leftOpenProbability },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(6.dp)
                                    .clip(RoundedCornerShape(3.dp)),
                                color = if (leftOpenProbability > 0.65f) Color.Green else Color.Red,
                                trackColor = Color(0xFF202C4E)
                            )
                        }

                        // Right Eye Status Progress
                        Column {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(text = "Right Eye Open Stat", style = MaterialTheme.typography.labelSmall, color = Color.Gray)
                                Text(
                                    text = "${(rightOpenProbability * 100).toInt()}%",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = if (rightOpenProbability > 0.65f) Color.Green else Color.LightGray
                                )
                            }
                            LinearProgressIndicator(
                                progress = { rightOpenProbability },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(6.dp)
                                    .clip(RoundedCornerShape(3.dp)),
                                color = if (rightOpenProbability > 0.65f) Color.Green else Color.Red,
                                trackColor = Color(0xFF202C4E)
                            )
                        }
                    }
                }

                // Unlock Control
                Button(
                    onClick = {
                        if (bothEyesOpen) {
                            viewModel.turnOffAlarm()
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(58.dp)
                        .testTag("deactivate_alarm_btn"),
                    enabled = bothEyesOpen,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color.Green,
                        contentColor = Color.Black,
                        disabledContainerColor = Color(0xFF242C3F),
                        disabledContentColor = Color.Gray
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(
                        imageVector = if (bothEyesOpen) Icons.Filled.LockOpen else Icons.Filled.Lock,
                        contentDescription = null
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (bothEyesOpen) "Deactivate Running Alarm" else "Awaiting Open Eye State...",
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.bodyLarge
                    )
                }
            }
        }
    }
}

// CameraX Preview Wrapper Composable
@Composable
fun CameraPreviewView(
    modifier: Modifier = Modifier,
    onAnalyzerFrame: (isFaceDetected: Boolean, bothEyesOpen: Boolean, leftOpenProb: Float, rightOpenProb: Float) -> Unit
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
                    BothEyesOpenAnalyzer { isFaceDetected, bothEyesOpen, left, right ->
                        (context as? Activity)?.runOnUiThread {
                            onAnalyzerFrame(isFaceDetected, bothEyesOpen, left, right)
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

// Custom ML Kit analyzer for facial eye classification
class BothEyesOpenAnalyzer(
    private val onEyesStatusChanged: (isFaceDetected: Boolean, bothEyesOpen: Boolean, leftOpenProb: Float, rightOpenProb: Float) -> Unit
) : ImageAnalysis.Analyzer {

    private val options = FaceDetectorOptions.Builder()
        .setPerformanceMode(FaceDetectorOptions.PERFORMANCE_MODE_FAST)
        .setLandmarkMode(FaceDetectorOptions.LANDMARK_MODE_NONE)
        .setClassificationMode(FaceDetectorOptions.CLASSIFICATION_MODE_ALL)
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
                        onEyesStatusChanged(false, false, 0.0f, 0.0f)
                    } else {
                        var faceWithOpenEyesFound = false
                        var leftOpen = 0.0f
                        var rightOpen = 0.0f
                        for (face in faces) {
                            val leftOpenProb = face.leftEyeOpenProbability ?: 0.0f
                            val rightOpenProb = face.rightEyeOpenProbability ?: 0.0f
                            leftOpen = leftOpenProb
                            rightOpen = rightOpenProb
                            // Probability above 0.65 suggests open eye
                            if (leftOpenProb > 0.65f && rightOpenProb > 0.65f) {
                                faceWithOpenEyesFound = true
                            }
                        }
                        onEyesStatusChanged(true, faceWithOpenEyesFound, leftOpen, rightOpen)
                    }
                }
                .addOnFailureListener {
                    onEyesStatusChanged(false, false, 0.0f, 0.0f)
                }
                .addOnCompleteListener {
                    imageProxy.close()
                }
        } else {
            imageProxy.close()
        }
    }
}
