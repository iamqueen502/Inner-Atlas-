package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Brightness3
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Hexagon
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.SelfImprovement
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.AtlasCalculators
import com.example.data.InnerAtlasContent
import com.example.data.InnerAtlasState
import com.example.firebase.ReflectionPromptUiState
import com.example.ui.components.AdaptiveTwoPane
import com.example.ui.components.AtlasPrimaryButton
import com.example.ui.components.AtlasSecondaryButton
import com.example.ui.components.AtlasTextField
import com.example.ui.components.CosmicCard
import com.example.ui.components.GeminiReflectionCard
import com.example.ui.components.SectionHeading
import com.example.ui.theme.ChakraPalette
import com.example.ui.theme.CosmicPanel
import com.example.ui.theme.CrownLavender
import com.example.ui.theme.ElevatedPanel
import com.example.ui.theme.MidnightBg
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonGreen
import com.example.ui.theme.NeonPink
import com.example.ui.theme.PanelBorder
import com.example.ui.theme.SolarGold
import com.example.ui.theme.StarlightMuted
import com.example.ui.theme.StarlightWhite
import com.example.ui.theme.WarmOrange
import kotlin.math.roundToInt

@Composable
fun HomeScreen(
    state: InnerAtlasState,
    onOpenUniverse: () -> Unit,
    onOpenDailyDashboard: () -> Unit,
    onOpenGuidedJourney: () -> Unit,
    onOpenChartNotebook: () -> Unit,
    onOpenSoulBlueprint: () -> Unit,
    onOpenHumanDesign: () -> Unit,
    onOpenCourse: (String) -> Unit,
    onOpenChakraStudio: () -> Unit,
    onOpenChakraJournal: () -> Unit,
    onOpenSacredGeometry: () -> Unit,
    onOpenFrequencyLab: () -> Unit,
    onOpenLunarCalendar: () -> Unit,
    onOpenMeditation: () -> Unit,
    onOpenLearningDashboard: () -> Unit,
    onOpenRecommendations: () -> Unit,
    onOpenGlossary: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        // Hero Banner
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .height(148.dp),
            shape = RoundedCornerShape(18.dp),
            color = CosmicPanel
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                Image(
                    painter = painterResource(id = R.drawable.img_hero_banner),
                    contentDescription = "Inner Atlas celestial constellation banner",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(
                                    MidnightBg.copy(alpha = 0.25f),
                                    MidnightBg.copy(alpha = 0.85f)
                                )
                            )
                        )
                )
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = if (state.profile.name.isNotBlank()) "Welcome back, ${state.profile.name}" else "Your journey inward",
                        style = MaterialTheme.typography.headlineMedium,
                        color = StarlightWhite
                    )
                    Text(
                        text = "Short lessons. Personal notes. Learn at your own pace.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = StarlightMuted
                    )
                }
            }
        }

        AtlasPrimaryButton(
            text = "EXPLORE THE 3D INNER ATLAS UNIVERSE",
            onClick = onOpenUniverse,
            accentColor = NeonCyan,
            icon = Icons.Rounded.Explore,
            testTag = "home_universe_button"
        )
        AtlasPrimaryButton(
            text = "YOUR PERSONAL DAILY LEARNING DASHBOARD",
            onClick = onOpenDailyDashboard,
            accentColor = SolarGold,
            icon = Icons.Rounded.WbSunny,
            testTag = "home_daily_button"
        )
        AtlasPrimaryButton(
            text = "START MY STEP-BY-STEP JOURNEY",
            onClick = onOpenGuidedJourney,
            accentColor = NeonPink,
            icon = Icons.Rounded.AutoAwesome,
            testTag = "home_guided_button"
        )

        CosmicCard {
            Text(
                text = "Welcome to your private atlas",
                style = MaterialTheme.typography.titleLarge,
                color = CrownLavender
            )
            Text(
                text = "Explore ten cosmic destinations, record your own chart placements, and save reflections privately on this device.",
                style = MaterialTheme.typography.bodyLarge,
                color = StarlightWhite
            )
        }

        CosmicCard {
            Text(
                text = "Your astrology notes",
                style = MaterialTheme.typography.titleLarge,
                color = CrownLavender
            )
            val sun = state.profile.sunSign.ifBlank { "Not entered" }
            val moon = state.profile.moonSign.ifBlank { "Not entered" }
            val rising = state.profile.risingSign.ifBlank { "Not entered" }
            Text(
                text = "Sun: $sun   •   Moon: $moon   •   Rising: $rising",
                style = MaterialTheme.typography.bodyMedium,
                color = CrownLavender
            )
            AtlasPrimaryButton(
                text = "Open my chart notebook",
                onClick = onOpenChartNotebook,
                testTag = "home_chart_notebook_button"
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            AtlasPrimaryButton(
                text = "Soul Blueprint",
                onClick = onOpenSoulBlueprint,
                modifier = Modifier.weight(1f),
                accentColor = SolarGold,
                testTag = "home_soul_blueprint_button"
            )
            AtlasPrimaryButton(
                text = "Human Design",
                onClick = onOpenHumanDesign,
                modifier = Modifier.weight(1f),
                accentColor = CrownLavender,
                testTag = "home_human_design_button"
            )
        }

        // Learning Progress Overview
        val totalLessons = InnerAtlasContent.COURSES.size * 3
        val doneLessons = InnerAtlasContent.COURSES.keys.sumOf { state.progress[it] ?: 0 }
        CosmicCard {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Learning progress",
                    style = MaterialTheme.typography.titleLarge,
                    color = CrownLavender
                )
                Text(
                    text = "$doneLessons / $totalLessons",
                    style = MaterialTheme.typography.labelLarge,
                    color = NeonCyan
                )
            }
            LinearProgressIndicator(
                progress = { (doneLessons.toFloat() / totalLessons.coerceAtLeast(1)).coerceIn(0f, 1f) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(10.dp)
                    .clip(RoundedCornerShape(6.dp)),
                color = NeonCyan,
                trackColor = Color(0xFF202747)
            )
        }

        // Interactive Labs & Reflective Tools
        CosmicCard(borderColor = NeonCyan.copy(alpha = 0.45f)) {
            Text(
                text = "Interactive Studios & Labs",
                style = MaterialTheme.typography.titleLarge,
                color = NeonCyan
            )
            AtlasPrimaryButton(
                text = "Interactive Chakra Studio",
                onClick = onOpenChakraStudio,
                accentColor = NeonPink,
                icon = Icons.Rounded.SelfImprovement,
                testTag = "home_chakra_studio_button"
            )
            AtlasPrimaryButton(
                text = "Seven Chakra Reflection Journal",
                onClick = onOpenChakraJournal,
                accentColor = NeonPink,
                testTag = "home_chakra_journal_button"
            )
            AtlasPrimaryButton(
                text = "Sacred Geometry Explorer",
                onClick = onOpenSacredGeometry,
                accentColor = WarmOrange,
                icon = Icons.Rounded.Hexagon,
                testTag = "home_sacred_geometry_button"
            )
            AtlasPrimaryButton(
                text = "Interactive Frequency Explorer",
                onClick = onOpenFrequencyLab,
                accentColor = NeonCyan,
                icon = Icons.Rounded.GraphicEq,
                testTag = "home_frequency_button"
            )
            AtlasPrimaryButton(
                text = "Lunar & Cosmic Calendar",
                onClick = onOpenLunarCalendar,
                accentColor = CrownLavender,
                icon = Icons.Rounded.Brightness3,
                testTag = "home_lunar_button"
            )
            AtlasPrimaryButton(
                text = "Guided Meditation Timer",
                onClick = onOpenMeditation,
                accentColor = NeonGreen,
                testTag = "home_meditation_button"
            )
        }

        // 8 Learning Paths
        Text(
            text = "Beginner Learning Paths",
            style = MaterialTheme.typography.headlineSmall,
            color = SolarGold
        )
        InnerAtlasContent.COURSES.entries.forEachIndexed { idx, (courseName, lessons) ->
            val completed = (state.progress[courseName] ?: 0).coerceIn(0, 3)
            val accent = ChakraPalette[idx % ChakraPalette.size]
            CosmicCard(borderColor = accent.copy(alpha = 0.45f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = courseName,
                        style = MaterialTheme.typography.titleLarge,
                        color = CrownLavender
                    )
                    Text(
                        text = "$completed / 3 lessons",
                        style = MaterialTheme.typography.labelLarge,
                        color = accent
                    )
                }
                Text(
                    text = lessons.first(),
                    style = MaterialTheme.typography.bodyMedium,
                    color = StarlightWhite
                )
                AtlasPrimaryButton(
                    text = if (completed > 0) "Continue $courseName →" else "Start $courseName →",
                    onClick = { onOpenCourse(courseName) },
                    accentColor = accent,
                    testTag = "course_btn_${courseName.lowercase().replace(" ", "_")}"
                )
            }
        }

        // Progress, Recommendations, Glossary
        AtlasPrimaryButton(
            text = "My learning dashboard · progress & badges",
            onClick = onOpenLearningDashboard,
            accentColor = NeonGreen,
            testTag = "home_dashboard_button"
        )
        AtlasPrimaryButton(
            text = "My learning recommendations",
            onClick = onOpenRecommendations,
            accentColor = CrownLavender,
            testTag = "home_recommendations_button"
        )
        AtlasPrimaryButton(
            text = "Beginner glossary · explore key terms",
            onClick = onOpenGlossary,
            accentColor = NeonCyan,
            icon = Icons.AutoMirrored.Rounded.MenuBook,
            testTag = "home_glossary_button"
        )
    }
}

