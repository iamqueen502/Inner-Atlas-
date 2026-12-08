package com.example.ui.screens

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AtlasCalculators
import com.example.data.InnerAtlasContent
import com.example.data.InnerAtlasState
import com.example.firebase.ReflectionPromptUiState
import com.example.ui.AudioEngineUiState
import com.example.ui.ChakraTimerUiState
import com.example.ui.MeditationTimerUiState
import com.example.ui.components.ActionChipPill
import com.example.ui.components.AdaptiveTwoPane
import com.example.ui.components.AtlasPrimaryButton
import com.example.ui.components.AtlasSecondaryButton
import com.example.ui.components.AtlasTextField
import com.example.ui.components.CosmicCard
import com.example.ui.components.GeminiReflectionCard
import com.example.ui.components.SectionHeading
import com.example.ui.theme.ChakraPalette
import com.example.ui.theme.CrownLavender
import com.example.ui.theme.MidnightBg
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonGreen
import com.example.ui.theme.NeonPink
import com.example.ui.theme.SolarGold
import com.example.ui.theme.StarlightMuted
import com.example.ui.theme.StarlightWhite
import kotlinx.coroutines.delay
import java.util.Locale
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ChakraStudioScreen(
    state: InnerAtlasState,
    timerState: ChakraTimerUiState,
    audioState: AudioEngineUiState,
    promptState: ReflectionPromptUiState,
    isWideLayout: Boolean = false,
    onSelectChakra: (Int) -> Unit,
    onStartBreathing: () -> Unit,
    onStopBreathing: () -> Unit,
    onToggleChimes: () -> Unit,
    onSelectSessionDuration: (Int) -> Unit,
    onToggleSessionTimer: () -> Unit,
    onResetSessionTimer: () -> Unit,
    onSaveReflection: (String) -> Unit,
    onGeneratePrompt: (String, String) -> Unit,
    onStopAllTimers: () -> Unit,
    onBack: () -> Unit
) {
    DisposableEffect(Unit) {
        onDispose { onStopAllTimers() }
    }

    val spaces = InnerAtlasContent.CHAKRA_SPACES
    val idx = state.chakraStudio.selected.coerceIn(0, spaces.lastIndex)
    val selectedSpace = spaces[idx]
    var notes by remember(state.chakraStudio.reflection) { mutableStateOf(state.chakraStudio.reflection) }
    var saveStatus by remember { mutableStateOf("") }

    val orbScale by animateFloatAsState(
        targetValue = when {
            !timerState.breathRunning -> 1.0f
            timerState.breathIn -> 1.32f
            else -> 0.78f
        },
        animationSpec = tween(durationMillis = 3800, easing = FastOutSlowInEasing),
        label = "chakraBreathOrb"
    )

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        SectionHeading(
            title = "Chakra Studio",
            subtitle = "Seven colorful reflection spaces with guided breathing and gentle chime cues",
            onBack = onBack
        )

        CosmicCard {
            Text("Explore at your own pace", style = MaterialTheme.typography.titleLarge, color = CrownLavender)
            Text(
                "Choose a chakra theme, read its reflection prompt, and use the breathing guide with optional chime cues if comfortable. These activities are for mindfulness and learning, not medical treatment or diagnosis.",
                color = StarlightMuted
            )
        }

        AdaptiveTwoPane(
            isWideLayout = isWideLayout,
            leftPane = {
                CosmicCard(borderColor = selectedSpace.color.copy(alpha = 0.7f)) {
                    Text("Choose your chakra space", style = MaterialTheme.typography.titleLarge, color = CrownLavender)
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        spaces.forEachIndexed { i, space ->
                            ActionChipPill(
                                label = space.title.substringBefore(" ·"),
                                selected = i == idx,
                                onClick = { onSelectChakra(i) },
                                accentColor = space.color
                            )
                        }
                    }

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(7.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(selectedSpace.color)
                    )

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(152.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Canvas(modifier = Modifier.size(144.dp)) {
                            val center = Offset(size.width * 0.5f, size.height * 0.5f)
                            val baseR = size.minDimension * 0.28f * orbScale
                            drawCircle(
                                brush = Brush.radialGradient(
                                    colors = listOf(
                                        selectedSpace.color.copy(alpha = 0.34f),
                                        selectedSpace.color.copy(alpha = 0.08f),
                                        Color.Transparent
                                    ),
                                    center = center,
                                    radius = baseR * 1.65f
                                ),
                                radius = baseR * 1.65f,
                                center = center
                            )
                            drawCircle(
                                color = selectedSpace.color.copy(alpha = if (timerState.breathRunning) 0.72f else 0.38f),
                                radius = baseR,
                                center = center,
                                style = Stroke(width = 3f)
                            )
                            drawCircle(
                                color = selectedSpace.color.copy(alpha = 0.35f),
                                radius = baseR * 1.28f,
                                center = center,
                                style = Stroke(width = 1.6f)
                            )
                        }
                        Text(
                            text = "✦",
                            fontSize = 54.sp,
                            color = selectedSpace.color,
                            modifier = Modifier.graphicsLayer {
                                scaleX = orbScale
                                scaleY = orbScale
                            }
                        )
                    }

                    val breathStatus = when {
                        !timerState.breathRunning -> "Ready when you are"
                        timerState.breathIn -> "Breathe in gently (4s)"
                        else -> "Breathe out gently (4s)"
                    }
                    Text(
                        text = breathStatus,
                        style = MaterialTheme.typography.titleMedium,
                        color = selectedSpace.color,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Text(selectedSpace.title, style = MaterialTheme.typography.titleLarge, color = CrownLavender)
                    Text(selectedSpace.lesson, color = StarlightMuted)
                    Text(selectedSpace.prompt, style = MaterialTheme.typography.bodyLarge, color = StarlightWhite)
                }

                CosmicCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Guided breathing", style = MaterialTheme.typography.titleLarge, color = CrownLavender)
                        ActionChipPill(
                            label = if (audioState.chakraChimesEnabled) "Chimes On" else "Chimes Muted",
                            selected = audioState.chakraChimesEnabled,
                            onClick = onToggleChimes,
                            accentColor = NeonCyan,
                            modifier = Modifier.testTag("chakra_chime_toggle")
                        )
                    }
                    Text(
                        "A gentle four-second inhale and four-second exhale rhythm with optional singing-bowl transition cues. Breathe naturally without forcing.",
                        color = StarlightMuted
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                        AtlasPrimaryButton(
                            text = "Start breathing",
                            onClick = onStartBreathing,
                            modifier = Modifier.weight(1f),
                            accentColor = selectedSpace.color
                        )
                        AtlasSecondaryButton(
                            text = "Stop",
                            onClick = onStopBreathing,
                            modifier = Modifier.weight(1f),
                            borderColor = StarlightMuted
                        )
                    }
                }
            },
            rightPane = {
                CosmicCard {
                    Text("Timed reflection session", style = MaterialTheme.typography.titleLarge, color = CrownLavender)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(180 to "3 min", 300 to "5 min", 600 to "10 min").forEach { (sec, label) ->
                            ActionChipPill(
                                label = label,
                                selected = timerState.selectedDurationSec == sec,
                                onClick = { onSelectSessionDuration(sec) },
                                accentColor = NeonGreen
                            )
                        }
                    }
                    val mins = timerState.remainingSec / 60
                    val secs = timerState.remainingSec % 60
                    Text(
                        text = String.format(Locale.US, "%02d:%02d", mins, secs),
                        style = MaterialTheme.typography.displaySmall,
                        color = NeonGreen,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Text(
                        text = "Completed sessions: ${state.chakraStudio.sessions} · Minutes practiced: ${state.chakraStudio.minutes}",
                        color = StarlightMuted,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                        AtlasPrimaryButton(
                            text = if (timerState.isRunning) "Pause session" else "Start session",
                            onClick = onToggleSessionTimer,
                            modifier = Modifier.weight(1f),
                            accentColor = NeonGreen
                        )
                        AtlasSecondaryButton(
                            text = "Reset",
                            onClick = onResetSessionTimer,
                            modifier = Modifier.weight(1f),
                            borderColor = NeonCyan
                        )
                    }
                }

                GeminiReflectionCard(
                    title = "Gemini Chakra Prompt",
                    promptState = promptState,
                    onGenerate = {
                        onGeneratePrompt("Chakra Studio", "${selectedSpace.title} — ${selectedSpace.lesson}")
                    },
                    onApplyPrompt = { suggested ->
                        notes = if (notes.isBlank()) suggested else "$notes\n\n$suggested"
                        saveStatus = ""
                    },
                    accentColor = selectedSpace.color
                )

                CosmicCard {
                    Text("My chakra reflection", style = MaterialTheme.typography.titleLarge, color = CrownLavender)
                    AtlasTextField(
                        label = "Studio notes",
                        value = notes,
                        onValueChange = {
                            notes = it
                            saveStatus = ""
                        },
                        placeholder = "Write what you noticed or learned...",
                        singleLine = false,
                        minLines = 3
                    )
                    AtlasPrimaryButton(
                        text = "Save my Chakra Studio reflection",
                        onClick = {
                            onSaveReflection(notes)
                            saveStatus = "Saved ✓"
                        },
                        accentColor = selectedSpace.color
                    )
                    if (saveStatus.isNotEmpty()) {
                        Text(saveStatus, color = NeonGreen)
                    }
                }
            }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ChakraJournalScreen(
    state: InnerAtlasState,
    onAddEntry: (String, String) -> Unit,
    onBack: () -> Unit
) {
    val spaces = InnerAtlasContent.CHAKRA_SPACES
    var selectedIdx by remember { mutableStateOf(0) }
    val selected = spaces[selectedIdx]
    var entryText by remember { mutableStateOf("") }
    var feedback by remember { mutableStateOf("") }

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        SectionHeading(
            title = "Chakra reflection",
            subtitle = "Choose a theme and write a private reflection.",
            onBack = onBack
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            ChakraPalette.forEach { c ->
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(8.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(c)
                )
            }
        }

        CosmicCard(borderColor = selected.color.copy(alpha = 0.7f)) {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                spaces.forEachIndexed { idx, space ->
                    ActionChipPill(
                        label = space.shortTitle,
                        selected = idx == selectedIdx,
                        onClick = {
                            selectedIdx = idx
                            feedback = ""
                        },
                        accentColor = space.color
                    )
                }
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(selected.color)
            )
            Text(
                text = feedback.ifEmpty { selected.journalPrompt },
                style = MaterialTheme.typography.titleMedium,
                color = selected.color
            )
            AtlasTextField(
                label = "Private journal entry",
                value = entryText,
                onValueChange = { entryText = it },
                placeholder = "Write your reflection...",
                singleLine = false,
                minLines = 4,
                accentColor = NeonPink,
                testTag = "chakra_journal_input"
            )
            Text(
                "Saved reflections: ${state.journalEntries.size}",
                style = MaterialTheme.typography.bodyMedium,
                color = StarlightMuted
            )
            AtlasPrimaryButton(
                text = "Save reflection",
                onClick = {
                    if (entryText.trim().isEmpty()) {
                        feedback = "Write a few words before saving."
                    } else {
                        onAddEntry(selected.shortTitle, entryText)
                        entryText = ""
                        feedback = "Saved privately on this device."
                    }
                },
                accentColor = NeonPink,
                testTag = "chakra_journal_save_button"
            )
            state.journalEntries.takeLast(5).reversed().forEach { entry ->
                Text(entry, style = MaterialTheme.typography.bodyMedium, color = StarlightMuted)
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SacredGeometryScreen(
    state: InnerAtlasState,
    onSelectForm: (Int) -> Unit,
    onSaveReflection: (String) -> Unit,
    onBack: () -> Unit
) {
    val forms = InnerAtlasContent.SACRED_GEOMETRY_FORMS
    val idx = state.sacredGeometry.selected.coerceIn(0, forms.lastIndex)
    val currentForm = forms[idx]
    var notes by remember(state.sacredGeometry.reflection) { mutableStateOf(state.sacredGeometry.reflection) }
    var saveStatus by remember { mutableStateOf("") }

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        SectionHeading(
            title = "Sacred Geometry",
            subtitle = "Explore geometric forms, symmetry and cultural symbolism",
            onBack = onBack
        )

        CosmicCard {
            Text("Mathematics and symbolic art", style = MaterialTheme.typography.titleLarge, color = CrownLavender)
            Text(
                "Across many cultures, simple compass-and-straightedge shapes—circles, polygons and spirals—have been studied for their geometric symmetry and used in architecture, art and contemplative symbolism. These patterns are educational and artistic frameworks, not scientific claims of physical energy or healing.",
                color = StarlightMuted
            )
        }

        CosmicCard(borderColor = NeonCyan.copy(alpha = 0.55f)) {
            Text("Choose a geometric form", style = MaterialTheme.typography.titleLarge, color = CrownLavender)
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                forms.forEachIndexed { i, form ->
                    ActionChipPill(
                        label = form.title,
                        selected = i == idx,
                        onClick = { onSelectForm(i) },
                        accentColor = NeonCyan
                    )
                }
            }

            SacredGeometryCanvas(
                shapeIdx = idx,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(290.dp)
                    .testTag("sacred_geometry_canvas")
            )

            Text(currentForm.title, style = MaterialTheme.typography.titleLarge, color = SolarGold)
            Text(currentForm.summary, style = MaterialTheme.typography.bodyLarge, color = StarlightWhite)
        }

        CosmicCard {
            Text("Your geometry reflection", style = MaterialTheme.typography.titleLarge, color = CrownLavender)
            Text(
                "Where have you noticed symmetry, spirals or geometric patterns in art, nature or design?",
                color = StarlightMuted
            )
            AtlasTextField(
                label = "Observation",
                value = notes,
                onValueChange = {
                    notes = it
                    saveStatus = ""
                },
                placeholder = "Write a private observation...",
                singleLine = false,
                minLines = 3
            )
            AtlasPrimaryButton(
                text = "Save my geometry reflection",
                onClick = {
                    onSaveReflection(notes)
                    saveStatus = "Geometry reflection saved on this device."
                },
                accentColor = NeonGreen
            )
            if (saveStatus.isNotEmpty()) {
                Text(saveStatus, color = NeonGreen)
            }
        }
    }
}

