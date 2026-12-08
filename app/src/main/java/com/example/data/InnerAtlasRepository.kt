package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONException
import org.json.JSONObject

private val Context.innerAtlasDataStore: DataStore<Preferences> by preferencesDataStore(name = "inner_atlas_store")

sealed class BackupValidationResult {
    data class Valid(val state: InnerAtlasState) : BackupValidationResult()
    data class Invalid(val message: String) : BackupValidationResult()
}

class InnerAtlasRepository(private val context: Context) {

    private val stateKey = stringPreferencesKey("inner_atlas_state_v2")

    val stateFlow: Flow<InnerAtlasState> = context.innerAtlasDataStore.data.map { prefs ->
        val raw = prefs[stateKey]
        if (raw.isNullOrBlank()) {
            InnerAtlasState()
        } else {
            decodeStateJson(raw) ?: InnerAtlasState()
        }
    }

    suspend fun saveState(state: InnerAtlasState) {
        val json = encodeStateJson(state, includeBackupHeader = false).toString()
        context.innerAtlasDataStore.edit { prefs ->
            prefs[stateKey] = json
        }
    }

    fun exportBackupJson(state: InnerAtlasState): String {
        return encodeStateJson(state, includeBackupHeader = true).toString(2)
    }

    fun validateAndParseBackup(rawText: String): BackupValidationResult {
        val root = try {
            JSONObject(rawText.trim())
        } catch (_: JSONException) {
            return BackupValidationResult.Invalid("Invalid JSON backup. Your current data is unchanged.")
        }

        if (root.optString("app", "") != "Inner Atlas") {
            return BackupValidationResult.Invalid("This file is not an Inner Atlas backup. Your current data is unchanged.")
        }

        val version = root.optInt("version", 1)
        if (version < 1 || version > 2) {
            return BackupValidationResult.Invalid("This backup version is not supported by this build.")
        }

        val dictKeys = listOf(
            "profile", "progress", "chart_notes", "journey_completed",
            "human_design", "frequency_lab", "lunar_calendar",
            "daily_dashboard", "chakra_studio", "sacred_geometry"
        )
        for (key in dictKeys) {
            if (root.has(key) && root.optJSONObject(key) == null) {
                return BackupValidationResult.Invalid("The backup contains invalid data in: $key. Nothing was changed.")
            }
        }
        if (root.has("journal_entries") && root.optJSONArray("journal_entries") == null) {
            return BackupValidationResult.Invalid("The journal section is invalid. Nothing was changed.")
        }

        val parsed = decodeStateFromObject(root)
        return BackupValidationResult.Valid(parsed)
    }

    private fun encodeStateJson(state: InnerAtlasState, includeBackupHeader: Boolean): JSONObject {
        val root = JSONObject()
        if (includeBackupHeader) {
            root.put("app", "Inner Atlas")
            root.put("version", 2)
        }
        root.put("updated_at_epoch_ms", state.updatedAtEpochMs)

        root.put("profile", JSONObject().apply {
            put("name", state.profile.name)
            put("birth_date", state.profile.birthDate)
            put("birth_time", state.profile.birthTime)
            put("birthplace", state.profile.birthplace)
            put("timezone", state.profile.timezone)
            put("sun_sign", state.profile.sunSign)
            put("moon_sign", state.profile.moonSign)
            put("rising_sign", state.profile.risingSign)
        })

        root.put("progress", JSONObject().apply {
            state.progress.forEach { (k, v) -> put(k, v) }
        })

        root.put("chart_notes", JSONObject().apply {
            state.chartNotes.forEach { (k, v) -> put(k, v) }
        })

        root.put("journal_entries", JSONArray().apply {
            state.journalEntries.forEach { put(it) }
        })

        root.put("journey_completed", JSONObject().apply {
            state.journeyCompleted.forEach { (k, v) -> put(k, v) }
        })

        root.put("human_design", JSONObject().apply {
            put("type", state.humanDesign.type)
            put("strategy", state.humanDesign.strategy)
            put("authority", state.humanDesign.authority)
            put("profile", state.humanDesign.profile)
            put("centers", JSONObject().apply {
                state.humanDesign.centers.forEach { (k, v) -> put(k, v) }
            })
            put("gates", state.humanDesign.gates)
            put("channels", state.humanDesign.channels)
            put("notes", state.humanDesign.notes)
        })

        root.put("frequency_lab", JSONObject().apply {
            put("hz", state.frequencyLab.hz.toDouble())
            put("reflection", state.frequencyLab.reflection)
        })

        root.put("lunar_calendar", JSONObject().apply {
            put("date", state.lunarCalendar.date)
            put("reflection", state.lunarCalendar.reflection)
        })

        root.put("daily_dashboard", JSONObject().apply {
            put("date", state.dailyDashboard.date)
            put("completed", state.dailyDashboard.completed)
            put("reflection", state.dailyDashboard.reflection)
        })

        root.put("chakra_studio", JSONObject().apply {
            put("selected", state.chakraStudio.selected)
            put("sessions", state.chakraStudio.sessions)
            put("minutes", state.chakraStudio.minutes)
            put("reflection", state.chakraStudio.reflection)
        })

        root.put("sacred_geometry", JSONObject().apply {
            put("selected", state.sacredGeometry.selected)
            put("reflection", state.sacredGeometry.reflection)
        })

        return root
    }

