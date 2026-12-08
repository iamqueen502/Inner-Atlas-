package com.example.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AtlasCalculators
import com.example.data.HumanDesignNotes
import com.example.data.InnerAtlasContent
import com.example.data.InnerAtlasState
import com.example.data.UserProfile
import com.example.ui.components.AtlasPrimaryButton
import com.example.ui.components.AtlasSecondaryButton
import com.example.ui.components.AtlasTextField
import com.example.ui.components.CosmicCard
import com.example.ui.components.SectionHeading
import com.example.ui.theme.CosmicPanel
import com.example.ui.theme.CrownLavender
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonGreen
import com.example.ui.theme.NeonPink
import com.example.ui.theme.SolarGold
import com.example.ui.theme.StarlightMuted
import com.example.ui.theme.StarlightWhite
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

@Composable
fun ProfileScreen(
    state: InnerAtlasState,
    onSaveProfile: (UserProfile) -> Unit,
    onBack: () -> Unit
) {
    var name by remember(state.profile) { mutableStateOf(state.profile.name) }
    var birthDate by remember(state.profile) { mutableStateOf(state.profile.birthDate) }
    var birthTime by remember(state.profile) { mutableStateOf(state.profile.birthTime) }
    var birthplace by remember(state.profile) { mutableStateOf(state.profile.birthplace) }
    var timezone by remember(state.profile) { mutableStateOf(state.profile.timezone) }
    var sunSign by remember(state.profile) { mutableStateOf(state.profile.sunSign) }
    var moonSign by remember(state.profile) { mutableStateOf(state.profile.moonSign) }
    var risingSign by remember(state.profile) { mutableStateOf(state.profile.risingSign) }
    var lifePathResult by remember { mutableStateOf("Life Path result appears here.") }

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        SectionHeading(
            title = "Your personal profile",
            subtitle = "Birth details are optional and saved locally.",
            onBack = onBack
        )

        CosmicCard {
            AtlasTextField("Name", name, { name = it }, "Your name", testTag = "profile_name_input")
            AtlasTextField("Birth date (YYYY-MM-DD)", birthDate, { birthDate = it }, "1995-08-21", testTag = "profile_date_input")
            AtlasTextField("Birth time", birthTime, { birthTime = it }, "07:35 AM")
            AtlasTextField("Birthplace", birthplace, { birthplace = it }, "City, region, country")
            AtlasTextField("Birthplace time zone (IANA)", timezone, { timezone = it }, "America/New_York")

            Text("Your Big Three (optional)", style = MaterialTheme.typography.titleLarge, color = CrownLavender)
            Text(
                "Enter placements from a chart source you trust; this app does not calculate them yet.",
                style = MaterialTheme.typography.bodyMedium,
                color = StarlightMuted
            )
            AtlasTextField("Sun sign", sunSign, { sunSign = it }, "Leo")
            AtlasTextField("Moon sign", moonSign, { moonSign = it }, "Pisces")
            AtlasTextField("Rising sign / Ascendant", risingSign, { risingSign = it }, "Libra")

            Text(lifePathResult, style = MaterialTheme.typography.bodyMedium, color = CrownLavender)

            AtlasPrimaryButton(
                text = "Calculate Life Path",
                onClick = {
                    val lp = AtlasCalculators.calculateLifePath(birthDate)
                    lifePathResult = if (lp.isNotEmpty()) {
                        "Life Path $lp — ${AtlasCalculators.lifePathMeaning(lp)}"
                    } else {
                        "Enter a valid date in YYYY-MM-DD format."
                    }
                },
                accentColor = CrownLavender,
                testTag = "profile_calculate_lp_button"
            )
            AtlasPrimaryButton(
                text = "Save profile",
                onClick = {
                    val trimmedDate = birthDate.trim()
                    if (trimmedDate.isNotEmpty() && AtlasCalculators.calculateLifePath(trimmedDate).isEmpty()) {
                        lifePathResult = "Please enter a real date in YYYY-MM-DD format before saving."
                        return@AtlasPrimaryButton
                    }
                    onSaveProfile(
                        UserProfile(
                            name = name.trim(),
                            birthDate = trimmedDate,
                            birthTime = birthTime.trim(),
                            birthplace = birthplace.trim(),
                            timezone = timezone.trim(),
                            sunSign = sunSign.trim(),
                            moonSign = moonSign.trim(),
                            risingSign = risingSign.trim()
                        )
                    )
                    onBack()
                },
                accentColor = NeonGreen,
                testTag = "profile_save_button"
            )
        }
    }
}