@Composable
fun DailyDashboardScreen(
    state: InnerAtlasState,
    promptState: ReflectionPromptUiState,
    isWideLayout: Boolean = false,
    onEnsureDateReset: (String) -> Unit,
    onToggleCompleted: (String, Boolean) -> Unit,
    onSaveReflection: (String, String) -> Unit,
    onGeneratePrompt: (String, String) -> Unit,
    onOpenCourse: (String) -> Unit,
    onOpenChakra: () -> Unit,
    onOpenHumanDesign: () -> Unit,
    onOpenFrequency: () -> Unit,
    onOpenLunar: () -> Unit,
    onOpenProfile: () -> Unit,
    onBack: () -> Unit
) {
    val today = remember { AtlasCalculators.todayIsoString() }
    LaunchedEffect(today) {
        onEnsureDateReset(today)
    }

    val focuses = InnerAtlasContent.DAILY_FOCUSES
    val focus = focuses[AtlasCalculators.dailySeedIndex(focuses.size)]
    var reflectionText by remember(state.dailyDashboard.date, state.dailyDashboard.reflection) {
        mutableStateOf(state.dailyDashboard.reflection)
    }
    var saveMessage by remember { mutableStateOf("") }

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        SectionHeading(
            title = "Your daily Inner Atlas",
            subtitle = "A small, meaningful step across the topics you are exploring",
            onBack = onBack
        )

        AdaptiveTwoPane(
            isWideLayout = isWideLayout,
            leftPane = {
                CosmicCard(borderColor = NeonCyan.copy(alpha = 0.6f)) {
                    Text("Today's learning focus", style = MaterialTheme.typography.titleLarge, color = CrownLavender)
                    Text(today, style = MaterialTheme.typography.labelLarge, color = NeonCyan)
                    Text(focus.title, style = MaterialTheme.typography.titleMedium, color = SolarGold)
                    Text(focus.detail, style = MaterialTheme.typography.bodyLarge, color = StarlightWhite)
                    AtlasPrimaryButton(
                        text = "${focus.actionLabel} →",
                        onClick = {
                            when (focus.targetKey) {
                                "chakra" -> onOpenChakra()
                                "Human Design" -> onOpenHumanDesign()
                                "Frequencies" -> onOpenFrequency()
                                "Lunar Cycles" -> onOpenLunar()
                                else -> onOpenCourse(focus.targetKey)
                            }
                        },
                        testTag = "daily_focus_action_button"
                    )
                }

                CosmicCard {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Checkbox(
                            checked = state.dailyDashboard.completed && state.dailyDashboard.date == today,
                            onCheckedChange = { onToggleCompleted(today, it) },
                            colors = CheckboxDefaults.colors(
                                checkedColor = NeonGreen,
                                uncheckedColor = StarlightMuted,
                                checkmarkColor = MidnightBg
                            ),
                            modifier = Modifier.testTag("daily_completed_checkbox")
                        )
                        Text(
                            text = "I completed today's learning step",
                            style = MaterialTheme.typography.bodyLarge,
                            color = NeonGreen
                        )
                    }
                }

                CosmicCard {
                    Text("Your personal reference points", style = MaterialTheme.typography.titleLarge, color = CrownLavender)
                    val sunDisplay = state.profile.sunSign.ifBlank { "Not entered" }
                    val moonDisplay = state.profile.moonSign.ifBlank { "Not entered" }
                    val risingDisplay = state.profile.risingSign.ifBlank { "Not entered" }
                    Text(
                        text = "Sun: $sunDisplay   •   Moon: $moonDisplay   •   Rising: $risingDisplay",
                        style = MaterialTheme.typography.bodyMedium,
                        color = CrownLavender
                    )
                    val lp = AtlasCalculators.calculateLifePath(state.profile.birthDate)
                    Text(
                        text = if (lp.isNotEmpty()) {
                            "Life Path: $lp (${AtlasCalculators.lifePathMeaning(lp)})"
                        } else {
                            "Life Path: Add a valid birth date in Profile if you want to calculate it"
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = StarlightMuted
                    )
                    AtlasSecondaryButton(
                        text = "Review my profile",
                        onClick = onOpenProfile,
                        modifier = Modifier.fillMaxWidth(),
                        borderColor = NeonCyan
                    )
                }
            },
            rightPane = {
                GeminiReflectionCard(
                    title = "Gemini Daily Prompt",
                    promptState = promptState,
                    onGenerate = {
                        onGeneratePrompt(
                            "Daily Reflection",
                            "Today's learning focus is '${focus.title}' — ${focus.detail}"
                        )
                    },
                    onApplyPrompt = { suggested ->
                        reflectionText = if (reflectionText.isBlank()) suggested else "$reflectionText\n\n$suggested"
                        saveMessage = ""
                    },
                    accentColor = SolarGold
                )

                CosmicCard {
                    Text("My daily reflection", style = MaterialTheme.typography.titleLarge, color = CrownLavender)
                    Text(
                        "What did you learn, notice, or want to question today?",
                        style = MaterialTheme.typography.bodyMedium,
                        color = StarlightMuted
                    )
                    AtlasTextField(
                        label = "Daily journal note",
                        value = reflectionText,
                        onValueChange = {
                            reflectionText = it
                            saveMessage = ""
                        },
                        placeholder = "Write a few thoughts...",
                        singleLine = false,
                        minLines = 4,
                        testTag = "daily_reflection_input"
                    )
                    AtlasPrimaryButton(
                        text = "Save today's reflection",
                        onClick = {
                            onSaveReflection(today, reflectionText)
                            saveMessage = "Daily reflection saved on this device."
                        },
                        accentColor = NeonGreen,
                        testTag = "daily_save_button"
                    )
                    if (saveMessage.isNotEmpty()) {
                        Text(saveMessage, style = MaterialTheme.typography.bodyMedium, color = NeonGreen)
                    }
                }
            }
        )
    }
}

