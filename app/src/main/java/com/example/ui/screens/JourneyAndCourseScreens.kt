package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.CloudSync
import androidx.compose.material.icons.rounded.FileDownload
import androidx.compose.material.icons.rounded.FileUpload
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import com.example.data.AtlasCalculators
import com.example.data.BackupValidationResult
import com.example.data.InnerAtlasContent
import com.example.data.InnerAtlasState
import com.example.firebase.onGoogleSignInClicked
import com.example.ui.CloudMergeChoice
import com.example.ui.CloudSyncUiState
import com.example.ui.components.AdaptiveTwoPane
import com.example.ui.components.AtlasPrimaryButton
import com.example.ui.components.AtlasSecondaryButton
import com.example.ui.components.AtlasTextField
import com.example.ui.components.CosmicCard
import com.example.ui.components.SectionHeading
import java.text.DateFormat
import java.util.Date
import com.example.ui.theme.CosmicPanel
import com.example.ui.theme.CrownLavender
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonGreen
import com.example.ui.theme.NeonPink
import com.example.ui.theme.RootRed
import com.example.ui.theme.SolarGold
import com.example.ui.theme.StarlightMuted
import com.example.ui.theme.StarlightWhite

@Composable
fun GuidedJourneyScreen(
    state: InnerAtlasState,
    onToggleStage: (String) -> Unit,
    onResetChecklist: () -> Unit,
    onOpenProfile: () -> Unit,
    onOpenCourse: (String) -> Unit,
    onOpenChakraJournal: () -> Unit,
    onBack: () -> Unit
) {
    val stages = InnerAtlasContent.GUIDED_STAGES
    val completedCount = stages.count { state.journeyCompleted[it.id] == true }
    val profileReady = state.profile.birthDate.isNotBlank() && state.profile.birthplace.isNotBlank()

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        SectionHeading(
            title = "Your guided journey",
            subtitle = "A beginner-friendly path that builds one idea at a time",
            onBack = onBack
        )

        CosmicCard(borderColor = NeonGreen.copy(alpha = 0.55f)) {
            Text("Your starting point", style = MaterialTheme.typography.titleLarge, color = CrownLavender)
            Text(
                "Journey stages completed: $completedCount / ${stages.size}",
                style = MaterialTheme.typography.titleMedium,
                color = NeonGreen
            )
            Text(
                text = "Birth details: " + if (profileReady) {
                    "Profile has date and birthplace"
                } else {
                    "Optional — add them whenever you are ready"
                },
                color = if (profileReady) NeonGreen else StarlightMuted
            )
            Text(
                "Your learning is saved on this device. You can revisit any stage at any time.",
                style = MaterialTheme.typography.bodyMedium,
                color = StarlightMuted
            )
        }

        stages.forEach { stage ->
            val isDone = state.journeyCompleted[stage.id] == true
            CosmicCard(borderColor = if (isDone) NeonGreen.copy(alpha = 0.7f) else NeonCyan.copy(alpha = 0.35f)) {
                Text(
                    text = (if (isDone) "✓ " else "○ ") + stage.title,
                    style = MaterialTheme.typography.titleLarge,
                    color = CrownLavender
                )
                Text(stage.detail, style = MaterialTheme.typography.bodyLarge, color = StarlightWhite)
                Text(
                    text = if (isDone) "Completed" else "Not completed yet",
                    style = MaterialTheme.typography.labelLarge,
                    color = if (isDone) NeonGreen else StarlightMuted
                )
                AtlasPrimaryButton(
                    text = "${stage.actionLabel} →",
                    onClick = {
                        when {
                            stage.routeTarget == "profile" -> onOpenProfile()
                            stage.routeTarget == "chakra" -> onOpenChakraJournal()
                            stage.routeTarget == "home" -> onBack()
                            stage.routeTarget.startsWith("course:") -> {
                                onOpenCourse(stage.routeTarget.removePrefix("course:"))
                            }
                        }
                    }
                )
                AtlasSecondaryButton(
                    text = if (isDone) "Mark as not complete" else "Mark stage complete",
                    onClick = { onToggleStage(stage.id) },
                    modifier = Modifier.fillMaxWidth(),
                    borderColor = if (isDone) NeonGreen else NeonCyan,
                    textColor = if (isDone) NeonGreen else StarlightWhite,
                    testTag = "journey_toggle_${stage.id}"
                )
            }
        }

        AtlasSecondaryButton(
            text = "Reset journey checklist",
            onClick = onResetChecklist,
            modifier = Modifier.fillMaxWidth(),
            borderColor = NeonPink,
            textColor = NeonPink
        )
    }
}

