package com.example.data.model

import com.example.R

enum class ExerciseType(val imageResId: Int) {
    WALL_PUSH_UP(R.drawable.img_wall_push_up),
    CHIN_TUCK(R.drawable.img_chin_tuck),
    KNEE_PLANK(R.drawable.img_knee_plank),
    GLUTE_BRIDGE(R.drawable.img_glute_bridge),
    ARM_CIRCLES(R.drawable.img_arm_circles),
    SHOULDER_SQUEEZE(R.drawable.img_shoulder_squeeze),
    CALF_RAISES(R.drawable.img_calf_raises),
    CAT_COW(R.drawable.img_cat_cow),
    CHEST_EXPANDER(R.drawable.img_chest_expander),
    NECK_STRETCH(R.drawable.img_neck_stretch)
}

data class Exercise(
    val id: String,
    val name: String,
    val description: String,
    val type: ExerciseType,
    val targetArea: String,
    val repsOrDuration: String,
    val safetyCue: String
)

data class DayWorkout(
    val dayNumber: Int,
    val title: String,
    val focus: String,
    val isRestDay: Boolean,
    val description: String,
    val exercises: List<Exercise> = emptyList()
)

object WorkoutCatalog {
    // Basic exercises that map to procedural animations
    val wallPushUp = Exercise(
        id = "wall_push_up",
        name = "Wall Push-Up",
        description = "Stand facing a wall, about arm's length away. Place hands flat on the wall at shoulder height. Lean in smoothly and push back.",
        type = ExerciseType.WALL_PUSH_UP,
        targetArea = "Chest & Arms",
        repsOrDuration = "10 Reps",
        safetyCue = "Keep your body in a straight line, don't sag your hips."
    )

    val chinTuck = Exercise(
        id = "chin_tuck",
        name = "Chin Tuck (Double Chin Posture)",
        description = "Sit up straight. Pull your head straight back as if making a double chin. Hold for 2 seconds, then release.",
        type = ExerciseType.CHIN_TUCK,
        targetArea = "Posture, Neck & Jawline",
        repsOrDuration = "12 Reps",
        safetyCue = "Keep your eyes level; do not tilt your head down."
    )

    val kneePlank = Exercise(
        id = "knee_plank",
        name = "Knee Plank",
        description = "Rest on your forearms and knees. Secure your core and hold your body straight. Breathe evenly.",
        type = ExerciseType.KNEE_PLANK,
        targetArea = "Abs & Core",
        repsOrDuration = "20 Sec",
        safetyCue = "Ensure your elbows are directly beneath your shoulders."
    )

    val gluteBridge = Exercise(
        id = "glute_bridge",
        name = "Glute Bridge",
        description = "Lie on your back with knees bent and feet flat. Squeeze your glutes and lift your hips straight up.",
        type = ExerciseType.GLUTE_BRIDGE,
        targetArea = "Posture & Legs",
        repsOrDuration = "12 Reps",
        safetyCue = "Avoid hyperextending or arching your lower back at the top."
    )

    val armCircles = Exercise(
        id = "arm_circles",
        name = "Arm Circles",
        description = "Extend arms straight out to the sides. Rotate them smoothly in circles to warm up structural shoulder joints.",
        type = ExerciseType.ARM_CIRCLES,
        targetArea = "Arms & Upper Back",
        repsOrDuration = "30 Sec",
        safetyCue = "Keep movements small, circular, and steady."
    )

    val shoulderSqueeze = Exercise(
        id = "shoulder_squeeze",
        name = "Shoulder Blade Squeezes",
        description = "Squeeze your shoulder blades back and down as if holding a pencil between them. Perfect for rounded shoulders.",
        type = ExerciseType.SHOULDER_SQUEEZE,
        targetArea = "Posture & Back",
        repsOrDuration = "15 Reps",
        safetyCue = "Relax your shoulders; do not shrug them upward toward your ears."
    )

    val calfRaises = Exercise(
        id = "calf_raises",
        name = "Calf Raises",
        description = "Stand flat on your feet. Press down on your toes and lift your heels high. Slowly lower.",
        type = ExerciseType.CALF_RAISES,
        targetArea = "Legs & Stability",
        repsOrDuration = "15 Reps",
        safetyCue = "Keep hand on a wall/chair for balance if needed."
    )

    val catCow = Exercise(
        id = "cat_cow",
        name = "Cat-Cow Stretch",
        description = "On all fours, arch your back upwards, then lower your ribcage toward the floor and look up slightly.",
        type = ExerciseType.CAT_COW,
        targetArea = "Flexibility & Posture",
        repsOrDuration = "30 Sec",
        safetyCue = "Move within a comfortable range of motion; do not strain your neck."
    )

