package com.example.ui

import android.app.Application
import android.util.Log
import androidx.credentials.CredentialManager
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.AtlasAudioEngine
import com.example.data.AtlasCalculators
import com.example.data.BackupValidationResult
import com.example.data.ChakraStudioState
import com.example.data.DailyDashboardState
import com.example.data.FrequencyLabState
import com.example.data.HumanDesignNotes
import com.example.data.InnerAtlasRepository
import com.example.data.InnerAtlasState
import com.example.data.LunarCalendarState
import com.example.data.SacredGeometryState
import com.example.data.UserProfile
import com.example.firebase.CloudSyncRepository
import com.example.firebase.GeminiReflectionRepository
import com.example.firebase.ReflectionPromptUiState
import com.example.firebase.authStateFlow
import com.example.firebase.signOutFromGoogle
import com.google.firebase.Firebase
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

private const val TAG = "InnerAtlasViewModel"

data class MeditationTimerUiState(
    val selectedDurationSec: Int = 300,
    val remainingSec: Int = 300,
    val isRunning: Boolean = false
)

data class ChakraTimerUiState(
    val selectedDurationSec: Int = 180,
    val remainingSec: Int = 180,
    val isRunning: Boolean = false,
    val breathRunning: Boolean = false,
    val breathIn: Boolean = true
)

data class AudioEngineUiState(
    val isTonePlaying: Boolean = false,
    val chakraChimesEnabled: Boolean = true
)

enum class CloudMergeChoice {
    USE_CLOUD,
    USE_LOCAL,
    MERGE_BOTH
}

data class CloudSyncUiState(
    val uid: String? = null,
    val displayName: String? = null,
    val email: String? = null,
    val isSyncing: Boolean = false,
    val lastSyncedEpochMs: Long = 0L,
    val pendingCloudState: InnerAtlasState? = null,
    val statusMessage: String = "",
    val errorMessage: String = ""
)

class InnerAtlasViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = InnerAtlasRepository(application.applicationContext)
    private val audioEngine = AtlasAudioEngine()
    private val geminiRepo = GeminiReflectionRepository()

    private val cloudRepo: CloudSyncRepository? by lazy {
        runCatching {
            if (FirebaseApp.getApps(application.applicationContext).isEmpty()) {
                FirebaseApp.initializeApp(application.applicationContext)
            }
            CloudSyncRepository(application.applicationContext)
        }.getOrNull()
    }

    private val firebaseAuth: FirebaseAuth? by lazy {
        runCatching {
            if (FirebaseApp.getApps(application.applicationContext).isEmpty()) {
                FirebaseApp.initializeApp(application.applicationContext)
            }
            Firebase.auth
        }.getOrNull()
    }

    val state: StateFlow<InnerAtlasState> = repository.stateFlow
        .stateIn(viewModelScope, SharingStarted.Eagerly, InnerAtlasState())

    private val _meditationTimer = MutableStateFlow(MeditationTimerUiState())
    val meditationTimer: StateFlow<MeditationTimerUiState> = _meditationTimer.asStateFlow()

    private val _chakraTimer = MutableStateFlow(ChakraTimerUiState())
    val chakraTimer: StateFlow<ChakraTimerUiState> = _chakraTimer.asStateFlow()

    private val _audioState = MutableStateFlow(AudioEngineUiState())
    val audioState: StateFlow<AudioEngineUiState> = _audioState.asStateFlow()

    private val _reflectionPrompt = MutableStateFlow<ReflectionPromptUiState>(ReflectionPromptUiState.Idle)
    val reflectionPrompt: StateFlow<ReflectionPromptUiState> = _reflectionPrompt.asStateFlow()

    private val _syncState = MutableStateFlow(CloudSyncUiState())
    val syncState: StateFlow<CloudSyncUiState> = _syncState.asStateFlow()

    private var meditationJob: Job? = null
    private var chakraSessionJob: Job? = null
    private var chakraBreathJob: Job? = null
    private var geminiJob: Job? = null
    private var cloudObserverJob: Job? = null
    private var lastObservedUid: String? = null
    private var isApplyingCloudUpdate = false

    init {
        observeAuthChanges()
    }

    private fun observeAuthChanges() {
        val auth = firebaseAuth ?: return
        viewModelScope.launch {
            auth.authStateFlow().collect { user ->
                if (user == null) {
                    cloudObserverJob?.cancel()
                    cloudObserverJob = null
                    lastObservedUid = null
                    _syncState.value = CloudSyncUiState()
                } else if (user.uid != lastObservedUid) {
                    lastObservedUid = user.uid
                    _syncState.value = CloudSyncUiState(
                        uid = user.uid,
                        displayName = user.displayName,
                        email = user.email,
                        isSyncing = true,
                        statusMessage = "Connecting to Cloud Sync..."
                    )
                    handleUserSignedIn(user.uid)
                }
            }
        }
    }

    private fun handleUserSignedIn(uid: String) {
        val repo = cloudRepo ?: return
        viewModelScope.launch {
            val remoteResult = repo.fetchUserState(uid)
            remoteResult.onSuccess { remoteState ->
                val localState = state.value
                val hasLocalContent = hasUserAuthoredData(localState)
                when {
                    remoteState == null -> {
                        val toUpload = localState.copy(updatedAtEpochMs = System.currentTimeMillis())
                        repo.saveUserState(uid, toUpload)
                            .onSuccess {
                                _syncState.value = _syncState.value.copy(
                                    isSyncing = false,
                                    lastSyncedEpochMs = toUpload.updatedAtEpochMs,
                                    statusMessage = "Cloud Sync active • Local data backed up",
                                    errorMessage = ""
                                )
                            }
                            .onFailure { err ->
                                _syncState.value = _syncState.value.copy(
                                    isSyncing = false,
                                    errorMessage = err.localizedMessage ?: "Cloud backup failed"
                                )
                            }
                        startCloudListener(uid)
                    }
                    !hasLocalContent -> {
                        applyCloudSnapshotLocally(remoteState)
                        _syncState.value = _syncState.value.copy(
                            isSyncing = false,
                            lastSyncedEpochMs = remoteState.updatedAtEpochMs,
                            statusMessage = "Cloud Sync active • Restored from cloud",
                            errorMessage = ""
                        )
                        startCloudListener(uid)
                    }
                    statesEffectivelyEqual(localState, remoteState) -> {
                        _syncState.value = _syncState.value.copy(
                            isSyncing = false,
                            lastSyncedEpochMs = maxOf(localState.updatedAtEpochMs, remoteState.updatedAtEpochMs),
                            statusMessage = "Cloud Sync active • Up to date",
                            errorMessage = ""
                        )
                        startCloudListener(uid)
                    }
                    else -> {
                        // Surface conflict choice to user instead of silently overwriting local notes
                        _syncState.value = _syncState.value.copy(
                            isSyncing = false,
                            pendingCloudState = remoteState,
                            statusMessage = "Choose how to sync local and cloud notes.",
                            errorMessage = ""
                        )
                    }
                }
            }.onFailure { err ->
                _syncState.value = _syncState.value.copy(
                    isSyncing = false,
                    errorMessage = err.localizedMessage ?: "Unable to fetch cloud state."
                )
            }
        }
    }

    fun resolveCloudConflict(choice: CloudMergeChoice) {
        val uid = _syncState.value.uid ?: return
        val remote = _syncState.value.pendingCloudState ?: return
        val local = state.value
        val repo = cloudRepo ?: return

        viewModelScope.launch {
            _syncState.value = _syncState.value.copy(isSyncing = true, pendingCloudState = null, errorMessage = "")
            val resolved = when (choice) {
                CloudMergeChoice.USE_CLOUD -> remote
                CloudMergeChoice.USE_LOCAL -> local.copy(updatedAtEpochMs = System.currentTimeMillis())
                CloudMergeChoice.MERGE_BOTH -> mergeStates(local, remote)
            }
            applyCloudSnapshotLocally(resolved)
            if (choice != CloudMergeChoice.USE_CLOUD) {
                repo.saveUserState(uid, resolved)
                    .onFailure { err ->
                        _syncState.value = _syncState.value.copy(
                            isSyncing = false,
                            errorMessage = err.localizedMessage ?: "Cloud sync upload failed"
                        )
                        return@launch
                    }
            }
            _syncState.value = _syncState.value.copy(
                isSyncing = false,
                lastSyncedEpochMs = System.currentTimeMillis(),
                statusMessage = "Cloud Sync active",
                errorMessage = ""
            )
            startCloudListener(uid)
        }
    }

    private fun startCloudListener(uid: String) {
        val repo = cloudRepo ?: return
        cloudObserverJob?.cancel()
        cloudObserverJob = viewModelScope.launch {
            repo.observeUserState(uid)
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val rootError = firestoreError ?: error
                    Log.w(TAG, "Cloud listener error", rootError)
                    _syncState.value = _syncState.value.copy(
                        errorMessage = rootError.message ?: "Cloud Sync paused due to connection error."
                    )
                }
                .collect { remote ->
                    if (remote != null && remote.updatedAtEpochMs > state.value.updatedAtEpochMs) {
                        applyCloudSnapshotLocally(remote)
                        _syncState.value = _syncState.value.copy(
                            lastSyncedEpochMs = remote.updatedAtEpochMs,
                            statusMessage = "Synced from cloud",
                            errorMessage = ""
                        )
                    }
                }
        }
    }

    private suspend fun applyCloudSnapshotLocally(remote: InnerAtlasState) {
        isApplyingCloudUpdate = true
        try {
            repository.saveState(remote)
        } finally {
            isApplyingCloudUpdate = false
        }
    }

    fun triggerManualCloudSync() {
        val uid = _syncState.value.uid ?: return
        val repo = cloudRepo ?: return
        viewModelScope.launch {
            _syncState.value = _syncState.value.copy(isSyncing = true, errorMessage = "")
            val stamped = state.value.copy(updatedAtEpochMs = System.currentTimeMillis())
            repository.saveState(stamped)
            repo.saveUserState(uid, stamped)
                .onSuccess {
                    _syncState.value = _syncState.value.copy(
                        isSyncing = false,
                        lastSyncedEpochMs = stamped.updatedAtEpochMs,
                        statusMessage = "Synced just now",
                        errorMessage = ""
                    )
                }
                .onFailure { err ->
                    _syncState.value = _syncState.value.copy(
                        isSyncing = false,
                        errorMessage = err.localizedMessage ?: "Cloud sync failed"
                    )
                }
        }
    }

    fun signOut(credentialManager: CredentialManager) {
        // Cancel Firestore listener BEFORE signing out to avoid PERMISSION_DENIED race
        cloudObserverJob?.cancel()
        cloudObserverJob = null
        lastObservedUid = null
        signOutFromGoogle(credentialManager, viewModelScope) {
            _syncState.value = CloudSyncUiState(statusMessage = "Signed out • Local storage active")
        }
    }

    private fun updateState(transform: (InnerAtlasState) -> InnerAtlasState) {
        viewModelScope.launch {
            val stamped = transform(state.value).copy(updatedAtEpochMs = System.currentTimeMillis())
            repository.saveState(stamped)
            val uid = _syncState.value.uid
            val repo = cloudRepo
            if (!isApplyingCloudUpdate && uid != null && repo != null && _syncState.value.pendingCloudState == null) {
                repo.saveUserState(uid, stamped)
                    .onSuccess {
                        _syncState.value = _syncState.value.copy(
                            lastSyncedEpochMs = stamped.updatedAtEpochMs,
                            statusMessage = "Cloud Sync active",
                            errorMessage = ""
                        )
                    }
                    .onFailure { err ->
                        _syncState.value = _syncState.value.copy(
                            errorMessage = err.localizedMessage ?: "Cloud sync failed"
                        )
                    }
            }
        }
    }

    // --- Profile, Charts, Courses, Journal ---
    fun saveProfile(profile: UserProfile) {
        updateState { it.copy(profile = profile) }
    }

    fun saveChartNotes(notes: Map<String, String>) {
        updateState { it.copy(chartNotes = notes) }
    }

    fun saveChartLearningReflection(text: String) {
        updateState { current ->
            val updated = current.chartNotes.toMutableMap()
            updated["Learning reflection"] = text.trim()
            current.copy(chartNotes = updated)
        }
    }

    fun saveHumanDesign(notes: HumanDesignNotes) {
        updateState { it.copy(humanDesign = notes) }
    }

    fun updateCourseProgress(courseName: String, stepCompleted: Int) {
        updateState { current ->
            val existing = current.progress[courseName] ?: 0
            if (stepCompleted > existing) {
                val updated = current.progress.toMutableMap()
                updated[courseName] = stepCompleted
                current.copy(progress = updated)
            } else {
                current
            }
        }
    }

    fun toggleJourneyStage(stageId: String) {
        updateState { current ->
            val updated = current.journeyCompleted.toMutableMap()
            updated[stageId] = !(updated[stageId] ?: false)
            current.copy(journeyCompleted = updated)
        }
    }

    fun resetJourneyChecklist() {
        updateState { it.copy(journeyCompleted = emptyMap()) }
    }

    fun addChakraJournalEntry(chakraName: String, entryText: String) {
        val trimmed = entryText.trim()
        if (trimmed.isEmpty()) return
        val formatted = "${AtlasCalculators.currentTimestampString()} | $chakraName | $trimmed"
        updateState { current ->
            current.copy(journalEntries = current.journalEntries + formatted)
        }
    }

    fun selectChakraSpace(index: Int) {
        updateState { current ->
            current.copy(chakraStudio = current.chakraStudio.copy(selected = index.coerceIn(0, 6)))
        }
    }

    fun saveChakraStudioReflection(reflection: String) {
        updateState { current ->
            current.copy(chakraStudio = current.chakraStudio.copy(reflection = reflection.trim()))
        }
    }

    fun selectSacredGeometryForm(index: Int) {
        updateState { current ->
            current.copy(sacredGeometry = current.sacredGeometry.copy(selected = index.coerceIn(0, 3)))
        }
    }

    fun saveSacredGeometryReflection(reflection: String) {
        updateState { current ->
            current.copy(sacredGeometry = current.sacredGeometry.copy(reflection = reflection.trim()))
        }
    }

    fun updateFrequencyHz(hz: Float) {
        val clamped = hz.coerceIn(40f, 1000f)
        audioEngine.setFrequency(clamped)
        updateState { current ->
            current.copy(frequencyLab = current.frequencyLab.copy(hz = clamped))
        }
    }

    fun previewFrequencyHz(hz: Float) {
        audioEngine.setFrequency(hz.coerceIn(40f, 1000f))
    }

    fun toggleFrequencyTone(hz: Float) {
        if (_audioState.value.isTonePlaying) {
            stopFrequencyTone()
        } else {
            audioEngine.startTone(hz.coerceIn(40f, 1000f))
            _audioState.value = _audioState.value.copy(isTonePlaying = true)
        }
    }

    fun stopFrequencyTone() {
        audioEngine.stopTone()
        _audioState.value = _audioState.value.copy(isTonePlaying = false)
    }

    fun toggleChakraChimes() {
        _audioState.value = _audioState.value.copy(
            chakraChimesEnabled = !_audioState.value.chakraChimesEnabled
        )
    }

    fun saveFrequencyReflection(reflection: String) {
        updateState { current ->
            current.copy(frequencyLab = current.frequencyLab.copy(reflection = reflection.trim()))
        }
    }

    fun saveLunarDate(date: String) {
        updateState { current ->
            current.copy(lunarCalendar = current.lunarCalendar.copy(date = date.trim()))
        }
    }

    fun saveLunarReflection(reflection: String) {
        updateState { current ->
            current.copy(lunarCalendar = current.lunarCalendar.copy(reflection = reflection.trim()))
        }
    }

    fun ensureDailyDateReset(today: String) {
        val currentDaily = state.value.dailyDashboard
        if (currentDaily.date != today) {
            updateState {
                it.copy(dailyDashboard = DailyDashboardState(date = today, completed = false, reflection = ""))
            }
        }
    }

    fun setDailyCompleted(today: String, completed: Boolean) {
        updateState { current ->
            val base = if (current.dailyDashboard.date == today) current.dailyDashboard else DailyDashboardState(date = today)
            current.copy(dailyDashboard = base.copy(completed = completed))
        }
    }

    fun saveDailyReflection(today: String, reflection: String) {
        updateState { current ->
            val base = if (current.dailyDashboard.date == today) current.dailyDashboard else DailyDashboardState(date = today)
            current.copy(dailyDashboard = base.copy(reflection = reflection.trim()))
        }
    }

    // --- Backup & Export ---
    fun exportBackupJson(): String = repository.exportBackupJson(state.value)

    fun validateBackup(rawText: String): BackupValidationResult = repository.validateAndParseBackup(rawText)

    fun applyBackupState(restored: InnerAtlasState) {
        updateState { restored }
    }

    // --- Gemini Reflection Prompts ---
    fun generateReflectionPrompt(topic: String, detail: String) {
        val profile = state.value.profile
        val userContext = buildString {
            append("Topic: ").append(topic).append('\n')
            append("Current context: ").append(detail).append('\n')
            if (profile.name.isNotBlank()) {
                append("User first name: ").append(profile.name).append('\n')
            }
            if (profile.sunSign.isNotBlank() || profile.moonSign.isNotBlank()) {
                append("Symbolic placements explored: ")
                if (profile.sunSign.isNotBlank()) append("Sun in ${profile.sunSign} ")
                if (profile.moonSign.isNotBlank()) append("Moon in ${profile.moonSign}")
                append('\n')
            }
        }
        geminiJob?.cancel()
        geminiJob = viewModelScope.launch {
            geminiRepo.streamReflectionPrompt(userContext).collect { status ->
                _reflectionPrompt.value = status
            }
        }
    }

    fun clearReflectionPrompt() {
        geminiJob?.cancel()
        _reflectionPrompt.value = ReflectionPromptUiState.Idle
    }

    // --- Meditation Timer ---
    fun resetMeditationOnOpen() {
        meditationJob?.cancel()
        val defaultDuration = 300
        _meditationTimer.value = MeditationTimerUiState(
            selectedDurationSec = defaultDuration,
            remainingSec = defaultDuration,
            isRunning = false
        )
    }

    fun selectMeditationDuration(seconds: Int) {
        meditationJob?.cancel()
        _meditationTimer.value = MeditationTimerUiState(
            selectedDurationSec = seconds,
            remainingSec = seconds,
            isRunning = false
        )
    }

    fun toggleMeditationTimer() {
        val current = _meditationTimer.value
        if (current.isRunning) {
            meditationJob?.cancel()
            _meditationTimer.value = current.copy(isRunning = false)
        } else {
            if (current.remainingSec <= 0) {
                _meditationTimer.value = current.copy(remainingSec = current.selectedDurationSec)
            }
            _meditationTimer.value = _meditationTimer.value.copy(isRunning = true)
            meditationJob?.cancel()
            meditationJob = viewModelScope.launch {
                while (_meditationTimer.value.isRunning && _meditationTimer.value.remainingSec > 0) {
                    delay(1000L)
                    val next = (_meditationTimer.value.remainingSec - 1).coerceAtLeast(0)
                    _meditationTimer.value = _meditationTimer.value.copy(
                        remainingSec = next,
                        isRunning = next > 0
                    )
                    if (next == 0) {
                        audioEngine.playSingingBowlChime(baseHz = 528f, completionBell = true)
                    }
                }
            }
        }
    }

    fun resetMeditationTimer() {
        meditationJob?.cancel()
        val dur = _meditationTimer.value.selectedDurationSec
        _meditationTimer.value = MeditationTimerUiState(dur, dur, false)
    }

    // --- Chakra Studio Timer & Breathing + Chime Cues ---
    fun stopChakraTimers() {
        chakraSessionJob?.cancel()
        chakraBreathJob?.cancel()
        _chakraTimer.value = _chakraTimer.value.copy(isRunning = false, breathRunning = false, breathIn = true)
    }

    fun selectChakraSessionDuration(seconds: Int) {
        chakraSessionJob?.cancel()
        _chakraTimer.value = _chakraTimer.value.copy(
            selectedDurationSec = seconds,
            remainingSec = seconds,
            isRunning = false
        )
    }

    fun toggleChakraSessionTimer() {
        val current = _chakraTimer.value
        if (current.isRunning) {
            chakraSessionJob?.cancel()
            _chakraTimer.value = current.copy(isRunning = false)
        } else {
            val startRemaining = if (current.remainingSec <= 0) current.selectedDurationSec else current.remainingSec
            _chakraTimer.value = current.copy(remainingSec = startRemaining, isRunning = true)
            chakraSessionJob?.cancel()
            chakraSessionJob = viewModelScope.launch {
                while (_chakraTimer.value.isRunning && _chakraTimer.value.remainingSec > 0) {
                    delay(1000L)
                    val next = (_chakraTimer.value.remainingSec - 1).coerceAtLeast(0)
                    if (next == 0) {
                        _chakraTimer.value = _chakraTimer.value.copy(remainingSec = 0, isRunning = false)
                        if (_audioState.value.chakraChimesEnabled) {
                            audioEngine.playSingingBowlChime(baseHz = 528f, completionBell = true)
                        }
                        val addedMin = current.selectedDurationSec / 60
                        updateState { st ->
                            st.copy(
                                chakraStudio = st.chakraStudio.copy(
                                    sessions = st.chakraStudio.sessions + 1,
                                    minutes = st.chakraStudio.minutes + addedMin
                                )
                            )
                        }
                    } else {
                        _chakraTimer.value = _chakraTimer.value.copy(remainingSec = next)
                    }
                }
            }
        }
    }

    fun resetChakraSessionTimer() {
        chakraSessionJob?.cancel()
        _chakraTimer.value = _chakraTimer.value.copy(
            remainingSec = _chakraTimer.value.selectedDurationSec,
            isRunning = false
        )
    }

    fun startChakraBreathing() {
        chakraBreathJob?.cancel()
        _chakraTimer.value = _chakraTimer.value.copy(breathRunning = true, breathIn = true)
        if (_audioState.value.chakraChimesEnabled) {
            audioEngine.playSingingBowlChime(baseHz = 432f, completionBell = false)
        }
        chakraBreathJob = viewModelScope.launch {
            while (_chakraTimer.value.breathRunning) {
                delay(4000L)
                val nextBreathIn = !_chakraTimer.value.breathIn
                _chakraTimer.value = _chakraTimer.value.copy(breathIn = nextBreathIn)
                if (_audioState.value.chakraChimesEnabled) {
                    audioEngine.playSingingBowlChime(
                        baseHz = if (nextBreathIn) 432f else 324f,
                        completionBell = false
                    )
                }
            }
        }
    }

    fun stopChakraBreathing() {
        chakraBreathJob?.cancel()
        _chakraTimer.value = _chakraTimer.value.copy(breathRunning = false, breathIn = true)
    }

    override fun onCleared() {
        super.onCleared()
        audioEngine.release()
    }

    private fun hasUserAuthoredData(s: InnerAtlasState): Boolean {
        return s.profile != UserProfile() ||
            s.progress.isNotEmpty() ||
            s.chartNotes.isNotEmpty() ||
            s.journalEntries.isNotEmpty() ||
            s.journeyCompleted.isNotEmpty() ||
            s.humanDesign != HumanDesignNotes() ||
            s.frequencyLab != FrequencyLabState() ||
            s.lunarCalendar != LunarCalendarState() ||
            s.dailyDashboard != DailyDashboardState() ||
            s.chakraStudio != ChakraStudioState() ||
            s.sacredGeometry != SacredGeometryState()
    }

    private fun statesEffectivelyEqual(a: InnerAtlasState, b: InnerAtlasState): Boolean {
        return a.copy(updatedAtEpochMs = 0L) == b.copy(updatedAtEpochMs = 0L)
    }

    private fun mergeStates(local: InnerAtlasState, remote: InnerAtlasState): InnerAtlasState {
        val mergedProgress = (remote.progress.keys + local.progress.keys).associateWith { k ->
            maxOf(remote.progress[k] ?: 0, local.progress[k] ?: 0)
        }
        val mergedJournal = (remote.journalEntries + local.journalEntries).distinct().takeLast(500)
        val mergedJourney = (remote.journeyCompleted.keys + local.journeyCompleted.keys).associateWith { k ->
            (remote.journeyCompleted[k] == true) || (local.journeyCompleted[k] == true)
        }
        val mergedChartNotes = remote.chartNotes + local.chartNotes.filterValues { it.isNotBlank() }

        return InnerAtlasState(
            profile = if (local.profile.name.isNotBlank() || local.profile.birthDate.isNotBlank()) local.profile else remote.profile,
            progress = mergedProgress,
            chartNotes = mergedChartNotes,
            journalEntries = mergedJournal,
            journeyCompleted = mergedJourney,
            humanDesign = if (local.humanDesign != HumanDesignNotes()) local.humanDesign else remote.humanDesign,
            frequencyLab = if (local.frequencyLab.reflection.isNotBlank()) local.frequencyLab else remote.frequencyLab,
            lunarCalendar = if (local.lunarCalendar.reflection.isNotBlank()) local.lunarCalendar else remote.lunarCalendar,
            dailyDashboard = if (local.dailyDashboard.reflection.isNotBlank() || local.dailyDashboard.completed) local.dailyDashboard else remote.dailyDashboard,
            chakraStudio = ChakraStudioState(
                selected = local.chakraStudio.selected,
                sessions = maxOf(local.chakraStudio.sessions, remote.chakraStudio.sessions),
                minutes = maxOf(local.chakraStudio.minutes, remote.chakraStudio.minutes),
                reflection = local.chakraStudio.reflection.ifBlank { remote.chakraStudio.reflection }
            ),
            sacredGeometry = if (local.sacredGeometry.reflection.isNotBlank()) local.sacredGeometry else remote.sacredGeometry,
            updatedAtEpochMs = System.currentTimeMillis()
        )
    }
}
