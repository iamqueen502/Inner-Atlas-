package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.firebase.ReflectionPromptUiState
import com.example.ui.theme.CosmicPanel
import com.example.ui.theme.CrownLavender
import com.example.ui.theme.ElevatedPanel
import com.example.ui.theme.InputSurface
import com.example.ui.theme.MidnightBg
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonPink
import com.example.ui.theme.PanelBorder
import com.example.ui.theme.RootRed
import com.example.ui.theme.SolarGold
import com.example.ui.theme.StarlightMuted
import com.example.ui.theme.StarlightWhite

@Composable
fun CosmicCard(
    modifier: Modifier = Modifier,
    borderColor: Color = PanelBorder,
    containerColor: Color = CosmicPanel,
    content: @Composable ColumnScope.() -> Unit
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = containerColor,
        border = BorderStroke(1.dp, borderColor),
        tonalElevation = 4.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            content = content
        )
    }
}

@Composable
fun SectionHeading(
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier,
    onBack: (() -> Unit)? = null
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            if (onBack != null) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("screen_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Back",
                        tint = NeonCyan
                    )
                }
                Spacer(modifier = Modifier.width(4.dp))
            }
            Text(
                text = title,
                style = MaterialTheme.typography.headlineMedium,
                color = NeonCyan,
                modifier = Modifier.weight(1f)
            )
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(2.dp)
                .background(
                    Brush.horizontalGradient(
                        listOf(NeonPink, NeonCyan.copy(alpha = 0.6f), Color.Transparent)
                    )
                )
        )
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodyMedium,
            color = StarlightMuted
        )
    }
}

@Composable
fun AtlasPrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    accentColor: Color = NeonCyan,
    icon: ImageVector? = null,
    testTag: String? = null
) {
    val taggedModifier = if (testTag != null) modifier.testTag(testTag) else modifier
    Button(
        onClick = onClick,
        modifier = taggedModifier
            .fillMaxWidth()
            .minimumInteractiveComponentSize(),
        shape = RoundedCornerShape(12.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = ElevatedPanel,
            contentColor = SolarGold
        ),
        border = BorderStroke(1.dp, accentColor),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp)
    ) {
        if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = accentColor
            )
            Spacer(modifier = Modifier.width(8.dp))
        }
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge,
            color = SolarGold
        )
    }
}

@Composable
fun AtlasSecondaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    borderColor: Color = PanelBorder,
    textColor: Color = StarlightWhite,
    testTag: String? = null
) {
    val taggedModifier = if (testTag != null) modifier.testTag(testTag) else modifier
    OutlinedButton(
        onClick = onClick,
        modifier = taggedModifier.minimumInteractiveComponentSize(),
        shape = RoundedCornerShape(12.dp),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = MidnightBg.copy(alpha = 0.55f),
            contentColor = textColor
        ),
        border = BorderStroke(1.dp, borderColor),
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge,
            color = textColor
        )
    }
}

@Composable
fun AtlasTextField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
    singleLine: Boolean = true,
    minLines: Int = 1,
    accentColor: Color = NeonCyan,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    testTag: String? = null
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = StarlightMuted
        )
        val fieldModifier = if (testTag != null) {
            Modifier.fillMaxWidth().testTag(testTag)
        } else {
            Modifier.fillMaxWidth()
        }
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = fieldModifier,
            placeholder = {
                Text(
                    text = placeholder,
                    color = StarlightMuted.copy(alpha = 0.7f),
                    style = MaterialTheme.typography.bodyMedium
                )
            },
            singleLine = singleLine,
            minLines = minLines,
            keyboardOptions = keyboardOptions,
            shape = RoundedCornerShape(10.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = InputSurface,
                unfocusedContainerColor = InputSurface,
                focusedBorderColor = accentColor,
                unfocusedBorderColor = accentColor.copy(alpha = 0.55f),
                focusedTextColor = StarlightWhite,
                unfocusedTextColor = StarlightWhite,
                cursorColor = SolarGold
            )
        )
    }
}

@Composable
fun ActionChipPill(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    accentColor: Color = NeonCyan,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(20.dp),
        color = if (selected) accentColor.copy(alpha = 0.18f) else InputSurface,
        border = BorderStroke(1.dp, if (selected) accentColor else PanelBorder)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                color = if (selected) accentColor else StarlightWhite
            )
        }
    }
}

@Composable
fun AdaptiveTwoPane(
    isWideLayout: Boolean,
    leftPane: @Composable () -> Unit,
    rightPane: @Composable () -> Unit
) {
    if (isWideLayout) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.Top
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                leftPane()
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                rightPane()
            }
        }
    } else {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            leftPane()
            rightPane()
        }
    }
}

@Composable
fun GeminiReflectionCard(
    title: String = "Personal reflection prompt",
    promptState: ReflectionPromptUiState,
    onGenerate: () -> Unit,
    onApplyPrompt: ((String) -> Unit)? = null,
    accentColor: Color = CrownLavender
) {
    CosmicCard(borderColor = accentColor.copy(alpha = 0.65f)) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.AutoAwesome,
                contentDescription = null,
                tint = accentColor
            )
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                color = accentColor
            )
        }
        when (promptState) {
            is ReflectionPromptUiState.Idle -> {
                Text(
                    text = "Generate a fresh, thoughtful reflection prompt tailored to what you are exploring right now.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = StarlightMuted
                )
                AtlasPrimaryButton(
                    text = "Suggest a Personal Prompt",
                    onClick = onGenerate,
                    accentColor = accentColor,
                    icon = Icons.Rounded.AutoAwesome,
                    testTag = "gemini_prompt_button"
                )
            }
            is ReflectionPromptUiState.Loading -> {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.padding(vertical = 6.dp)
                ) {
                    CircularProgressIndicator(
                        color = accentColor,
                        strokeWidth = 2.5.dp,
                        modifier = Modifier.width(22.dp).height(22.dp)
                    )
                    Text(
                        text = "Crafting a prompt for your reflection...",
                        style = MaterialTheme.typography.bodyMedium,
                        color = StarlightMuted
                    )
                }
            }
            is ReflectionPromptUiState.Streaming -> {
                Text(
                    text = promptState.text,
                    style = MaterialTheme.typography.bodyLarge,
                    color = StarlightWhite
                )
            }
            is ReflectionPromptUiState.Success -> {
                Text(
                    text = promptState.text,
                    style = MaterialTheme.typography.bodyLarge,
                    color = StarlightWhite
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (onApplyPrompt != null) {
                        AtlasSecondaryButton(
                            text = "Use in my note",
                            onClick = { onApplyPrompt(promptState.text) },
                            modifier = Modifier.weight(1f),
                            borderColor = NeonCyan,
                            textColor = NeonCyan,
                            testTag = "gemini_use_prompt_button"
                        )
                    }
                    AtlasSecondaryButton(
                        text = "New prompt",
                        onClick = onGenerate,
                        modifier = Modifier.weight(1f),
                        borderColor = accentColor,
                        textColor = SolarGold,
                        testTag = "gemini_prompt_button"
                    )
                }
            }
            is ReflectionPromptUiState.Error -> {
                Text(
                    text = promptState.message,
                    style = MaterialTheme.typography.bodyMedium,
                    color = RootRed
                )
                AtlasSecondaryButton(
                    text = "Try again",
                    onClick = onGenerate,
                    borderColor = accentColor,
                    textColor = SolarGold,
                    testTag = "gemini_prompt_button"
                )
            }
        }
    }
}

