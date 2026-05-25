package com.example.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import com.example.data.model.ExerciseType
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun ExerciseAnimator(
    type: ExerciseType,
    modifier: Modifier = Modifier
) {
    val primaryColor = MaterialTheme.colorScheme.primary
    val secondaryColor = MaterialTheme.colorScheme.secondary
    val tertiaryColor = MaterialTheme.colorScheme.tertiary
    val outlineColor = MaterialTheme.colorScheme.outlineVariant

    // Create an infinite transition for smooth cyclic animations
    val transition = rememberInfiniteTransition(label = "exercise_transition")
    
    // Simple cycle float running from 0f to 1f and repeat
    val animationProgress by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(2400, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "cycle"
    )

    // Secondary circular progression for rotations or sweeps
    val rotationProgress by transition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "rotation"
    )

    Box(
        modifier = modifier
            .background(
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                shape = MaterialTheme.shapes.medium
            )
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val width = size.width
            val height = size.height
            val centerX = width / 2
            val centerY = height / 2
            val scale = (width.coerceAtMost(height) * 0.35f)

            // Draw a subtle ground line for perspective
            drawLine(
                color = outlineColor,
                start = Offset(centerX - scale * 1.5f, centerY + scale * 0.8f),
                end = Offset(centerX + scale * 1.5f, centerY + scale * 0.8f),
                strokeWidth = 4f,
                cap = StrokeCap.Round
            )

            when (type) {
                ExerciseType.WALL_PUSH_UP -> {
                    // Draw a vertical wall first
                    val wallX = centerX + scale * 0.7f
                    drawLine(
                        color = tertiaryColor,
                        start = Offset(wallX, centerY - scale * 1.1f),
                        end = Offset(wallX, centerY + scale * 0.8f),
                        strokeWidth = 6f,
                        cap = StrokeCap.Round
                    )

                    // Lean: angle changes back and forth
                    val leanMultiplier = 0.1f + (animationProgress * 0.25f) // torso angle
                    val bodyLength = scale * 1.4f
                    
                    // Feet anchored on floor
                    val feet = Offset(centerX - scale * 0.8f, centerY + scale * 0.8f)
                    
                    // Head location changes by lean
                    val headY = centerY - scale * 0.8f
                    val headX = feet.x + bodyLength * (1f - leanMultiplier * 0.6f)
                    
                    // Body line (feet to head)
                    drawLine(
                        color = primaryColor,
                        start = feet,
                        end = Offset(headX, headY),
                        strokeWidth = 12f,
                        cap = StrokeCap.Round
                    )

                    // Draw head circle
                    drawCircle(
                        color = primaryColor,
                        radius = 16f,
                        center = Offset(headX, headY - 18f)
                    )

                    // Hands extending to wall
                    val shoulder = Offset(headX - (headX - feet.x) * 0.2f, headY + (feet.y - headY) * 0.2f)
                    drawLine(
                        color = secondaryColor,
                        start = shoulder,
                        end = Offset(wallX, shoulder.y),
                        strokeWidth = 8f,
                        cap = StrokeCap.Round
                    )
                }

                ExerciseType.CHIN_TUCK -> {
                    // Neck alignment: draw a spine line, with head sliding forward/back
                    val spineBase = Offset(centerX, centerY + scale * 0.8f)
                    
                    // Head slides back for the tuck
                    val headShift = (1f - animationProgress) * 25f // back on tuck progress
                    val headCenter = Offset(centerX - headShift, centerY - scale * 0.4f)
                    
                    // Spine/neck curve
                    drawLine(
                        color = secondaryColor,
                        start = spineBase,
                        end = Offset(centerX - headShift * 0.6f, headCenter.y + 30f),
                        strokeWidth = 10f,
                        cap = StrokeCap.Round
                    )

                    // Draw jaw profile / head representation
                    drawCircle(
                        color = primaryColor,
                        radius = 45f,
                        center = headCenter
                    )

                    // Accent lines representing posture core alignment
                    if (animationProgress > 0.6f) {
                        // Core alignment indicator
                        drawLine(
                            color = tertiaryColor,
                            start = Offset(centerX + 60f, centerY - scale * 0.8f),
                            end = Offset(centerX + 60f, centerY + scale * 0.6f),
                            strokeWidth = 4f,
                            cap = StrokeCap.Round
                        )
                        drawCircle(
                            color = tertiaryColor,
                            radius = 6f,
                            center = Offset(centerX + 60f, headCenter.y)
                        )
                    }
                }

                ExerciseType.KNEE_PLANK -> {
                    // Horizontal knees to head plank
                    val kneeX = centerX - scale * 0.9f
                    val floorY = centerY + scale * 0.4f
                    val headX = centerX + scale * 0.9f
                    
                    // Hips height shifts slightly under fatigue animation
                    val hipY = floorY - 35f - (animationProgress * 15f)
                    
                    // Knees on floor
                    val knees = Offset(kneeX, floorY)
                    // Hips
                    val hips = Offset(centerX - scale * 0.2f, hipY)
                    // Shoulders
                    val shoulders = Offset(centerX + scale * 0.5f, floorY - 45f)
                    // Head
                    val head = Offset(headX, floorY - 50f)

                    // Draw body line
                    drawLine(color = primaryColor, start = knees, end = hips, strokeWidth = 12f, cap = StrokeCap.Round)
                    drawLine(color = primaryColor, start = hips, end = shoulders, strokeWidth = 12f, cap = StrokeCap.Round)
                    
                    // Head circle
                    drawCircle(color = primaryColor, radius = 16f, center = Offset(head.x, head.y - 15f))

                    // Forearm holding up shoulders
                    val elbow = Offset(shoulders.x, floorY)
                    val hand = Offset(shoulders.x + 30f, floorY)
                    drawLine(color = secondaryColor, start = shoulders, end = elbow, strokeWidth = 8f, cap = StrokeCap.Round)
                    drawLine(color = secondaryColor, start = elbow, end = hand, strokeWidth = 8f, cap = StrokeCap.Round)

                    // Glowing strength lines under abs
                    drawCircle(
                        color = tertiaryColor.copy(alpha = 0.3f + 0.4f * animationProgress),
                        radius = 20f + 10f * animationProgress,
                        center = hips
                    )
                }

                ExerciseType.GLUTE_BRIDGE -> {
                    // Back flat on ground, hips raising
                    val feet = Offset(centerX + scale * 0.7f, centerY + scale * 0.5f)
                    val shoulders = Offset(centerX - scale * 0.8f, centerY + scale * 0.5f)
                    
                    // Hips raise high & low
                    val hipHeight = (centerY + scale * 0.5f) - (animationProgress * scale * 0.8f)
                    val hips = Offset(centerX, hipHeight)

                    // Feet to knees to hips
                    val knees = Offset(centerX + scale * 0.4f, centerY - scale * 0.2f)
                    
                    // Draw lower spine and glutes
                    drawLine(color = primaryColor, start = feet, end = knees, strokeWidth = 12f, cap = StrokeCap.Round)
                    drawLine(color = primaryColor, start = knees, end = hips, strokeWidth = 12f, cap = StrokeCap.Round)
                    drawLine(color = primaryColor, start = hips, end = shoulders, strokeWidth = 12f, cap = StrokeCap.Round)

                    // Head on ground
                    drawCircle(color = primaryColor, radius = 16f, center = Offset(shoulders.x - 25f, shoulders.y - 10f))

                    // Sparkles of back realignment
                    if (animationProgress > 0.8f) {
                        drawCircle(color = tertiaryColor, radius = 8f, center = Offset(hips.x, hips.y - 30f))
                    }
                }

                ExerciseType.ARM_CIRCLES -> {
                    // Torso front-facing
                    val hipCenter = Offset(centerX, centerY + scale * 0.6f)
                    val shoulderCenter = Offset(centerX, centerY - scale * 0.1f)
                    
                    // Body line
                    drawLine(color = primaryColor, start = hipCenter, end = shoulderCenter, strokeWidth = 14f, cap = StrokeCap.Round)
                    // Head
                    drawCircle(color = primaryColor, radius = 22f, center = Offset(centerX, centerY - scale * 0.5f))

                    // Left & Right arms out
                    val leftShoulder = Offset(centerX - 40f, centerY - scale * 0.05f)
                    val rightShoulder = Offset(centerX + 40f, centerY - scale * 0.05f)
                    
                    val armLength = scale * 0.7f
                    val leftHandX = leftShoulder.x - armLength
                    val rightHandX = rightShoulder.x + armLength

                    // Draw arms
                    drawLine(color = secondaryColor, start = leftShoulder, end = Offset(leftHandX, leftShoulder.y), strokeWidth = 10f, cap = StrokeCap.Round)
                    drawLine(color = secondaryColor, start = rightShoulder, end = Offset(rightHandX, rightShoulder.y), strokeWidth = 10f, cap = StrokeCap.Round)

                    // Circle paths at hand extremities
                    val rad = 15f
                    val angleRad = Math.toRadians(rotationProgress.toDouble())
                    val circleYOffset = (sin(angleRad) * rad).toFloat()
                    val circleZOffset = (cos(angleRad) * rad).toFloat()

                    // Visual circles representing rotator cuff path
                    drawCircle(color = tertiaryColor, radius = 8f, center = Offset(leftHandX + circleZOffset, leftShoulder.y + circleYOffset))
                    drawCircle(color = tertiaryColor, radius = 8f, center = Offset(rightHandX + circleZOffset, rightShoulder.y + circleYOffset))

                    drawCircle(color = tertiaryColor.copy(alpha = 0.2f), radius = rad, center = Offset(leftHandX, leftShoulder.y), style = Stroke(2f))
                    drawCircle(color = tertiaryColor.copy(alpha = 0.2f), radius = rad, center = Offset(rightHandX, rightShoulder.y), style = Stroke(2f))
                }

                ExerciseType.SHOULDER_SQUEEZE -> {
                    // Back of torso view, shoulder blades moving in and out
                    val outerSqueeze = animationProgress * 20f
                    val head = Offset(centerX, centerY - scale * 0.5f)
                    val spine = Offset(centerX, centerY + scale * 0.7f)
                    
                    // Draw spine line
                    drawLine(color = outlineColor, start = Offset(centerX, centerY - scale * 0.1f), end = spine, strokeWidth = 4f, cap = StrokeCap.Round)
                    // Head circle
                    drawCircle(color = primaryColor, radius = 22f, center = head)

                    val leftBladeX = centerX - 35f + outerSqueeze
                    val rightBladeX = centerX + 35f - outerSqueeze

                    // Draw shoulder blade markers
                    drawLine(
                        color = secondaryColor,
                        start = Offset(leftBladeX, centerY),
                        end = Offset(leftBladeX - 10f, centerY + 40f),
                        strokeWidth = 10f,
                        cap = StrokeCap.Round
                    )
                    drawLine(
                        color = secondaryColor,
                        start = Offset(rightBladeX, centerY),
                        end = Offset(rightBladeX + 10f, centerY + 40f),
                        strokeWidth = 10f,
                        cap = StrokeCap.Round
                    )

                    // Chest expansion indicators (arrows outwards)
                    if (animationProgress > 0.5f) {
                        drawLine(color = tertiaryColor, start = Offset(leftBladeX + 10f, centerY + 20f), end = Offset(leftBladeX + 25f, centerY + 20f), strokeWidth = 4f)
                        drawLine(color = tertiaryColor, start = Offset(rightBladeX - 10f, centerY + 20f), end = Offset(rightBladeX - 25f, centerY + 20f), strokeWidth = 4f)
                    }
                }

                ExerciseType.CALF_RAISES -> {
                    // Legs raising up on tip-toes
                    val hip = Offset(centerX, centerY - scale * 0.5f)
                    val feetY = (centerY + scale * 0.8f) - (animationProgress * 30f) // lift whole line or heels
                    
                    // Head & body
                    drawCircle(color = primaryColor, radius = 18f, center = Offset(centerX, centerY - scale * 0.8f))
                    drawLine(color = primaryColor, start = Offset(centerX, centerY - scale * 0.8f), end = hip, strokeWidth = 12f, cap = StrokeCap.Round)

                    // Draw legs from hips down
                    val leftFoot = Offset(centerX - 25f, feetY)
                    val rightFoot = Offset(centerX + 25f, feetY)
                    
                    drawLine(color = secondaryColor, start = hip, end = leftFoot, strokeWidth = 10f, cap = StrokeCap.Round)
                    drawLine(color = secondaryColor, start = hip, end = rightFoot, strokeWidth = 10f, cap = StrokeCap.Round)

                    // Ground lift arrows
                    if (animationProgress > 0.3f) {
                        drawLine(color = tertiaryColor, start = Offset(centerX - 60f, centerY + scale * 0.8f), end = Offset(centerX - 60f, centerY + scale * 0.5f), strokeWidth = 4f, cap = StrokeCap.Round)
                        drawLine(color = tertiaryColor, start = Offset(centerX + 60f, centerY + scale * 0.8f), end = Offset(centerX + 60f, centerY + scale * 0.5f), strokeWidth = 4f, cap = StrokeCap.Round)
                    }
                }

                ExerciseType.CAT_COW -> {
                    // Crawler posture
                    val rear = Offset(centerX - scale * 0.8f, centerY + scale * 0.2f)
                    val front = Offset(centerX + scale * 0.5f, centerY + scale * 0.2f)
                    
                    // Spine height curves up (cat) and down (cow)
                    val spineCurveHeight = (animationProgress - 0.5f) * 45f
                    val midSpine = Offset(centerX - scale * 0.15f, centerY - 15f - spineCurveHeight)

                    // Draw back line
                    drawLine(color = primaryColor, start = rear, end = midSpine, strokeWidth = 12f, cap = StrokeCap.Round)
                    drawLine(color = primaryColor, start = midSpine, end = front, strokeWidth = 12f, cap = StrokeCap.Round)

                    // Legs & arms down to floor
                    drawLine(color = secondaryColor, start = rear, end = Offset(rear.x, centerY + scale * 0.8f), strokeWidth = 8f, cap = StrokeCap.Round)
                    drawLine(color = secondaryColor, start = front, end = Offset(front.x, centerY + scale * 0.8f), strokeWidth = 8f, cap = StrokeCap.Round)

                    // Head adjustments (looks down when back is arched up, looks up when back is swayed down)
                    val headCenterY = centerY - 5f + (animationProgress - 0.5f) * 35f
                    drawCircle(color = primaryColor, radius = 16f, center = Offset(front.x + 20f, headCenterY))
                }

                ExerciseType.CHEST_EXPANDER -> {
                    // Torso expanding front-sideways
                    val hip = Offset(centerX, centerY + scale * 0.7f)
                    val shoulder = Offset(centerX, centerY - scale * 0.1f)
                    
                    // Expand chest outwards based on progress
                    val chestX = centerX + (animationProgress * 20f)
                    val chestPoint = Offset(chestX, centerY + scale * 0.3f)

                    drawLine(color = primaryColor, start = hip, end = chestPoint, strokeWidth = 12f, cap = StrokeCap.Round)
                    drawLine(color = primaryColor, start = chestPoint, end = shoulder, strokeWidth = 12f, cap = StrokeCap.Round)
                    drawCircle(color = primaryColor, radius = 20f, center = Offset(centerX, centerY - scale * 0.4f))

                    // Straight arms drawing back behind body scale
                    val handX = centerX - scale * 0.7f + ( (1f - animationProgress) * 20f)
                    drawLine(color = secondaryColor, start = shoulder, end = Offset(handX, centerY + scale * 0.4f), strokeWidth = 8f, cap = StrokeCap.Round)

                    // Radiant expansion circles around chest
                    drawCircle(color = tertiaryColor.copy(alpha = 0.4f * animationProgress), radius = 15f + 25f * animationProgress, center = chestPoint, style = Stroke(3f))
                }

                ExerciseType.NECK_STRETCH -> {
                    // Head shape tilting left & right
                    val shoulderLineLeft = Offset(centerX - scale * 0.7f, centerY + scale * 0.3f)
                    val shoulderLineRight = Offset(centerX + scale * 0.7f, centerY + scale * 0.3f)
                    
                    // Shoulders constant
                    drawLine(color = outlineColor, start = shoulderLineLeft, end = shoulderLineRight, strokeWidth = 8f, cap = StrokeCap.Round)

                    // Angle of neck tilt
                    val tiltAngle = (animationProgress - 0.5f) * 0.65f // in radians
                    val neckLength = 50f
                    val headX = centerX + sin(tiltAngle) * neckLength
                    val headY = centerY - scale * 0.2f - (1f - cos(tiltAngle)) * neckLength

                    // Draw neck
                    drawLine(color = secondaryColor, start = Offset(centerX, centerY + scale * 0.2f), end = Offset(headX, headY), strokeWidth = 12f, cap = StrokeCap.Round)
                    // Head tilting representation
                    drawCircle(color = primaryColor, radius = 30f, center = Offset(headX, headY - 15f))

                    // Flexibility waves
                    drawCircle(
                        color = tertiaryColor.copy(alpha = 0.3f * (1f - animationProgress)),
                        radius = 20f + 30f * animationProgress,
                        center = Offset(centerX - scale * 0.5f, centerY),
                        style = Stroke(2f)
                    )
                }
            }
        }
    }
}