@Composable
fun CourseLessonScreen(
    courseName: String,
    state: InnerAtlasState,
    onUpdateProgress: (String, Int) -> Unit,
    onBack: () -> Unit
) {
    val lessons = InnerAtlasContent.COURSES[courseName] ?: emptyList()
    val quiz = InnerAtlasContent.QUIZZES[courseName]
    var step by remember(courseName) {
        mutableIntStateOf((state.progress[courseName] ?: 0).coerceIn(0, 2))
    }
    var showQuiz by remember(courseName) { mutableStateOf(false) }
    var quizFeedback by remember(courseName) { mutableStateOf("") }
    var quizPassed by remember(courseName) { mutableStateOf(false) }

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        if (!showQuiz) {
            SectionHeading(
                title = courseName,
                subtitle = "Lesson ${step + 1} of 3",
                onBack = onBack
            )
            CosmicCard {
                val stageTitle = listOf("Discover", "Understand", "Reflect").getOrElse(step) { "Explore" }
                Text(stageTitle, style = MaterialTheme.typography.titleLarge, color = CrownLavender)
                Text(
                    lessons.getOrElse(step) { "" },
                    style = MaterialTheme.typography.bodyLarge,
                    color = StarlightWhite
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (step > 0) {
                        AtlasSecondaryButton(
                            text = "← Previous",
                            onClick = { step -= 1 },
                            modifier = Modifier.weight(1f),
                            borderColor = NeonCyan
                        )
                    }
                    AtlasPrimaryButton(
                        text = if (step < 2) "Continue →" else "Knowledge check →",
                        onClick = {
                            if (step < 2) {
                                step += 1
                                onUpdateProgress(courseName, step)
                            } else {
                                showQuiz = true
                            }
                        },
                        modifier = Modifier.weight(1f),
                        testTag = "course_next_button"
                    )
                }
            }
        } else if (quiz != null) {
            SectionHeading(
                title = "$courseName · Knowledge check",
                subtitle = "Choose the best answer.",
                onBack = { showQuiz = false }
            )
            CosmicCard {
                Text(quiz.prompt, style = MaterialTheme.typography.titleLarge, color = CrownLavender)
                quiz.options.forEachIndexed { idx, optionText ->
                    AtlasPrimaryButton(
                        text = optionText,
                        onClick = {
                            if (idx == quiz.correctIndex) {
                                quizFeedback = "Correct — well done! Your course is complete."
                                quizPassed = true
                                onUpdateProgress(courseName, 3)
                            } else {
                                quizFeedback = "Not quite. Review the lesson and try again."
                                quizPassed = false
                            }
                        },
                        accentColor = if (quizPassed && idx == quiz.correctIndex) NeonGreen else NeonCyan,
                        testTag = "quiz_option_$idx"
                    )
                }
                if (quizFeedback.isNotEmpty()) {
                    Text(
                        text = quizFeedback,
                        style = MaterialTheme.typography.bodyLarge,
                        color = if (quizPassed) NeonGreen else NeonPink
                    )
                }
                AtlasSecondaryButton(
                    text = "Back to learning paths",
                    onClick = onBack,
                    modifier = Modifier.fillMaxWidth(),
                    borderColor = SolarGold,
                    textColor = SolarGold
                )
            }
        }
    }
}