@Composable
fun LearningDashboardScreen(
    state: InnerAtlasState,
    onOpenChartNotebook: () -> Unit,
    onOpenChakraJournal: () -> Unit,
    onBack: () -> Unit
) {
    val totalLessons = InnerAtlasContent.COURSES.size * 3
    val completedLessons = InnerAtlasContent.COURSES.keys.sumOf { (state.progress[it] ?: 0).coerceAtMost(3) }
    val percent = ((completedLessons.toFloat() / totalLessons.coerceAtLeast(1)) * 100f).roundToInt()

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        SectionHeading(
            title = "My learning dashboard",
            subtitle = "Track your progress, celebrate milestones, and revisit your discoveries.",
            onBack = onBack
        )

        CosmicCard(borderColor = NeonCyan.copy(alpha = 0.6f)) {
            Text("Your learning journey", style = MaterialTheme.typography.titleLarge, color = CrownLavender)
            Text(
                text = "$percent% complete  ·  $completedLessons of $totalLessons lessons",
                style = MaterialTheme.typography.headlineSmall,
                color = SolarGold
            )
            LinearProgressIndicator(
                progress = { (completedLessons.toFloat() / totalLessons.coerceAtLeast(1)).coerceIn(0f, 1f) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(14.dp)
                    .clip(RoundedCornerShape(8.dp)),
                color = NeonCyan,
                trackColor = Color(0xFF202747)
            )
            Text(
                "Every lesson is a step forward. You can revisit any path whenever you like.",
                style = MaterialTheme.typography.bodyMedium,
                color = StarlightMuted
            )
        }

        CosmicCard {
            Text("Course progress", style = MaterialTheme.typography.titleLarge, color = CrownLavender)
            InnerAtlasContent.COURSES.keys.forEachIndexed { idx, course ->
                val count = (state.progress[course] ?: 0).coerceIn(0, 3)
                val barColor = ChakraPalette[idx % ChakraPalette.size]
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(course, style = MaterialTheme.typography.bodyLarge, color = StarlightWhite)
                        Text("$count / 3", style = MaterialTheme.typography.labelLarge, color = CrownLavender)
                    }
                    LinearProgressIndicator(
                        progress = { count / 3f },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(9.dp)
                            .clip(RoundedCornerShape(5.dp)),
                        color = barColor,
                        trackColor = Color(0xFF202747)
                    )
                }
            }
        }

        val badges = listOf(
            Triple("First Steps", completedLessons >= 1, "Complete your first lesson."),
            Triple("Curious Explorer", completedLessons >= 4, "Complete four lessons."),
            Triple("Deepening Practice", completedLessons >= 12, "Complete twelve lessons."),
            Triple("Atlas Scholar", completedLessons >= 24, "Complete all eight learning paths.")
        )
        val earnedCount = badges.count { it.second }

        CosmicCard {
            Text("Milestone badges ($earnedCount of ${badges.size})", style = MaterialTheme.typography.titleLarge, color = CrownLavender)
            badges.forEach { (title, unlocked, desc) ->
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = if (unlocked) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                        contentDescription = null,
                        tint = if (unlocked) SolarGold else StarlightMuted
                    )
                    Column {
                        Text(title, style = MaterialTheme.typography.titleMedium, color = if (unlocked) SolarGold else StarlightWhite)
                        Text(desc, style = MaterialTheme.typography.bodyMedium, color = StarlightMuted)
                    }
                }
            }
        }

        val planetCount = InnerAtlasContent.PLANETS.count { !state.chartNotes[it].isNullOrBlank() }
        val houseCount = (1..12).count { !state.chartNotes["House $it"].isNullOrBlank() }
        val aspectSaved = !state.chartNotes["Aspect notes"].isNullOrBlank()

        CosmicCard {
            Text("Saved discoveries", style = MaterialTheme.typography.titleLarge, color = CrownLavender)
            Text("Planet placements: $planetCount / 10", style = MaterialTheme.typography.bodyLarge, color = StarlightWhite)
            Text("House notes: $houseCount / 12", style = MaterialTheme.typography.bodyLarge, color = StarlightWhite)
            Text("Aspect notes: ${if (aspectSaved) "Saved" else "Not started"}", style = MaterialTheme.typography.bodyLarge, color = StarlightWhite)
            Text("Journal reflections: ${state.journalEntries.size}", style = MaterialTheme.typography.bodyLarge, color = StarlightWhite)
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                AtlasPrimaryButton(
                    text = "Chart notebook",
                    onClick = onOpenChartNotebook,
                    modifier = Modifier.weight(1f)
                )
                AtlasPrimaryButton(
                    text = "Open journal",
                    onClick = onOpenChakraJournal,
                    modifier = Modifier.weight(1f),
                    accentColor = NeonPink
                )
            }
        }
    }
}

