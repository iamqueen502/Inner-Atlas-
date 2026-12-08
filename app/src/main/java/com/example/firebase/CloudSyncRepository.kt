package com.example.firebase

import android.content.Context
import com.example.R
import com.example.data.ChakraStudioState
import com.example.data.DailyDashboardState
import com.example.data.FrequencyLabState
import com.example.data.HumanDesignNotes
import com.example.data.InnerAtlasState
import com.example.data.LunarCalendarState
import com.example.data.SacredGeometryState
import com.example.data.UserProfile
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class CloudSyncRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(): String {
        return auth.currentUser?.uid
            ?: throw IllegalStateException("User must be signed in with Google before accessing Cloud Sync.")
    }

    fun observeUserState(userId: String): Flow<InnerAtlasState?> = flow {
        val uid = requireUserId()
        check(uid == userId) { "Signed-in user changed; refusing cross-user observation." }
        val docRef = db.collection("users").document(uid)
        val path = docRef.path
        emitAll(
            docRef.snapshots()
                .map { snapshot ->
                    if (!snapshot.exists()) null else decodeSnapshot(snapshot)
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.GET, path)
                    }
                    throw error
                }
        )
    }

    suspend fun fetchUserState(userId: String): Result<InnerAtlasState?> {
        var docPath = "users/$userId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user mismatch." }
            val docRef = db.collection("users").document(uid)
            docPath = docRef.path
            val snapshot = docRef.get().await()
            if (!snapshot.exists()) {
                Result.success(null)
            } else {
                Result.success(decodeSnapshot(snapshot))
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.GET, docPath)
            Result.failure(e)
        }
    }

    suspend fun saveUserState(userId: String, state: InnerAtlasState): Result<Unit> {
        var docPath = "users/$userId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user changed; refusing cross-user write." }
            val docRef = db.collection("users").document(uid)
            docPath = docRef.path
            val existing = docRef.get().await()
            val epochMs = if (state.updatedAtEpochMs > 0L) state.updatedAtEpochMs else System.currentTimeMillis()
            val mutablePayload = buildMutablePayload(state, epochMs)

            if (!existing.exists()) {
                val createPayload = mutableMapOf<String, Any>(
                    "userId" to uid,
                    "createdAt" to FieldValue.serverTimestamp()
                ).apply {
                    putAll(mutablePayload)
                }
                docRef.set(createPayload).await()
            } else {
                docRef.update(mutablePayload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    private fun buildMutablePayload(state: InnerAtlasState, epochMs: Long): Map<String, Any> {
        val profileMap = mapOf(
            "name" to state.profile.name.take(120),
            "birthDate" to state.profile.birthDate.take(32),
            "birthTime" to state.profile.birthTime.take(32),
            "birthplace" to state.profile.birthplace.take(160),
            "timezone" to state.profile.timezone.take(80),
            "sunSign" to state.profile.sunSign.take(40),
            "moonSign" to state.profile.moonSign.take(40),
            "risingSign" to state.profile.risingSign.take(40)
        )

        val progressMap = state.progress.entries
            .take(50)
            .associate { it.key.take(80) to it.value }

        val chartNotesMap = state.chartNotes.entries
            .take(50)
            .associate { it.key.take(80) to it.value.take(2000) }

        val journalList = state.journalEntries
            .takeLast(500)
            .map { it.take(1000) }

        val journeyMap = state.journeyCompleted.entries
            .take(50)
            .associate { it.key.take(80) to it.value }

        val centersMap = state.humanDesign.centers.entries
            .take(20)
            .associate { it.key.take(60) to it.value.take(80) }

        val hdMap = mapOf(
            "type" to state.humanDesign.type.take(80),
            "strategy" to state.humanDesign.strategy.take(120),
            "authority" to state.humanDesign.authority.take(120),
            "profile" to state.humanDesign.profile.take(40),
            "centers" to centersMap,
            "gates" to state.humanDesign.gates.take(500),
            "channels" to state.humanDesign.channels.take(500),
            "notes" to state.humanDesign.notes.take(4000)
        )

        val freqMap = mapOf(
            "hz" to state.frequencyLab.hz.coerceIn(40f, 1000f).toDouble(),
            "reflection" to state.frequencyLab.reflection.take(4000)
        )

        val lunarMap = mapOf(
            "date" to state.lunarCalendar.date.take(32),
            "reflection" to state.lunarCalendar.reflection.take(4000)
        )

        val dailyMap = mapOf(
            "date" to state.dailyDashboard.date.take(32),
            "completed" to state.dailyDashboard.completed,
            "reflection" to state.dailyDashboard.reflection.take(4000)
        )

        val chakraMap = mapOf(
            "selected" to state.chakraStudio.selected.coerceIn(0, 6),
            "sessions" to state.chakraStudio.sessions.coerceIn(0, 100000),
            "minutes" to state.chakraStudio.minutes.coerceIn(0, 1000000),
            "reflection" to state.chakraStudio.reflection.take(4000)
        )

        val geoMap = mapOf(
            "selected" to state.sacredGeometry.selected.coerceIn(0, 3),
            "reflection" to state.sacredGeometry.reflection.take(4000)
        )

        return mapOf(
            "schemaVersion" to 2,
            "updatedAtEpochMs" to epochMs,
            "profile" to profileMap,
            "progress" to progressMap,
            "chartNotes" to chartNotesMap,
            "journalEntries" to journalList,
            "journeyCompleted" to journeyMap,
            "humanDesign" to hdMap,
            "frequencyLab" to freqMap,
            "lunarCalendar" to lunarMap,
            "dailyDashboard" to dailyMap,
            "chakraStudio" to chakraMap,
            "sacredGeometry" to geoMap,
            "updatedAt" to FieldValue.serverTimestamp()
        )
    }

    @Suppress("UNCHECKED_CAST")
    private fun decodeSnapshot(snapshot: DocumentSnapshot): InnerAtlasState {
        val data = snapshot.data ?: return InnerAtlasState()

        val profMap = data["profile"] as? Map<String, Any?> ?: emptyMap()
        val profile = UserProfile(
            name = (profMap["name"] as? String).orEmpty(),
            birthDate = (profMap["birthDate"] as? String).orEmpty(),
            birthTime = (profMap["birthTime"] as? String).orEmpty(),
            birthplace = (profMap["birthplace"] as? String).orEmpty(),
            timezone = (profMap["timezone"] as? String).orEmpty(),
            sunSign = (profMap["sunSign"] as? String).orEmpty(),
            moonSign = (profMap["moonSign"] as? String).orEmpty(),
            risingSign = (profMap["risingSign"] as? String).orEmpty()
        )

        val progress = (data["progress"] as? Map<String, Any?>).orEmpty()
            .mapValues { (_, v) -> (v as? Number)?.toInt() ?: 0 }

        val chartNotes = (data["chartNotes"] as? Map<String, Any?>).orEmpty()
            .mapValues { (_, v) -> (v as? String).orEmpty() }

        val journalEntries = (data["journalEntries"] as? List<Any?>).orEmpty()
            .mapNotNull { it as? String }

        val journeyCompleted = (data["journeyCompleted"] as? Map<String, Any?>).orEmpty()
            .mapValues { (_, v) -> (v as? Boolean) ?: false }

        val hdMap = data["humanDesign"] as? Map<String, Any?> ?: emptyMap()
        val hdCenters = (hdMap["centers"] as? Map<String, Any?>).orEmpty()
            .mapValues { (_, v) -> (v as? String).orEmpty() }
        val humanDesign = HumanDesignNotes(
            type = (hdMap["type"] as? String).orEmpty(),
            strategy = (hdMap["strategy"] as? String).orEmpty(),
            authority = (hdMap["authority"] as? String).orEmpty(),
            profile = (hdMap["profile"] as? String).orEmpty(),
            centers = hdCenters,
            gates = (hdMap["gates"] as? String).orEmpty(),
            channels = (hdMap["channels"] as? String).orEmpty(),
            notes = (hdMap["notes"] as? String).orEmpty()
        )

        val freqMap = data["frequencyLab"] as? Map<String, Any?> ?: emptyMap()
        val frequencyLab = FrequencyLabState(
            hz = ((freqMap["hz"] as? Number)?.toFloat() ?: 440f).coerceIn(40f, 1000f),
            reflection = (freqMap["reflection"] as? String).orEmpty()
        )

        val lunarMap = data["lunarCalendar"] as? Map<String, Any?> ?: emptyMap()
        val lunarCalendar = LunarCalendarState(
            date = (lunarMap["date"] as? String).orEmpty(),
            reflection = (lunarMap["reflection"] as? String).orEmpty()
        )

        val dailyMap = data["dailyDashboard"] as? Map<String, Any?> ?: emptyMap()
        val dailyDashboard = DailyDashboardState(
            date = (dailyMap["date"] as? String).orEmpty(),
            completed = (dailyMap["completed"] as? Boolean) ?: false,
            reflection = (dailyMap["reflection"] as? String).orEmpty()
        )

        val chakraMap = data["chakraStudio"] as? Map<String, Any?> ?: emptyMap()
        val chakraStudio = ChakraStudioState(
            selected = ((chakraMap["selected"] as? Number)?.toInt() ?: 0).coerceIn(0, 6),
            sessions = ((chakraMap["sessions"] as? Number)?.toInt() ?: 0).coerceAtLeast(0),
            minutes = ((chakraMap["minutes"] as? Number)?.toInt() ?: 0).coerceAtLeast(0),
            reflection = (chakraMap["reflection"] as? String).orEmpty()
        )

        val geoMap = data["sacredGeometry"] as? Map<String, Any?> ?: emptyMap()
        val sacredGeometry = SacredGeometryState(
            selected = ((geoMap["selected"] as? Number)?.toInt() ?: 0).coerceIn(0, 3),
            reflection = (geoMap["reflection"] as? String).orEmpty()
        )

        val serverUpdatedMs = snapshot.getTimestamp("updatedAt", DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            ?.toDate()?.time ?: 0L
        val clientUpdatedMs = (data["updatedAtEpochMs"] as? Number)?.toLong() ?: 0L

        return InnerAtlasState(
            profile = profile,
            progress = progress,
            chartNotes = chartNotes,
            journalEntries = journalEntries,
            journeyCompleted = journeyCompleted,
            humanDesign = humanDesign,
            frequencyLab = frequencyLab,
            lunarCalendar = lunarCalendar,
            dailyDashboard = dailyDashboard,
            chakraStudio = chakraStudio,
            sacredGeometry = sacredGeometry,
            updatedAtEpochMs = maxOf(clientUpdatedMs, serverUpdatedMs)
        )
    }
}