@Composable
private fun SacredGeometryCanvas(
    shapeIdx: Int,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val center = Offset(size.width * 0.5f, size.height * 0.5f)
        val baseR = min(size.width, size.height) * 0.22f
        val tau = (2.0 * PI).toFloat()

        when (shapeIdx) {
            0 -> {
                // Vesica Piscis
                val r = baseR * 1.15f
                val c1 = Offset(center.x - r * 0.5f, center.y)
                val c2 = Offset(center.x + r * 0.5f, center.y)
                drawCircle(color = NeonCyan, radius = r, center = c1, style = Stroke(width = 3f))
                drawCircle(color = NeonPink, radius = r, center = c2, style = Stroke(width = 3f))
                drawLine(
                    color = SolarGold,
                    start = Offset(center.x, center.y - r * 0.866f),
                    end = Offset(center.x, center.y + r * 0.866f),
                    strokeWidth = 3f
                )
                drawLine(color = CrownLavender, start = c1, end = c2, strokeWidth = 2.2f)
            }
            1 -> {
                // Seed of Life
                drawCircle(color = SolarGold, radius = baseR, center = center, style = Stroke(width = 3f))
                for (i in 0 until 6) {
                    val angle = i * tau / 6f - (PI / 2.0).toFloat()
                    val petalCenter = Offset(center.x + cos(angle) * baseR, center.y + sin(angle) * baseR)
                    drawCircle(
                        color = if (i % 2 == 0) NeonCyan else CrownLavender,
                        radius = baseR,
                        center = petalCenter,
                        style = Stroke(width = 2.6f)
                    )
                }
                drawCircle(
                    color = StarlightMuted.copy(alpha = 0.45f),
                    radius = baseR * 2f,
                    center = center,
                    style = Stroke(width = 2.2f)
                )
            }
            2 -> {
                // Metatron's Lattice (13 circles + connecting lines)
                val pts = mutableListOf(center)
                val nodeR = baseR * 0.34f
                for (i in 0 until 6) {
                    val angle = i * tau / 6f - (PI / 2.0).toFloat()
                    pts.add(Offset(center.x + cos(angle) * baseR, center.y + sin(angle) * baseR))
                }
                for (i in 0 until 6) {
                    val angle = i * tau / 6f - (PI / 2.0).toFloat()
                    pts.add(Offset(center.x + cos(angle) * baseR * 1.92f, center.y + sin(angle) * baseR * 1.92f))
                }
                val lineColor = NeonCyan.copy(alpha = 0.32f)
                for (a in pts.indices) {
                    for (b in a + 1 until pts.size) {
                        drawLine(color = lineColor, start = pts[a], end = pts[b], strokeWidth = 1.5f)
                    }
                }
                pts.forEachIndexed { idx, pt ->
                    val ringColor = when {
                        idx == 0 -> SolarGold
                        idx <= 6 -> CrownLavender
                        else -> NeonPink
                    }
                    drawCircle(color = ringColor, radius = nodeR, center = pt, style = Stroke(width = 2.6f))
                }
            }
            else -> {
                // Fibonacci Golden Spiral Approximation
                val fib = listOf(1f, 1f, 2f, 3f, 5f, 8f, 13f)
                val unit = min(size.width, size.height) * 0.036f
                var arcCenter = Offset(center.x + unit * 2.5f, center.y + unit * 1.0f)
                var prevR = 0f
                val boxColor = NeonCyan.copy(alpha = 0.30f)
                fib.forEachIndexed { i, f ->
                    val currR = f * unit
                    val thetaRad = i * (PI / 2.0).toFloat()
                    if (i > 0) {
                        arcCenter = Offset(
                            arcCenter.x + cos(thetaRad) * (prevR - currR),
                            arcCenter.y + sin(thetaRad) * (prevR - currR)
                        )
                    }
                    val p1 = Offset(arcCenter.x + cos(thetaRad) * currR, arcCenter.y + sin(thetaRad) * currR)
                    val p2 = Offset(
                        arcCenter.x + cos(thetaRad + (PI / 2.0).toFloat()) * currR,
                        arcCenter.y + sin(thetaRad + (PI / 2.0).toFloat()) * currR
                    )
                    val corner = Offset(p1.x + (p2.x - arcCenter.x), p1.y + (p2.y - arcCenter.y))
                    val left = min(arcCenter.x, corner.x)
                    val top = min(arcCenter.y, corner.y)
                    val w = kotlin.math.abs(corner.x - arcCenter.x)
                    val h = kotlin.math.abs(corner.y - arcCenter.y)
                    drawRect(
                        color = boxColor,
                        topLeft = Offset(left, top),
                        size = Size(w, h),
                        style = Stroke(width = 1.4f)
                    )
                    val rect = Rect(
                        left = arcCenter.x - currR,
                        top = arcCenter.y - currR,
                        right = arcCenter.x + currR,
                        bottom = arcCenter.y + currR
                    )
                    drawArc(
                        color = SolarGold,
                        startAngle = i * 90f,
                        sweepAngle = 90f,
                        useCenter = false,
                        topLeft = rect.topLeft,
                        size = rect.size,
                        style = Stroke(width = 3.2f)
                    )
                    prevR = currR
                }
            }
        }
    }
}