@Composable
fun SoulBlueprintScreen(
    state: InnerAtlasState,
    onEditProfile: () -> Unit,
    onOpenCourse: (String) -> Unit,
    onOpenChartNotebook: () -> Unit,
    onOpenChartGuide: () -> Unit,
    onOpenChakraJournal: () -> Unit,
    onOpenHumanDesign: () -> Unit,
    onOpenFrequencyLab: () -> Unit,
    onOpenRecommendations: () -> Unit,
    onBack: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        SectionHeading(
            title = "My personal soul blueprint",
            subtitle = "A living learning snapshot built from details you choose to enter",
            onBack = onBack
        )

        CosmicCard {
            Text("Your blueprint is a learning companion", style = MaterialTheme.typography.titleLarge, color = CrownLavender)
            Text(
                "This page brings your saved profile and chart notes together. Interpretations are symbolic learning prompts, not scientific assessments, predictions or fixed labels. Missing information is shown as not entered—not guessed.",
                style = MaterialTheme.typography.bodyMedium,
                color = StarlightWhite
            )
        }

        CosmicCard {
            Text("Your starting details", style = MaterialTheme.typography.titleLarge, color = CrownLavender)
            Text("Name: ${state.profile.name.ifBlank { "Not entered" }}", color = StarlightWhite)
            Text("Birth date: ${state.profile.birthDate.ifBlank { "Not entered" }}", color = StarlightWhite)
            Text("Birth time: ${state.profile.birthTime.ifBlank { "Not entered" }}", color = StarlightWhite)
            Text("Birthplace: ${state.profile.birthplace.ifBlank { "Not entered" }}", color = StarlightWhite)
            Text("Birthplace time zone: ${state.profile.timezone.ifBlank { "Not entered" }}", color = StarlightMuted)
            AtlasPrimaryButton(text = "Edit my personal profile", onClick = onEditProfile)
        }

        CosmicCard {
            Text("1 · Numerology", style = MaterialTheme.typography.titleLarge, color = CrownLavender)
            val lp = AtlasCalculators.calculateLifePath(state.profile.birthDate)
            if (lp.isNotEmpty()) {
                Text("Your Life Path calculation: $lp", style = MaterialTheme.typography.titleMedium, color = SolarGold)
                Text("Traditional focus: ${AtlasCalculators.lifePathMeaning(lp)}", color = StarlightWhite)
                Text(
                    "Reflection: Which part of this traditional number description resonates with your experience, and which part does not?",
                    color = StarlightMuted
                )
            } else {
                Text(
                    "Add a valid birth date in your profile to calculate a Life Path number, or open the Numerology lessons to learn the method.",
                    color = StarlightWhite
                )
            }
            AtlasPrimaryButton(text = "Learn numerology step by step", onClick = { onOpenCourse("Numerology") })
        }

        CosmicCard {
            Text("2 · Astrology · your Big Three", style = MaterialTheme.typography.titleLarge, color = CrownLavender)
            val bigThree = listOf(
                Triple("Sun", state.profile.sunSign, "identity and vitality"),
                Triple("Moon", state.profile.moonSign, "emotional needs and instincts"),
                Triple("Rising", state.profile.risingSign, "first impressions and approach")
            )
            bigThree.forEach { (label, sign, theme) ->
                Text("$label sign: ${sign.ifBlank { "Not entered" }}", color = CrownLavender)
                if (sign.isNotBlank()) {
                    Text("Traditional theme: $theme", style = MaterialTheme.typography.bodyMedium, color = StarlightMuted)
                }
            }
            Text(
                "These placements are entered by you from a chart source; Inner Atlas does not calculate them in this version.",
                style = MaterialTheme.typography.bodyMedium,
                color = StarlightMuted
            )
            AtlasPrimaryButton(text = "Open my birth-chart notebook", onClick = onOpenChartNotebook)
            AtlasPrimaryButton(text = "Learn how to read my saved chart", onClick = onOpenChartGuide, accentColor = CrownLavender)
        }

        CosmicCard {
            Text("3 · Saved planet placements", style = MaterialTheme.typography.titleLarge, color = CrownLavender)
            val savedPlanets = InnerAtlasContent.PLANETS.mapNotNull { planet ->
                val sign = state.chartNotes[planet].orEmpty()
                if (sign.isNotBlank()) planet to sign else null
            }
            if (savedPlanets.isEmpty()) {
                Text("No planet placements saved yet. Add placements from a trusted chart source in your notebook.", color = StarlightWhite)
            } else {
                savedPlanets.forEach { (planet, sign) ->
                    val role = InnerAtlasContent.PLANET_ROLES[planet] ?: "symbolic theme"
                    Text("$planet in $sign · $role", color = NeonCyan)
                }
                Text("${savedPlanets.size} of ${InnerAtlasContent.PLANETS.size} planet placements recorded.", color = StarlightMuted)
            }
        }

        CosmicCard {
            Text("4 · Seven chakra reflection", style = MaterialTheme.typography.titleLarge, color = CrownLavender)
            Text(
                "Explore seven traditional chakra themes through color, learning and private journaling. Your reflections are personal notes; they are not diagnoses or measures of health.",
                color = StarlightWhite
            )
            AtlasPrimaryButton(text = "Open my neon chakra journal", onClick = onOpenChakraJournal, accentColor = NeonPink)
        }

        CosmicCard {
            Text("5 · Human Design", style = MaterialTheme.typography.titleLarge, color = CrownLavender)
            Text(
                "Human Design uses a BodyGraph and symbolic concepts such as types, strategy, authority and centers. Record only details from a chart source you trust.",
                color = StarlightWhite
            )
            AtlasPrimaryButton(text = "Open my Human Design BodyGraph", onClick = onOpenHumanDesign, accentColor = CrownLavender)
            AtlasPrimaryButton(text = "Start Human Design beginner lessons", onClick = { onOpenCourse("Human Design") })
        }

        CosmicCard {
            Text("6 · Frequencies and sound", style = MaterialTheme.typography.titleLarge, color = CrownLavender)
            Text(
                "Frequency is measured in hertz (Hz), meaning cycles per second. Explore sound and attention as a personal experience; claims that particular frequencies cure illness are not established.",
                color = StarlightWhite
            )
            AtlasPrimaryButton(text = "Open interactive frequency explorer", onClick = onOpenFrequencyLab)
            AtlasPrimaryButton(text = "Learn frequency basics step by step", onClick = { onOpenCourse("Frequencies") })
        }

        CosmicCard {
            Text("Your next reflection", style = MaterialTheme.typography.titleLarge, color = CrownLavender)
            Text(
                "What would you like to understand more deeply about yourself? Choose one topic, learn one small idea, and write what you think about it.",
                color = StarlightWhite
            )
            AtlasPrimaryButton(text = "See my next learning recommendations", onClick = onOpenRecommendations)
        }
    }
}

