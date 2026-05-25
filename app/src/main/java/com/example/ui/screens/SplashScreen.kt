package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CompassCalibration
import androidx.compose.material.icons.filled.Face
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun SplashScreen(
    onLoadingComplete: () -> Unit,
    modifier: Modifier = Modifier
) {
    var progress by remember { mutableFloatStateOf(0f) }
    var currentStepText by remember { mutableStateOf("Initializing core engine...") }
    
    // Scale and alpha animations for premium entry
    val scaleAnim = remember { Animatable(0.85f) }
    val alphaAnim = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        // Animate entrance scale and opacity
        launch {
            scaleAnim.animateTo(
                targetValue = 1f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessLow
                )
            )
        }
        launch {
            alphaAnim.animateTo(
                targetValue = 1f,
                animationSpec = tween(700, easing = EaseOutQuad)
            )
        }

        // Progression countdown and state transitions
        val totalDurationMs = 2800L
        val intervalMs = 40L
        val steps = (totalDurationMs / intervalMs).toInt()

        for (i in 0..steps) {
            delay(intervalMs)
            progress = i.toFloat() / steps

            currentStepText = when {
                progress < 0.20f -> "Initializing user telemetry database..."
                progress < 0.40f -> "Compiling fitness routines and active streaks..."
                progress < 0.60f -> "Calibrating Facemaxxing scanning angles..."
                progress < 0.80f -> "Loading high-frequency audio resonators..."
                progress < 0.95f -> "Applying custom user style matching models..."
                else -> "Unlocking self-improvement dashboard..."
            }
        }

        // Extra momentary hold at 100% for sleekness, then invoke complete
        delay(300)
        alphaAnim.animateTo(
            targetValue = 0f,
            animationSpec = tween(500, easing = EaseInQuad)
        )
        onLoadingComplete()
    }

    // Dynamic linear-gradient of dark slate & teal tones for depth
    val bgBrush = Brush.verticalGradient(
        colors = listOf(
            Color(0xFF0F1A1B), // Extra Deep Galactic Teal Dark
            Color(0xFF141F20), 
            Color(0xFF1B1B1D)  // Deep Charcoal Slate
        )
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(bgBrush)
            .alpha(alphaAnim.value)
            .testTag("app_loading_screen"),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(32.dp)
                .scale(scaleAnim.value),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(28.dp)
        ) {
            // Pulsing decorative glowing icon backdrop
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.size(130.dp)
            ) {
                val pulseScale by rememberInfiniteTransition("pulse").animateFloat(
                    initialValue = 0.95f,
                    targetValue = 1.15f,
                    animationSpec = infiniteRepeatable(
                        animation = tween(1500, easing = EaseInOutSine),
                        repeatMode = RepeatMode.Reverse
                    ),
                    label = "pulse_back"
                )

                // Backing dynamic glow orb
                Box(
                    modifier = Modifier
                        .size(100.dp)
                        .scale(pulseScale)
                        .clip(CircleShape)
                        .background(
                            Brush.radialGradient(
                                colors = listOf(
                                    Color(0xFF33B3B0).copy(alpha = 0.4f),
                                    Color.Transparent
                                )
                            )
                        )
                )

                // Sleek primary token container
                Surface(
                    shape = CircleShape,
                    color = Color(0xFF1B3D3C),
                    border = CardDefaults.outlinedCardBorder().copy(brush = Brush.radialGradient(listOf(Color(0xFF33B3B0), Color(0xFF152A29)))),
                    modifier = Modifier.size(80.dp),
                    tonalElevation = 8.dp
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Filled.AutoAwesome,
                            contentDescription = "Cosmic Core Logo",
                            tint = Color(0xFF33B3B0),
                            modifier = Modifier.size(40.dp)
                        )
                    }
                }
            }

            // Title and high-contrast branding styling
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "BEGINNER MAX",
                    fontSize = 32.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White,
                    letterSpacing = 4.sp,
                    fontFamily = FontFamily.SansSerif,
                    textAlign = TextAlign.Center
                )
                
                Text(
                    text = "FIT • CONFIDENCE • FACEMAXXING",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF33B3B0),
                    letterSpacing = 2.sp,
                    textAlign = TextAlign.Center
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Progress bar widget
            Column(
                modifier = Modifier.fillMaxWidth(0.85f),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .testTag("splash_loading_progress"),
                    color = Color(0xFF33B3B0),
                    trackColor = Color(0xFF263233),
                    strokeCap = ProgressIndicatorDefaults.LinearStrokeCap
                )

                // Numerical percentage label
                Text(
                    text = "${(progress * 100).toInt()}%",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Black,
                    color = Color.White.copy(alpha = 0.9f)
                )
            }

            // Interactive rotating loading sub-steps
            AnimatedContent(
                targetState = currentStepText,
                transitionSpec = {
                    fadeIn(animationSpec = tween(220)) togetherWith fadeOut(animationSpec = tween(220))
                },
                label = "step_text_anim"
            ) { text ->
                Text(
                    text = text,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                    color = Color.White.copy(alpha = 0.6f),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth(0.9f)
                )
            }
        }

        // Absolute bottom attribution/tagline details
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 36.dp)
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.alpha(0.5f)
            ) {
                Icon(
                    imageVector = Icons.Filled.Bolt,
                    contentDescription = null,
                    tint = Color(0xFF33B3B0),
                    modifier = Modifier.size(14.dp)
                )
                Text(
                    text = "ALPHA MEW SYSTEM SECURED",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    letterSpacing = 1.sp
                )
            }
        }
    }
}