@Composable
fun FrequencyExplorerScreen(
    state: InnerAtlasState,
    audioState: AudioEngineUiState,
    isWideLayout: Boolean = false,
    onPreviewHz: (Float) -> Unit,
    onUpdateHz: (Float) -> Unit,
    onToggleTone: (Float) -> Unit,
    onStopTone: () -> Unit,
    onSaveReflection: (String) -> Unit,
    onOpenCourse: () -> Unit,
    onBack: () -> Unit
) {
    DisposableEffect(Unit) {
        onDispose { onStopTone() }
    }

    var hz by remember(state.frequencyLab.hz) { mutableFloatStateOf(state.frequencyLab.hz) }
    var notes by remember(state.frequencyLab.reflection) { mutableStateOf(state.frequencyLab.reflection) }
    var savedMsg by remember { mutableStateOf("") }
    val metrics = remember(hz) { AtlasCalculators.computeFrequencyMetrics(hz) }

    var wavePhase by remember { mutableFloatStateOf(0f) }
    LaunchedEffect(audioState.isTonePlaying) {
        while (audioState.isTonePlaying) {
            delay(16L)
            wavePhase += 0.14f
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        SectionHeading(
            title = "Frequency explorer",
            subtitle = "Listen to pure sine tones and explore cycles per second, period and wavelength",
            onBack = onBack
        )

        CosmicCard {
            Text("A hands-on sound science lesson", style = MaterialTheme.typography.titleLarge, color = CrownLavender)
            Text(
                "Frequency tells you how many repeating cycles happen each second, measured in hertz (Hz). Adjust the slider or presets to compare pitch and wave geometry; this is an educational acoustics tool, not a medical claim.",
                color = StarlightWhite
            )
        }

        AdaptiveTwoPane(
            isWideLayout = isWideLayout,
            leftPane = {
                CosmicCard(borderColor = NeonCyan.copy(alpha = 0.6f)) {
                    Text("Synthesizer & waveform", style = MaterialTheme.typography.titleLarge, color = CrownLavender)
                    Text("Selected frequency: ${metrics.hz} Hz", style = MaterialTheme.typography.titleMedium, color = NeonCyan)

                    Canvas(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(84.dp)
                    ) {
                        val cycles = 1f + (hz - 40f) / 140f
                        val midY = size.height * 0.5f
                        val amp = size.height * 0.36f
                        val steps = 110
                        var prev = Offset(0f, midY - sin(wavePhase) * amp)
                        for (i in 1..steps) {
                            val t = i.toFloat() / steps
                            val x = t * size.width
                            val y = midY - sin(t * cycles * 2f * PI.toFloat() + wavePhase) * amp
                            val cur = Offset(x, y)
                            drawLine(
                                color = if (audioState.isTonePlaying) SolarGold else NeonCyan,
                                start = prev,
                                end = cur,
                                strokeWidth = if (audioState.isTonePlaying) 3.2f else 2.5f
                            )
                            prev = cur
                        }
                    }

                    AtlasPrimaryButton(
                        text = if (audioState.isTonePlaying) "Stop Tone (${metrics.hz} Hz)" else "Play Pure Sine Tone (${metrics.hz} Hz)",
                        onClick = { onToggleTone(hz) },
                        accentColor = if (audioState.isTonePlaying) NeonPink else NeonCyan,
                        icon = if (audioState.isTonePlaying) Icons.Rounded.Stop else Icons.Rounded.VolumeUp,
                        testTag = "frequency_play_button"
                    )

                    Slider(
                        value = hz,
                        onValueChange = {
                            hz = it
                            onPreviewHz(it)
                        },
                        onValueChangeFinished = { onUpdateHz(hz) },
                        valueRange = 40f..1000f,
                        colors = SliderDefaults.colors(
                            thumbColor = SolarGold,
                            activeTrackColor = NeonCyan,
                            inactiveTrackColor = Color(0xFF202747)
                        )
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        listOf(110, 220, 440, 880).forEach { preset ->
                            AtlasSecondaryButton(
                                text = "$preset Hz",
                                onClick = {
                                    hz = preset.toFloat()
                                    onPreviewHz(hz)
                                    onUpdateHz(hz)
                                },
                                modifier = Modifier.weight(1f),
                                borderColor = if (metrics.hz == preset) SolarGold else NeonCyan.copy(alpha = 0.5f),
                                textColor = if (metrics.hz == preset) SolarGold else StarlightWhite
                            )
                        }
                    }
                }
            },
            rightPane = {
                CosmicCard {
                    Text("Acoustic telemetry", style = MaterialTheme.typography.titleLarge, color = CrownLavender)
                    Text("Cycles each second: ${metrics.hz} Hz", color = SolarGold)
                    Text(String.format(Locale.US, "Time for one cycle: %.2f milliseconds", metrics.periodMs), color = CrownLavender)
                    Text(String.format(Locale.US, "Approximate wavelength in air: %.2f metres", metrics.wavelengthMeters), color = NeonGreen)
                    Text(metrics.rangeNote, style = MaterialTheme.typography.bodyMedium, color = StarlightMuted)
                }

                CosmicCard {
                    Text("Your listening and learning notes", style = MaterialTheme.typography.titleLarge, color = CrownLavender)
                    Text(
                        "Record what you notice across low, mid, and high tones without assuming any frequency causes a physical or emotional cure.",
                        color = StarlightMuted
                    )
                    AtlasTextField(
                        label = "Frequency notes",
                        value = notes,
                        onValueChange = {
                            notes = it
                            savedMsg = ""
                        },
                        placeholder = "What did you notice? What would you like to learn next?",
                        singleLine = false,
                        minLines = 3
                    )
                    AtlasPrimaryButton(
                        text = "Save my frequency reflection",
                        onClick = {
                            onSaveReflection(notes)
                            savedMsg = "Saved ✓"
                        }
                    )
                    if (savedMsg.isNotEmpty()) {
                        Text(savedMsg, color = NeonGreen)
                    }
                }

                AtlasPrimaryButton(text = "Take the frequency beginner lessons", onClick = onOpenCourse)
            }
        )
    }
}

@Composable
fun LunarCalendarScreen(
    state: InnerAtlasState,
    promptState: ReflectionPromptUiState,
    isWideLayout: Boolean = false,
    onSaveDate: (String) -> Unit,
    onSaveReflection: (String) -> Unit,
    onGeneratePrompt: (String, String) -> Unit,
    onOpenCourse: () -> Unit,
    onBack: () -> Unit
) {
    val initialDate = state.lunarCalendar.date.ifBlank { AtlasCalculators.todayIsoString() }
    var dateInput by remember(state.lunarCalendar.date) { mutableStateOf(initialDate) }
    var activeDate by remember(state.lunarCalendar.date) { mutableStateOf(initialDate) }
    val snapshot = remember(activeDate) { AtlasCalculators.calculateLunarSnapshot(activeDate) }
    var reflection by remember(state.lunarCalendar.reflection) { mutableStateOf(state.lunarCalendar.reflection) }
    var savedMsg by remember { mutableStateOf("") }

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        SectionHeading(
            title = "Lunar & cosmic calendar",
            subtitle = "Explore an approximate Moon phase and the seasonal zodiac calendar",
            onBack = onBack
        )

        CosmicCard {
            Text("A date-based learning tool", style = MaterialTheme.typography.titleLarge, color = CrownLavender)
            Text(
                "Choose a calendar date to explore the Moon's approximate phase and the commonly used tropical Sun-sign season. The phase estimate uses a fixed reference new Moon and average synodic month; it is not a precision astronomical ephemeris.",
                color = StarlightWhite
            )
        }

        AdaptiveTwoPane(
            isWideLayout = isWideLayout,
            leftPane = {
                CosmicCard {
                    Text("Choose a date", style = MaterialTheme.typography.titleLarge, color = CrownLavender)
                    AtlasTextField(
                        label = "Date (YYYY-MM-DD)",
                        value = dateInput,
                        onValueChange = { dateInput = it },
                        placeholder = "Enter a date to explore",
                        testTag = "lunar_date_input"
                    )
                    AtlasPrimaryButton(
                        text = "Explore this date",
                        onClick = {
                            activeDate = dateInput.trim()
                            if (AtlasCalculators.calculateLunarSnapshot(activeDate).valid) {
                                onSaveDate(activeDate)
                            }
                        },
                        testTag = "lunar_explore_button"
                    )
                }

                CosmicCard(borderColor = CrownLavender.copy(alpha = 0.55f)) {
                    Text("Your sky snapshot", style = MaterialTheme.typography.titleLarge, color = CrownLavender)
                    if (snapshot.valid) {
                        Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                            Canvas(modifier = Modifier.size(84.dp)) {
                                val r = size.minDimension * 0.42f
                                val c = Offset(size.width * 0.5f, size.height * 0.5f)
                                drawCircle(color = Color(0xFF1F264A), radius = r, center = c)
                                val lit = snapshot.illumination.toFloat().coerceIn(0f, 1f)
                                drawCircle(
                                    brush = Brush.radialGradient(
                                        listOf(SolarGold.copy(alpha = 0.25f + lit * 0.75f), CrownLavender.copy(alpha = 0.15f + lit * 0.45f))
                                    ),
                                    radius = r * (0.25f + lit * 0.75f),
                                    center = c
                                )
                                drawCircle(color = StarlightMuted, radius = r, center = c, style = Stroke(width = 2f))
                            }
                        }
                        Text("☾ ${snapshot.phase}", style = MaterialTheme.typography.headlineSmall, color = NeonCyan)
                        Text(
                            String.format(Locale.US, "Approximate illuminated portion: %.0f%%", snapshot.illumination * 100.0),
                            color = SolarGold
                        )
                        Text(
                            String.format(Locale.US, "%s · Lunar age about %.1f days of a 29.53-day average cycle.", snapshot.direction, snapshot.ageDays),
                            color = StarlightMuted
                        )
                        Text("Tropical Sun-sign season: ${snapshot.sunSign}", style = MaterialTheme.typography.titleMedium, color = CrownLavender)
                        Text(snapshot.signNote, color = StarlightMuted)
                        Text(
                            "Snapshot for $activeDate · Moon phase is approximate; local visibility depends on location and time.",
                            color = NeonPink
                        )
                    } else {
                        Text("Please enter a real date in YYYY-MM-DD format.", color = NeonPink)
                    }
                }
            },
            rightPane = {
                GeminiReflectionCard(
                    title = "Gemini Lunar Prompt",
                    promptState = promptState,
                    onGenerate = {
                        val ctx = if (snapshot.valid) {
                            "Lunar Calendar for $activeDate — ${snapshot.phase} (${snapshot.direction}), Sun-sign season ${snapshot.sunSign}"
                        } else {
                            "Lunar Calendar — reflecting on natural rhythms and seasonal cycles"
                        }
                        onGeneratePrompt("Lunar Calendar", ctx)
                    },
                    onApplyPrompt = { suggested ->
                        reflection = if (reflection.isBlank()) suggested else "$reflection\n\n$suggested"
                        savedMsg = ""
                    },
                    accentColor = CrownLavender
                )

                CosmicCard {
                    Text("Your lunar reflection", style = MaterialTheme.typography.titleLarge, color = CrownLavender)
                    Text(
                        "Use this as a journaling prompt, not as a prediction. What are you noticing, learning or choosing to focus on today?",
                        color = StarlightWhite
                    )
                    AtlasTextField(
                        label = "Lunar journal",
                        value = reflection,
                        onValueChange = {
                            reflection = it
                            savedMsg = ""
                        },
                        placeholder = "Write a private reflection...",
                        singleLine = false,
                        minLines = 3
                    )
                    AtlasPrimaryButton(
                        text = "Save my lunar reflection",
                        onClick = {
                            onSaveReflection(reflection)
                            savedMsg = "Saved ✓"
                        }
                    )
                    if (savedMsg.isNotEmpty()) {
                        Text(savedMsg, color = NeonGreen)
                    }
                }

                AtlasPrimaryButton(text = "Learn lunar cycle basics", onClick = onOpenCourse)
            }
        )
    }
}