@Composable
fun ChartNotebookScreen(
    state: InnerAtlasState,
    onSaveChartNotes: (Map<String, String>) -> Unit,
    onOpenProfile: () -> Unit,
    onBack: () -> Unit
) {
    val editableNotes = remember(state.chartNotes) {
        mutableStateMapOf<String, String>().apply {
            putAll(state.chartNotes)
        }
    }
    var aspectNotes by remember(state.chartNotes) {
        mutableStateOf(state.chartNotes["Aspect notes"].orEmpty())
    }
    var savedFeedback by remember { mutableStateOf("") }

    val dateReady = AtlasCalculators.calculateLifePath(state.profile.birthDate).isNotEmpty()
    val timeReady = state.profile.birthTime.isNotBlank()
    val placeReady = state.profile.birthplace.isNotBlank()
    val zoneReady = state.profile.timezone.isNotBlank()

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        SectionHeading(
            title = "My birth-chart notebook",
            subtitle = "Record placements from a trusted chart calculator and explore the chart wheel.",
            onBack = onBack
        )

        CosmicCard {
            Text("Birth details checklist", style = MaterialTheme.typography.titleLarge, color = CrownLavender)
            Text("Birth date: ${if (dateReady) "Added" else "Missing"}", color = if (dateReady) NeonGreen else NeonPink)
            Text("Birth time: ${if (timeReady) "Added" else "Missing"}", color = if (timeReady) NeonGreen else NeonPink)
            Text("Birthplace: ${if (placeReady) "Added" else "Missing"}", color = if (placeReady) NeonGreen else NeonPink)
            Text("Time zone: ${if (zoneReady) "Added" else "Missing"}", color = if (zoneReady) NeonGreen else NeonPink)
            Text(
                "These details prepare a future precise chart workflow. This build still does not calculate planetary positions, houses or the Ascendant.",
                style = MaterialTheme.typography.bodyMedium,
                color = StarlightMuted
            )
            AtlasSecondaryButton(
                text = "Update birth details",
                onClick = onOpenProfile,
                modifier = Modifier.fillMaxWidth(),
                borderColor = NeonCyan
            )
        }

        CosmicCard {
            ZodiacWheelCanvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(280.dp)
            )

            Text("Planet placements", style = MaterialTheme.typography.titleLarge, color = CrownLavender)
            Text(
                "Choose the sign shown on your chart source. The wheel is a visual notebook, not a calculated natal chart.",
                style = MaterialTheme.typography.bodyMedium,
                color = StarlightMuted
            )

            InnerAtlasContent.PLANETS.forEach { planet ->
                val selectedSign = editableNotes[planet].orEmpty()
                SignDropdownRow(
                    label = planet,
                    labelColor = CrownLavender,
                    selectedSign = selectedSign,
                    onSelect = { sign ->
                        editableNotes[planet] = sign
                        savedFeedback = ""
                    }
                )
                val previewText = if (selectedSign in InnerAtlasContent.SIGNS) {
                    val element = InnerAtlasContent.SIGN_ELEMENTS[selectedSign].orEmpty()
                    val mode = InnerAtlasContent.SIGN_MODES[selectedSign].orEmpty()
                    "Traditional symbolism: ${InnerAtlasContent.PLANET_ROLES[planet]} expressed through $element themes (${InnerAtlasContent.ELEMENT_THEMES[element]}), with a $mode style (${InnerAtlasContent.MODE_THEMES[mode]}). Use this as a reflection prompt, not a fixed personality description."
                } else {
                    "Choose a sign to see a traditional symbolic interpretation."
                }
                Text(previewText, style = MaterialTheme.typography.bodyMedium, color = StarlightMuted)
            }

            Text("House notes · where themes may show up", style = MaterialTheme.typography.titleLarge, color = CrownLavender)
            Text(
                "If your chart source lists house signs, record them here. House meanings are traditional symbolic associations.",
                style = MaterialTheme.typography.bodyMedium,
                color = StarlightMuted
            )
            InnerAtlasContent.HOUSE_NAMES.forEachIndexed { idx, houseTheme ->
                val houseKey = "House ${idx + 1}"
                SignDropdownRow(
                    label = houseKey,
                    labelColor = StarlightWhite,
                    selectedSign = editableNotes[houseKey].orEmpty(),
                    onSelect = { sign ->
                        editableNotes[houseKey] = sign
                        savedFeedback = ""
                    }
                )
                Text(houseTheme, style = MaterialTheme.typography.bodyMedium, color = StarlightMuted)
            }

            Text("Aspect notes · relationships between planets", style = MaterialTheme.typography.titleLarge, color = CrownLavender)
            AtlasTextField(
                label = "My aspect notes",
                value = aspectNotes,
                onValueChange = {
                    aspectNotes = it
                    savedFeedback = ""
                },
                placeholder = "Example: Sun trine Moon; Venus square Mars",
                singleLine = false,
                minLines = 3
            )

            AtlasPrimaryButton(
                text = "Save chart notes",
                onClick = {
                    val out = editableNotes.toMutableMap()
                    out["Aspect notes"] = aspectNotes.trim()
                    onSaveChartNotes(out)
                    savedFeedback = "Chart notes saved on this device."
                },
                accentColor = NeonGreen,
                testTag = "chart_notes_save_button"
            )
            if (savedFeedback.isNotEmpty()) {
                Text(savedFeedback, style = MaterialTheme.typography.bodyMedium, color = NeonGreen)
            }
        }

        Text(
            "Astrological interpretations are traditional and spiritual, not scientific personality measurements. Planetary positions, houses and aspects are not calculated in this version; these are manually entered notes.",
            style = MaterialTheme.typography.bodyMedium,
            color = StarlightMuted
        )
    }
}