    private fun decodeStateJson(raw: String): InnerAtlasState? {
        return try {
            decodeStateFromObject(JSONObject(raw))
        } catch (_: JSONException) {
            null
        }
    }

    private fun decodeStateFromObject(root: JSONObject): InnerAtlasState {
        val profObj = root.optJSONObject("profile")
        val profile = UserProfile(
            name = profObj?.optString("name", "") ?: "",
            birthDate = profObj?.optString("birth_date", "") ?: "",
            birthTime = profObj?.optString("birth_time", "") ?: "",
            birthplace = profObj?.optString("birthplace", "") ?: "",
            timezone = profObj?.optString("timezone", "") ?: "",
            sunSign = profObj?.optString("sun_sign", "") ?: "",
            moonSign = profObj?.optString("moon_sign", "") ?: "",
            risingSign = profObj?.optString("rising_sign", "") ?: ""
        )

        val progress = mutableMapOf<String, Int>()
        root.optJSONObject("progress")?.let { obj ->
            val keys = obj.keys()
            while (keys.hasNext()) {
                val key = keys.next()
                progress[key] = obj.optInt(key, 0)
            }
        }

        val chartNotes = mutableMapOf<String, String>()
        root.optJSONObject("chart_notes")?.let { obj ->
            val keys = obj.keys()
            while (keys.hasNext()) {
                val key = keys.next()
                chartNotes[key] = obj.optString(key, "")
            }
        }

        val journalEntries = mutableListOf<String>()
        root.optJSONArray("journal_entries")?.let { arr ->
            for (i in 0 until arr.length()) {
                journalEntries.add(arr.optString(i, ""))
            }
        }

        val journeyCompleted = mutableMapOf<String, Boolean>()
        root.optJSONObject("journey_completed")?.let { obj ->
            val keys = obj.keys()
            while (keys.hasNext()) {
                val key = keys.next()
                journeyCompleted[key] = obj.optBoolean(key, false)
            }
        }

        val hdObj = root.optJSONObject("human_design")
        val hdCenters = mutableMapOf<String, String>()
        hdObj?.optJSONObject("centers")?.let { obj ->
            val keys = obj.keys()
            while (keys.hasNext()) {
                val key = keys.next()
                hdCenters[key] = obj.optString(key, "")
            }
        }
        val humanDesign = HumanDesignNotes(
            type = hdObj?.optString("type", "") ?: "",
            strategy = hdObj?.optString("strategy", "") ?: "",
            authority = hdObj?.optString("authority", "") ?: "",
            profile = hdObj?.optString("profile", "") ?: "",
            centers = hdCenters,
            gates = hdObj?.optString("gates", "") ?: "",
            channels = hdObj?.optString("channels", "") ?: "",
            notes = hdObj?.optString("notes", "") ?: ""
        )

        val freqObj = root.optJSONObject("frequency_lab")
        val frequencyLab = FrequencyLabState(
            hz = (freqObj?.optDouble("hz", 440.0) ?: 440.0).toFloat().coerceIn(40f, 1000f),
            reflection = freqObj?.optString("reflection", "") ?: ""
        )

        val lunarObj = root.optJSONObject("lunar_calendar")
        val lunarCalendar = LunarCalendarState(
            date = lunarObj?.optString("date", "") ?: "",
            reflection = lunarObj?.optString("reflection", "") ?: ""
        )

        val dailyObj = root.optJSONObject("daily_dashboard")
        val dailyDashboard = DailyDashboardState(
            date = dailyObj?.optString("date", "") ?: "",
            completed = dailyObj?.optBoolean("completed", false) ?: false,
            reflection = dailyObj?.optString("reflection", "") ?: ""
        )

        val chakraObj = root.optJSONObject("chakra_studio")
        val chakraStudio = ChakraStudioState(
            selected = (chakraObj?.optInt("selected", 0) ?: 0).coerceIn(0, 6),
            sessions = chakraObj?.optInt("sessions", 0) ?: 0,
            minutes = chakraObj?.optInt("minutes", 0) ?: 0,
            reflection = chakraObj?.optString("reflection", "") ?: ""
        )

        val geoObj = root.optJSONObject("sacred_geometry")
        val sacredGeometry = SacredGeometryState(
            selected = (geoObj?.optInt("selected", 0) ?: 0).coerceIn(0, 3),
            reflection = geoObj?.optString("reflection", "") ?: ""
        )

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
            updatedAtEpochMs = root.optLong("updated_at_epoch_ms", 0L)
        )
    }
}