@Composable
fun MeditationTimerScreen(
    timerState: MeditationTimerUiState,
    onResetOnOpen: () -> Unit,
    onSelectDuration: (Int) -> Unit,
    onToggleTimer: () -> Unit,
    onResetTimer: () -> Unit,
    onBack: () -> Unit
) {
    LaunchedEffect(Unit) {
        onResetOnOpen()
    }

    val mins = timerState.remainingSec / 60
    val secs = timerState.remainingSec % 60

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        SectionHeading(
            title = "A quiet moment",
            subtitle = "Choose a duration and rest your attention on a comfortable anchor.",
            onBack = onBack
        )

        CosmicCard(borderColor = NeonGreen.copy(alpha = 0.6f)) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(180 to "3 minutes", 300 to "5 minutes", 600 to "10 minutes").forEach { (sec, label) ->
                    ActionChipPill(
                        label = label,
                        selected = timerState.selectedDurationSec == sec,
                        onClick = { onSelectDuration(sec) },
                        accentColor = NeonGreen
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = String.format(Locale.US, "%02d:%02d", mins, secs),
                style = MaterialTheme.typography.displaySmall.copy(fontSize = 48.sp, fontWeight = FontWeight.Bold),
                color = NeonGreen,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("meditation_clock_text")
            )
            Spacer(modifier = Modifier.height(6.dp))

            AtlasPrimaryButton(
                text = if (timerState.isRunning) "Pause" else "Start / resume",
                onClick = onToggleTimer,
                accentColor = NeonGreen,
                testTag = "meditation_start_button"
            )
            AtlasSecondaryButton(
                text = "Reset",
                onClick = onResetTimer,
                modifier = Modifier.fillMaxWidth(),
                borderColor = NeonCyan,
                testTag = "meditation_reset_button"
            )
        }
    }
}