@Composable
fun RecommendationsScreen(
    state: InnerAtlasState,
    onOpenCourse: (String) -> Unit,
    onOpenProfile: () -> Unit,
    onOpenChakra: () -> Unit,
    onBack: () -> Unit
) {
    val suggestions = remember(state.progress) {
        val list = mutableListOf<Pair<String, String>>()
        for ((course, lessons) in InnerAtlasContent.COURSES) {
            val count = state.progress[course] ?: 0
            if (count < 3 && list.size < 3) {
                val desc = when (count) {
                    0 -> "Start $course: ${lessons.first()}"
                    1 -> "Continue $course with lesson 2: build on the introductory ideas."
                    else -> "Finish $course with lesson 3, then take its knowledge check."
                }
                list.add(course to desc)
            }
        }
        list
    }

    val missingFields = remember(state.profile) {
        buildList {
            if (state.profile.birthDate.isBlank()) add("birth date")
            if (state.profile.birthTime.isBlank()) add("birth time")
            if (state.profile.birthplace.isBlank()) add("birthplace")
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        SectionHeading(
            title = "Your next steps",
            subtitle = "A gentle learning path based on the details and progress you choose to save.",
            onBack = onBack
        )

        CosmicCard {
            if (suggestions.isEmpty()) {
                Text("You completed all eight learning paths!", style = MaterialTheme.typography.titleLarge, color = NeonGreen)
                Text(
                    "Choose a topic to revisit, add more notes to your chart notebook, or use the glossary to explore unfamiliar ideas.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = StarlightWhite
                )
            } else {
                Text("Suggested lessons", style = MaterialTheme.typography.titleLarge, color = CrownLavender)
                suggestions.forEach { (course, text) ->
                    Text("• $text", style = MaterialTheme.typography.bodyMedium, color = CrownLavender)
                    AtlasPrimaryButton(
                        text = "Open $course →",
                        onClick = { onOpenCourse(course) }
                    )
                }
            }
        }

        CosmicCard {
            if (missingFields.isNotEmpty()) {
                Text("Optional profile details", style = MaterialTheme.typography.titleLarge, color = CrownLavender)
                Text(
                    "Your profile is missing ${missingFields.joinToString(", ")}. You can add these if you want a more complete personal notebook. They are not required to learn.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = StarlightMuted
                )
            } else {
                Text("Profile notebook", style = MaterialTheme.typography.titleLarge, color = CrownLavender)
                Text(
                    "You have entered a birth date, time and birthplace. Your chart placements are still entered manually in this version; these details do not trigger automatic chart calculations.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = StarlightMuted
                )
            }
            Text("A reflection prompt", style = MaterialTheme.typography.titleMedium, color = SolarGold)
            Text(
                "Which idea from your latest lesson felt useful, surprising, or worth questioning? Write a few sentences in your journal.",
                style = MaterialTheme.typography.bodyLarge,
                color = StarlightWhite
            )
            AtlasPrimaryButton(text = "Review my profile", onClick = onOpenProfile)
            AtlasPrimaryButton(text = "Open chakra reflection journal", onClick = onOpenChakra, accentColor = NeonPink)
        }
    }
}

@Composable
fun GlossaryScreen(
    onBack: () -> Unit
) {
    var query by remember { mutableStateOf("") }
    val filteredTerms = remember(query) {
        val q = query.trim().lowercase()
        InnerAtlasContent.GLOSSARY.entries.filter { (term, def) ->
            q.isEmpty() || term.lowercase().contains(q) || def.lowercase().contains(q)
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        SectionHeading(
            title = "Beginner glossary",
            subtitle = "Search key words used throughout Inner Atlas.",
            onBack = onBack
        )

        CosmicCard {
            AtlasTextField(
                label = "Search terms",
                value = query,
                onValueChange = { query = it },
                placeholder = "Search terms, e.g. Ascendant or frequency",
                testTag = "glossary_search_input"
            )
        }

        if (filteredTerms.isEmpty()) {
            CosmicCard {
                Text("No matching terms. Try another word.", style = MaterialTheme.typography.bodyLarge, color = StarlightMuted)
            }
        } else {
            filteredTerms.forEach { (term, def) ->
                CosmicCard(borderColor = PanelBorder) {
                    Text(term, style = MaterialTheme.typography.titleMedium, color = CrownLavender)
                    Text(def, style = MaterialTheme.typography.bodyMedium, color = StarlightMuted)
                }
            }
        }

        Text(
            "These definitions introduce terms as they are commonly used in the traditions covered here. Some meanings vary between schools and cultures.",
            style = MaterialTheme.typography.bodyMedium,
            color = StarlightMuted
        )
    }
}