    val chestExpander = Exercise(
        id = "chest_expander",
        name = "Chest Expander Stretch",
        description = "Clasp your hands behind your back, straighten your arms, and gently lift your chest up to reverse slouching.",
        type = ExerciseType.CHEST_EXPANDER,
        targetArea = "Chest & Posture",
        repsOrDuration = "25 Sec",
        safetyCue = "Breathe deeply and hold a comfortable opening stretch."
    )

    val neckStretch = Exercise(
        id = "neck_stretch",
        name = "Neck Posture Stretch",
        description = "Gently tilt your head to the right, directing your ear toward your shoulder. Hold, then repeat on the left.",
        type = ExerciseType.NECK_STRETCH,
        targetArea = "Neck & Flexibility",
        repsOrDuration = "20 Sec",
        safetyCue = "Avoid pulling too hard; support with slight hand pressure if desired."
    )

    // Generate the structures Month (30 Days) Program
    fun getProgramForDay(day: Int): DayWorkout {
        val week = ((day - 1) / 7) + 1
        
        // Every 4th day is a rest and recovery day
        if (day % 4 == 0) {
            return DayWorkout(
                dayNumber = day,
                title = "Day $day: Recovery & Restoration",
                focus = "Rest, Stretch & Skincare",
                isRestDay = true,
                description = "Recovery is where the body aligns and heals. Today is focused on gentle facial relaxation, posture stretches, deep breathing, and hydration."
            )
        }

        // Generate tailored daily progressive plans
        val baseExercises = when (week) {
            1 -> { // Week 1: Core Fundamentals
                when (day % 3) {
                    1 -> listOf(
                        armCircles.copy(repsOrDuration = "20 Sec"),
                        wallPushUp.copy(repsOrDuration = "8 Reps"),
                        chinTuck.copy(repsOrDuration = "10 Reps"),
                        neckStretch.copy(repsOrDuration = "15 Sec")
                    )
                    2 -> listOf(
                        armCircles.copy(repsOrDuration = "20 Sec"),
                        gluteBridge.copy(repsOrDuration = "10 Reps"),
                        shoulderSqueeze.copy(repsOrDuration = "10 Reps"),
                        catCow.copy(repsOrDuration = "20 Sec")
                    )
                    else -> listOf(
                        neckStretch.copy(repsOrDuration = "15 Sec"),
                        kneePlank.copy(repsOrDuration = "15 Sec"),
                        calfRaises.copy(repsOrDuration = "12 Reps"),
                        chinTuck.copy(repsOrDuration = "10 Reps")
                    )
                }
            }
            2 -> { // Week 2: Build Habits & Posture
                when (day % 3) {
                    1 -> listOf(
                        armCircles.copy(repsOrDuration = "25 Sec"),
                        wallPushUp.copy(repsOrDuration = "10 Reps"),
                        shoulderSqueeze.copy(repsOrDuration = "12 Reps"),
                        chestExpander.copy(repsOrDuration = "20 Sec"),
                        chinTuck.copy(repsOrDuration = "12 Reps")
                    )
                    2 -> listOf(
                        catCow.copy(repsOrDuration = "25 Sec"),
                        gluteBridge.copy(repsOrDuration = "12 Reps"),
                        kneePlank.copy(repsOrDuration = "20 Sec"),
                        calfRaises.copy(repsOrDuration = "15 Reps"),
                        neckStretch.copy(repsOrDuration = "20 Sec")
                    )
                    else -> listOf(
                        shoulderSqueeze.copy(repsOrDuration = "12 Reps"),
                        wallPushUp.copy(repsOrDuration = "10 Reps"),
                        kneePlank.copy(repsOrDuration = "20 Sec"),
                        gluteBridge.copy(repsOrDuration = "12 Reps"),
                        chinTuck.copy(repsOrDuration = "12 Reps")
                    )
                }
            }
            3 -> { // Week 3: Active Growth
                when (day % 3) {
                    1 -> listOf(
                        armCircles.copy(repsOrDuration = "30 Sec"),
                        wallPushUp.copy(repsOrDuration = "12 Reps"),
                        kneePlank.copy(repsOrDuration = "25 Sec"),
                        shoulderSqueeze.copy(repsOrDuration = "15 Reps"),
                        chestExpander.copy(repsOrDuration = "25 Sec")
                    )
                    2 -> listOf(
                        catCow.copy(repsOrDuration = "30 Sec"),
                        gluteBridge.copy(repsOrDuration = "15 Reps"),
                        calfRaises.copy(repsOrDuration = "18 Reps"),
                        kneePlank.copy(repsOrDuration = "25 Sec"),
                        chinTuck.copy(repsOrDuration = "15 Reps")
                    )
                    else -> listOf(
                        neckStretch.copy(repsOrDuration = "25 Sec"),
                        wallPushUp.copy(repsOrDuration = "12 Reps"),
                        gluteBridge.copy(repsOrDuration = "15 Reps"),
                        shoulderSqueeze.copy(repsOrDuration = "15 Reps"),
                        kneePlank.copy(repsOrDuration = "25 Sec")
                    )
                }
            }
            else -> { // Week 4 & Beyond: Polished Strength
                when (day % 3) {
                    1 -> listOf(
                        armCircles.copy(repsOrDuration = "35 Sec"),
                        wallPushUp.copy(repsOrDuration = "15 Reps"),
                        kneePlank.copy(repsOrDuration = "30 Sec"),
                        gluteBridge.copy(repsOrDuration = "18 Reps"),
                        shoulderSqueeze.copy(repsOrDuration = "18 Reps"),
                        chinTuck.copy(repsOrDuration = "15 Reps")
                    )
                    2 -> listOf(
                        catCow.copy(repsOrDuration = "35 Sec"),
                        gluteBridge.copy(repsOrDuration = "18 Reps"),
                        calfRaises.copy(repsOrDuration = "20 Reps"),
                        kneePlank.copy(repsOrDuration = "30 Sec"),
                        chestExpander.copy(repsOrDuration = "30 Sec"),
                        neckStretch.copy(repsOrDuration = "30 Sec")
                    )
                    else -> listOf(
                        shoulderSqueeze.copy(repsOrDuration = "18 Reps"),
                        wallPushUp.copy(repsOrDuration = "15 Reps"),
                        kneePlank.copy(repsOrDuration = "30 Sec"),
                        gluteBridge.copy(repsOrDuration = "18 Reps"),
                        chinTuck.copy(repsOrDuration = "15 Reps"),
                        neckStretch.copy(repsOrDuration = "30 Sec")
                    )
                }
            }
        }

        val focusArea = when (day % 3) {
            1 -> "Chest, Arms & Posture"
            2 -> "Legs, Core & Soft Stretches"
            else -> "Full Body Beginner Circuit"
        }

        return DayWorkout(
            dayNumber = day,
            title = "Day $day: $focusArea",
            focus = focusArea,
            isRestDay = false,
            description = "Let's perform a focused, 100% home-friendly routine designed for Week $week beginner strength and alignment.",
            exercises = baseExercises
        )
    }