@Composable
private fun SignDropdownRow(
    label: String,
    labelColor: Color,
    selectedSign: String,
    onSelect: (String) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.titleMedium,
            color = labelColor,
            modifier = Modifier.weight(0.42f)
        )
        Box(modifier = Modifier.weight(0.58f)) {
            AtlasSecondaryButton(
                text = selectedSign.ifBlank { "Not entered" },
                onClick = { expanded = true },
                modifier = Modifier.fillMaxWidth(),
                borderColor = if (selectedSign.isNotBlank()) NeonCyan else StarlightMuted.copy(alpha = 0.4f),
                textColor = if (selectedSign.isNotBlank()) SolarGold else StarlightMuted
            )
            DropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false },
                containerColor = CosmicPanel
            ) {
                DropdownMenuItem(
                    text = { Text("Not entered", color = StarlightMuted) },
                    onClick = {
                        onSelect("")
                        expanded = false
                    }
                )
                InnerAtlasContent.SIGNS.forEach { sign ->
                    DropdownMenuItem(
                        text = { Text(sign, color = StarlightWhite) },
                        onClick = {
                            onSelect(sign)
                            expanded = false
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun ZodiacWheelCanvas(modifier: Modifier = Modifier) {
    val textMeasurer = rememberTextMeasurer()
    Canvas(modifier = modifier) {
        val center = Offset(size.width * 0.5f, size.height * 0.5f)
        val radius = min(size.width, size.height) * 0.42f
        drawCircle(color = Color(0xFF27234A), radius = radius, center = center, style = Stroke(width = 3f))
        drawCircle(color = Color(0xFF6C5B8E), radius = radius * 0.72f, center = center, style = Stroke(width = 1.8f))

        for (i in 0 until 12) {
            val angle = -PI.toFloat() / 2f + i * (2f * PI.toFloat() / 12f)
            val p1 = Offset(center.x + cos(angle) * radius * 0.72f, center.y + sin(angle) * radius * 0.72f)
            val p2 = Offset(center.x + cos(angle) * radius, center.y + sin(angle) * radius)
            drawLine(color = SolarGold, start = p1, end = p2, strokeWidth = 1.6f)
            drawLine(
                color = Color(0xFF554B78),
                start = center,
                end = p1,
                strokeWidth = 1.4f
            )

            val mid = angle + PI.toFloat() / 12f
            val labelText = InnerAtlasContent.SIGNS[i].take(3)
            val measured = textMeasurer.measure(
                text = labelText,
                style = TextStyle(color = CrownLavender, fontSize = 11.sp)
            )
            val tx = center.x + cos(mid) * radius * 0.86f - measured.size.width * 0.5f
            val ty = center.y + sin(mid) * radius * 0.86f - measured.size.height * 0.5f
            drawText(measured, topLeft = Offset(tx, ty))
        }

        val atlasTitle = textMeasurer.measure(
            text = "ATLAS",
            style = TextStyle(color = SolarGold, fontSize = 13.sp)
        )
        drawText(
            atlasTitle,
            topLeft = Offset(center.x - atlasTitle.size.width * 0.5f, center.y - atlasTitle.size.height * 0.5f)
        )
    }
}

@Composable
fun ChartLearningGuideScreen(
    state: InnerAtlasState,
    onSaveReflection: (String) -> Unit,
    onOpenChartNotebook: () -> Unit,
    onOpenBirthChartsCourse: () -> Unit,
    onBack: () -> Unit
) {
    var reflection by remember(state.chartNotes) {
        mutableStateOf(state.chartNotes["Learning reflection"].orEmpty())
    }
    var savedMessage by remember { mutableStateOf("") }

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        SectionHeading(
            title = "Learn to read my chart",
            subtitle = "A guided walkthrough using only placements you have saved",
            onBack = onBack
        )

        CosmicCard {
            Text("How to use this guide", style = MaterialTheme.typography.titleLarge, color = CrownLavender)
            Text(
                "Move through the chart in layers: start with the Big Three, then explore the other planets, houses and aspects. All interpretations here are traditional astrology symbolism for reflection—not scientific measurements or predictions. Missing placements stay clearly marked as not entered.",
                color = StarlightWhite
            )
        }

        CosmicCard {
            Text("Step 1 · Your Big Three", style = MaterialTheme.typography.titleLarge, color = CrownLavender)
            val bigItems = listOf(
                Triple("Sun", state.profile.sunSign, "identity, vitality and the sense of self"),
                Triple("Moon", state.profile.moonSign, "emotional needs, instincts and familiar responses"),
                Triple("Rising", state.profile.risingSign, "the approach to new experiences and first impressions")
            )
            bigItems.forEach { (name, sign, focus) ->
                Text("$name · ${sign.ifBlank { "Not entered" }}", color = NeonCyan)
                if (sign in InnerAtlasContent.SIGNS) {
                    val element = InnerAtlasContent.SIGN_ELEMENTS[sign].orEmpty()
                    val mode = InnerAtlasContent.SIGN_MODES[sign].orEmpty()
                    Text(
                        "Traditional focus: $focus. $element element themes: ${InnerAtlasContent.ELEMENT_THEMES[element]}. $mode modality themes: ${InnerAtlasContent.MODE_THEMES[mode]}.",
                        color = StarlightMuted
                    )
                } else {
                    Text(
                        "Add this placement in your profile when you have it from a trusted chart source.",
                        color = StarlightMuted
                    )
                }
            }
        }

        CosmicCard {
            Text("Step 2 · Your planets", style = MaterialTheme.typography.titleLarge, color = CrownLavender)
            val savedPlanets = InnerAtlasContent.PLANETS.mapNotNull { planet ->
                val sign = state.chartNotes[planet].orEmpty()
                if (sign in InnerAtlasContent.SIGNS) planet to sign else null
            }
            if (savedPlanets.isEmpty()) {
                Text("No planet placements have been saved yet. Use the chart notebook to record placements from a source you trust.", color = StarlightWhite)
            } else {
                savedPlanets.forEach { (planet, sign) ->
                    val element = InnerAtlasContent.SIGN_ELEMENTS[sign].orEmpty()
                    val mode = InnerAtlasContent.SIGN_MODES[sign].orEmpty()
                    Text("$planet in $sign", color = NeonPink)
                    Text(
                        "Explore ${InnerAtlasContent.PLANET_ROLES[planet]} through $element themes (${InnerAtlasContent.ELEMENT_THEMES[element]}) and a $mode style (${InnerAtlasContent.MODE_THEMES[mode]}).",
                        color = StarlightMuted
                    )
                }
                Text("You have saved ${savedPlanets.size} of ${InnerAtlasContent.PLANETS.size} planet placements.", color = NeonGreen)
            }
        }

        CosmicCard {
            Text("Step 3 · Your houses", style = MaterialTheme.typography.titleLarge, color = CrownLavender)
            val savedHouses = (1..12).mapNotNull { idx ->
                val sign = state.chartNotes["House $idx"].orEmpty()
                if (sign.isNotBlank()) Triple(idx, sign, InnerAtlasContent.HOUSE_NAMES[idx - 1]) else null
            }
            if (savedHouses.isEmpty()) {
                Text("No house signs entered. House signs depend on chart calculation settings and are not inferred here.", color = StarlightWhite)
            } else {
                savedHouses.forEach { (idx, sign, theme) ->
                    Text("House $idx · $sign — $theme", color = CrownLavender)
                }
                Text("${savedHouses.size} of 12 house signs recorded. The house themes shown are traditional associations.", color = StarlightMuted)
            }
        }

        CosmicCard {
            Text("Step 4 · Aspects", style = MaterialTheme.typography.titleLarge, color = CrownLavender)
            val aspectText = state.chartNotes["Aspect notes"].orEmpty().trim()
            Text(
                aspectText.ifBlank { "No aspect notes entered. If you have a trusted chart report, you can copy its aspect list into the notebook." },
                color = StarlightWhite
            )
            Text(
                "Aspects describe angular relationships between chart points in astrology. This app stores your notes; it does not calculate aspects or orbs.",
                color = StarlightMuted
            )
        }

        CosmicCard {
            Text("Your reflection", style = MaterialTheme.typography.titleLarge, color = CrownLavender)
            Text(
                "Which chart theme would you like to explore further? Write in your own words. You do not have to agree with any interpretation.",
                color = StarlightWhite
            )
            AtlasTextField(
                label = "My chart learning reflection",
                value = reflection,
                onValueChange = {
                    reflection = it
                    savedMessage = ""
                },
                placeholder = "What stands out? What does not fit?",
                singleLine = false,
                minLines = 3
            )
            AtlasPrimaryButton(
                text = "Save my chart reflection",
                onClick = {
                    onSaveReflection(reflection)
                    savedMessage = "Chart learning reflection saved."
                },
                accentColor = NeonGreen
            )
            if (savedMessage.isNotEmpty()) {
                Text(savedMessage, color = NeonGreen)
            }
        }

        AtlasPrimaryButton(text = "Edit chart placements and notes", onClick = onOpenChartNotebook)
        AtlasPrimaryButton(text = "Continue the birth-chart beginner course", onClick = onOpenBirthChartsCourse, accentColor = CrownLavender)
    }
}

@Composable
fun HumanDesignScreen(
    state: InnerAtlasState,
    onSaveHumanDesign: (HumanDesignNotes) -> Unit,
    onOpenCourse: () -> Unit,
    onBack: () -> Unit
) {
    var type by remember(state.humanDesign) { mutableStateOf(state.humanDesign.type) }
    var strategy by remember(state.humanDesign) { mutableStateOf(state.humanDesign.strategy) }
    var authority by remember(state.humanDesign) { mutableStateOf(state.humanDesign.authority) }
    var hdProfile by remember(state.humanDesign) { mutableStateOf(state.humanDesign.profile) }
    var gates by remember(state.humanDesign) { mutableStateOf(state.humanDesign.gates) }
    var channels by remember(state.humanDesign) { mutableStateOf(state.humanDesign.channels) }
    var notes by remember(state.humanDesign) { mutableStateOf(state.humanDesign.notes) }
    val centersState = remember(state.humanDesign) {
        mutableStateMapOf<String, String>().apply {
            putAll(state.humanDesign.centers)
        }
    }
    var savedMsg by remember { mutableStateOf("") }

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        SectionHeading(
            title = "My Human Design BodyGraph",
            subtitle = "Record details from a chart source you trust, then learn what each part traditionally represents.",
            onBack = onBack
        )

        CosmicCard {
            Text("A learning diagram, not a chart calculator", style = MaterialTheme.typography.titleLarge, color = CrownLavender)
            Text(
                "Human Design is a modern esoteric system. This page does not calculate your Type, Authority, Profile, gates, channels or center definition. Enter only details you already have from a trusted chart source. Interpretations are symbolic reflection, not scientific or medical findings.",
                color = StarlightMuted
            )
        }

        CosmicCard {
            Text("Your chart summary", style = MaterialTheme.typography.titleLarge, color = CrownLavender)
            AtlasTextField("Type", type, { type = it; savedMsg = "" }, "Generator / Manifesting Generator / Projector / Manifestor / Reflector")
            AtlasTextField("Strategy", strategy, { strategy = it; savedMsg = "" }, "Enter from your chart")
            AtlasTextField("Authority", authority, { authority = it; savedMsg = "" }, "Enter from your chart")
            AtlasTextField("Profile", hdProfile, { hdProfile = it; savedMsg = "" }, "Example: 2/4")
        }

        CosmicCard {
            Text("Nine energy centers", style = MaterialTheme.typography.titleLarge, color = CrownLavender)
            Text(
                "Select the status shown on your BodyGraph. Defined and undefined are terms used within Human Design; neither is better or worse.",
                color = StarlightMuted
            )
            InnerAtlasContent.HUMAN_DESIGN_CENTERS.forEach { center ->
                val currentStatus = centersState[center.name].orEmpty()
                var expanded by remember { mutableStateOf(false) }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(0.54f)) {
                        Text(center.name, style = MaterialTheme.typography.titleMedium, color = center.color)
                        Text(center.theme, style = MaterialTheme.typography.bodyMedium, color = StarlightMuted)
                    }
                    Box(modifier = Modifier.weight(0.46f)) {
                        AtlasSecondaryButton(
                            text = currentStatus.ifBlank { "Not entered" },
                            onClick = { expanded = true },
                            modifier = Modifier.fillMaxWidth(),
                            borderColor = if (currentStatus.isNotBlank()) center.color else StarlightMuted.copy(alpha = 0.4f),
                            textColor = if (currentStatus.isNotBlank()) center.color else StarlightMuted
                        )
                        DropdownMenu(
                            expanded = expanded,
                            onDismissRequest = { expanded = false },
                            containerColor = CosmicPanel
                        ) {
                            listOf("", "Defined", "Undefined / open").forEach { status ->
                                DropdownMenuItem(
                                    text = { Text(status.ifBlank { "Not entered" }, color = StarlightWhite) },
                                    onClick = {
                                        centersState[center.name] = status
                                        savedMsg = ""
                                        expanded = false
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }

        CosmicCard {
            Text("Gates, channels and personal notes", style = MaterialTheme.typography.titleLarge, color = CrownLavender)
            AtlasTextField("Gates", gates, { gates = it; savedMsg = "" }, "Example: Gate 1, Gate 13")
            AtlasTextField("Channels", channels, { channels = it; savedMsg = "" }, "Example: 1-8")
            AtlasTextField("My interpretation notes", notes, { notes = it; savedMsg = "" }, "What would you like to explore?", singleLine = false, minLines = 3)
            AtlasPrimaryButton(
                text = "Save my BodyGraph notes",
                onClick = {
                    onSaveHumanDesign(
                        HumanDesignNotes(
                            type = type.trim(),
                            strategy = strategy.trim(),
                            authority = authority.trim(),
                            profile = hdProfile.trim(),
                            centers = centersState.toMap(),
                            gates = gates.trim(),
                            channels = channels.trim(),
                            notes = notes.trim()
                        )
                    )
                    savedMsg = "BodyGraph notes saved on this device."
                },
                accentColor = NeonGreen,
                testTag = "human_design_save_button"
            )
            if (savedMsg.isNotEmpty()) {
                Text(savedMsg, color = NeonGreen)
            }
        }

        CosmicCard {
            Text("Learn the nine centers", style = MaterialTheme.typography.titleLarge, color = CrownLavender)
            Text(
                "Head and Ajna are associated with mental inspiration and conceptualizing; Throat with expression; G with identity and direction; Heart/Ego with will; Solar Plexus with emotional experience; Spleen with instinct; Sacral with response and life-force; Root with pressure and momentum. These are common contemporary Human Design teaching themes, and schools may explain them differently.",
                color = StarlightMuted
            )
            AtlasPrimaryButton(text = "Take the Human Design beginner course", onClick = onOpenCourse)
        }
    }
}