@Composable
fun BackupScreen(
    syncState: CloudSyncUiState = CloudSyncUiState(),
    isWideLayout: Boolean = false,
    onExportBackupJson: () -> String,
    onValidateBackup: (String) -> BackupValidationResult,
    onApplyBackup: (InnerAtlasState) -> Unit,
    onResolveCloudConflict: (CloudMergeChoice) -> Unit = {},
    onManualCloudSync: () -> Unit = {},
    onSignOut: (CredentialManager) -> Unit = {},
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    @Suppress("DEPRECATION")
    val clipboard = LocalClipboardManager.current
    var pasteText by remember { mutableStateOf("") }
    var statusMessage by remember {
        mutableStateOf("Restoring replaces the current saved profile, progress, notes and journal.")
    }
    var statusColor by remember { mutableStateOf(StarlightMuted) }
    var pendingRestore by remember { mutableStateOf<InnerAtlasState?>(null) }
    var authFeedback by remember { mutableStateOf("") }

    val exportFileLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri != null) {
            runCatching {
                context.contentResolver.openOutputStream(uri)?.use { stream ->
                    stream.write(onExportBackupJson().toByteArray(Charsets.UTF_8))
                } ?: error("Unable to open destination file.")
            }.onSuccess {
                statusMessage = "Exported Inner Atlas backup (.json) cleanly."
                statusColor = NeonGreen
            }.onFailure { err ->
                statusMessage = err.localizedMessage ?: "Export failed."
                statusColor = RootRed
            }
        }
    }

    val importFileLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            runCatching {
                context.contentResolver.openInputStream(uri)?.use { stream ->
                    stream.bufferedReader(Charsets.UTF_8).readText()
                } ?: error("Unable to read selected file.")
            }.onSuccess { rawJson ->
                when (val res = onValidateBackup(rawJson)) {
                    is BackupValidationResult.Invalid -> {
                        statusMessage = res.message
                        statusColor = RootRed
                    }
                    is BackupValidationResult.Valid -> {
                        pendingRestore = res.state
                    }
                }
            }.onFailure { err ->
                statusMessage = err.localizedMessage ?: "Import failed."
                statusColor = RootRed
            }
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        SectionHeading(
            title = "Your data, cloud sync & backups",
            subtitle = "Notes stay private on this device by default. Sign in with Google for private cross-device Cloud Sync, or export a JSON file.",
            onBack = onBack
        )

        AdaptiveTwoPane(
            isWideLayout = isWideLayout,
            leftPane = {
                CosmicCard(borderColor = if (syncState.uid != null) NeonGreen.copy(alpha = 0.65f) else NeonCyan.copy(alpha = 0.55f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = if (syncState.uid != null) Icons.Rounded.CloudDone else Icons.Rounded.CloudSync,
                            contentDescription = null,
                            tint = if (syncState.uid != null) NeonGreen else NeonCyan
                        )
                        Text(
                            text = "Private Cloud Sync (Optional)",
                            style = MaterialTheme.typography.titleLarge,
                            color = CrownLavender
                        )
                    }

                    if (syncState.uid == null) {
                        Text(
                            text = "Sign in with your Google account to securely sync your profile, chart notes, chakra reflections, and lesson progress across devices.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = StarlightMuted
                        )
                        AtlasPrimaryButton(
                            text = "Sign in with Google",
                            onClick = {
                                authFeedback = ""
                                onGoogleSignInClicked(
                                    context = context,
                                    credentialManager = credentialManager,
                                    onAuthSuccess = { authFeedback = "Signed in — syncing your atlas..." },
                                    onAuthError = { msg -> authFeedback = msg },
                                    scope = scope,
                                    onAuthCancelled = { authFeedback = "Sign-in cancelled." }
                                )
                            },
                            accentColor = NeonCyan,
                            icon = Icons.Rounded.Person,
                            testTag = "backup_sign_in_button"
                        )
                    } else {
                        val accountLabel = listOfNotNull(syncState.displayName, syncState.email)
                            .filter { it.isNotBlank() }
                            .joinToString(" · ")
                            .ifBlank { "Google Account Connected" }
                        Text(accountLabel, style = MaterialTheme.typography.titleMedium, color = SolarGold)

                        if (syncState.lastSyncedEpochMs > 0L) {
                            val formattedTime = remember(syncState.lastSyncedEpochMs) {
                                DateFormat.getTimeInstance(DateFormat.SHORT).format(Date(syncState.lastSyncedEpochMs))
                            }
                            Text(
                                text = "Last synced at $formattedTime",
                                style = MaterialTheme.typography.bodyMedium,
                                color = NeonGreen
                            )
                        }
                        if (syncState.statusMessage.isNotBlank()) {
                            Text(syncState.statusMessage, style = MaterialTheme.typography.bodyMedium, color = StarlightWhite)
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                            AtlasPrimaryButton(
                                text = if (syncState.isSyncing) "Syncing..." else "Sync now",
                                onClick = onManualCloudSync,
                                modifier = Modifier.weight(1f),
                                accentColor = NeonGreen,
                                icon = Icons.Rounded.CloudSync,
                                testTag = "backup_sync_now_button"
                            )
                            AtlasSecondaryButton(
                                text = "Sign out",
                                onClick = { onSignOut(credentialManager) },
                                modifier = Modifier.weight(1f),
                                borderColor = NeonPink,
                                textColor = NeonPink,
                                testTag = "backup_sign_out_button"
                            )
                        }
                    }

                    if (syncState.errorMessage.isNotBlank()) {
                        Text(syncState.errorMessage, style = MaterialTheme.typography.bodyMedium, color = RootRed)
                    } else if (authFeedback.isNotBlank()) {
                        Text(authFeedback, style = MaterialTheme.typography.bodyMedium, color = CrownLavender)
                    }
                }

                CosmicCard {
                    Text("JSON file export & import", style = MaterialTheme.typography.titleLarge, color = CrownLavender)
                    Text(
                        "Save a portable JSON backup file anywhere on your phone or cloud drive using Android's system file picker—no extra storage permissions required.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = StarlightMuted
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        AtlasPrimaryButton(
                            text = "Export .json",
                            onClick = {
                                val today = AtlasCalculators.todayIsoString()
                                exportFileLauncher.launch("inner-atlas-backup-$today.json")
                            },
                            modifier = Modifier.weight(1f),
                            accentColor = SolarGold,
                            icon = Icons.Rounded.FileUpload,
                            testTag = "backup_export_file_button"
                        )
                        AtlasSecondaryButton(
                            text = "Import .json",
                            onClick = {
                                importFileLauncher.launch(arrayOf("application/json", "text/plain", "*/*"))
                            },
                            modifier = Modifier.weight(1f),
                            borderColor = NeonCyan,
                            textColor = NeonCyan,
                            testTag = "backup_import_file_button"
                        )
                    }
                    AtlasSecondaryButton(
                        text = "Copy backup JSON to clipboard",
                        onClick = {
                            val json = onExportBackupJson()
                            clipboard.setText(AnnotatedString(json))
                            statusMessage = "Backup copied. Paste it into a private note or file."
                            statusColor = NeonGreen
                        },
                        modifier = Modifier.fillMaxWidth(),
                        borderColor = CrownLavender,
                        textColor = CrownLavender,
                        testTag = "backup_copy_button"
                    )
                }
            },
            rightPane = {
                CosmicCard {
                    Text("Restore from pasted JSON", style = MaterialTheme.typography.titleLarge, color = CrownLavender)
                    AtlasTextField(
                        label = "Backup JSON",
                        value = pasteText,
                        onValueChange = { pasteText = it },
                        placeholder = "Paste your Inner Atlas backup JSON here...",
                        singleLine = false,
                        minLines = 5,
                        testTag = "backup_paste_input"
                    )
                    Text(statusMessage, style = MaterialTheme.typography.bodyMedium, color = statusColor)

                    AtlasPrimaryButton(
                        text = "Restore pasted backup",
                        onClick = {
                            when (val res = onValidateBackup(pasteText)) {
                                is BackupValidationResult.Invalid -> {
                                    statusMessage = res.message
                                    statusColor = RootRed
                                }
                                is BackupValidationResult.Valid -> {
                                    pendingRestore = res.state
                                }
                            }
                        },
                        accentColor = NeonPink,
                        icon = Icons.Rounded.FileDownload,
                        testTag = "backup_restore_button"
                    )
                }
            }
        )
    }

    val confirmState = pendingRestore
    if (confirmState != null) {
        AlertDialog(
            onDismissRequest = { pendingRestore = null },
            containerColor = CosmicPanel,
            titleContentColor = SolarGold,
            textContentColor = StarlightWhite,
            title = { Text("Restore Inner Atlas backup?") },
            text = {
                Text("This replaces the profile, learning progress and reflections currently saved on this device. Continue only if you have a backup of the current data.")
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onApplyBackup(confirmState)
                        pendingRestore = null
                        statusMessage = "Backup restored. Your saved learning data has been updated."
                        statusColor = NeonGreen
                    }
                ) {
                    Text("Restore", color = NeonGreen)
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingRestore = null }) {
                    Text("Cancel", color = StarlightMuted)
                }
            }
        )
    }

    if (syncState.pendingCloudState != null) {
        AlertDialog(
            onDismissRequest = {},
            containerColor = CosmicPanel,
            titleContentColor = SolarGold,
            textContentColor = StarlightWhite,
            title = { Text("Sync Local & Cloud Notes") },
            text = {
                Text("This device and your Google Cloud account both contain saved Inner Atlas notes. How would you like to combine them?")
            },
            confirmButton = {
                TextButton(onClick = { onResolveCloudConflict(CloudMergeChoice.MERGE_BOTH) }) {
                    Text("Merge Both", color = NeonGreen)
                }
            },
            dismissButton = {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TextButton(onClick = { onResolveCloudConflict(CloudMergeChoice.USE_CLOUD) }) {
                        Text("Use Cloud", color = NeonCyan)
                    }
                    TextButton(onClick = { onResolveCloudConflict(CloudMergeChoice.USE_LOCAL) }) {
                        Text("Keep Local", color = SolarGold)
                    }
                }
            }
        )
    }
}