    // Static content for self-care, posture & confidence
    val selfCareHabits = listOf(
        SelfCareTip(
            title = "Rounded Shoulders & Neck Stretches",
            category = "Posture Alignment",
            description = "Prolonged screen usage causes round shoulder slouching. Keep shoulder blades active and complete chin tucks hourly to straighten structural postural balance.",
            cues = listOf("Sit up straight with chest open", "Draw shoulders down and away from ears", "Perform chin tucks to align cervical vertebrae")
        ),
        SelfCareTip(
            title = "Facial Relaxation & De-Stressing Techniques",
            category = "Appearance & Self-Care",
            description = "Tension builds in the jaw, forehead, and brows, making you look tired and causing grinding or clenching. Practice simple finger massages to restore neutral symmetry.",
            cues = listOf("Place fingertips near temples or jaw hinge", "Apply light, slow circles for 30 seconds", "Release jaw clenches by keeping teeth slightly apart")
        ),
        SelfCareTip(
            title = "Ultimate Hydration & Fresh Skin Glow",
            category = "Healthy Habits",
            description = "Natural hydration supports skin elasticity, circulation, and tissue repair. Drinking 8+ glasses of water a day revitalizes clear appearance and gives you active energy.",
            cues = listOf("Keep an aesthetic water glass on your desk", "Drink a full glass immediately upon waking", "Record water logs inside the daily wellness tab")
        ),
        SelfCareTip(
            title = "Circadian Deep Sleep & Cellular Repair",
            category = "Lifestyle & Sleep",
            description = "Deep delta-wave sleep is nature's premium anti-aging treatment. Consistent sleep schedules increase youth hormones, lower stress cortisol, and heal skin micro-irritation.",
            cues = listOf("Keep bedroom dark and cool (around 18-20°C)", "Unhook from screentime blue-light 45 mins before bed", "Target 7–8.5 hours of continuous daily rest")
        ),
        SelfCareTip(
            title = "Jawline Definition & Cervical Posture",
            category = "Appearance & Posture",
            description = "A defined profile comes from a healthy head posture. Looking down at phones shortens throat and neck muscles. Chin tucks and looking up elongates neck posture.",
            cues = listOf("Adopt the 'eyes-level' phone screen posture", "Perform jaw release sweeps downward to activate throat contours", "Place tongue on the roof of the mouth gently")
        ),
        SelfCareTip(
            title = "Mindful Confidence & Daily Smile",
            category = "Confidence Boost",
            description = "Confidence starts with posture, micro-expressions, and self-kindness. Real confidence isn't about physical perfection, but owning your frame with dignity.",
            cues = listOf("Walk with shoulders back and eyes scanning level", "Look at yourself in the mirror and smile with purpose", "Write down one healthy habit you are proud of daily")
        )
    )
}

data class SelfCareTip(
    val title: String,
    val category: String,
    val description: String,
    val cues: List<String>
)
