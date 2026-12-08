package com.example.data

import androidx.compose.runtime.Immutable

@Immutable
data class UserProfile(
    val name: String = "",
    val birthDate: String = "",
    val birthTime: String = "",
    val birthplace: String = "",
    val timezone: String = "",
    val sunSign: String = "",
    val moonSign: String = "",
    val risingSign: String = ""
)

@Immutable
data class HumanDesignNotes(
    val type: String = "",
    val strategy: String = "",
    val authority: String = "",
    val profile: String = "",
    val centers: Map<String, String> = emptyMap(),
    val gates: String = "",
    val channels: String = "",
    val notes: String = ""
)

@Immutable
data class FrequencyLabState(
    val hz: Float = 440f,
    val reflection: String = ""
)

@Immutable
data class LunarCalendarState(
    val date: String = "",
    val reflection: String = ""
)

@Immutable
data class DailyDashboardState(
    val date: String = "",
    val completed: Boolean = false,
    val reflection: String = ""
)

@Immutable
data class ChakraStudioState(
    val selected: Int = 0,
    val sessions: Int = 0,
    val minutes: Int = 0,
    val reflection: String = ""
)

@Immutable
data class SacredGeometryState(
    val selected: Int = 0,
    val reflection: String = ""
)

@Immutable
data class InnerAtlasState(
    val profile: UserProfile = UserProfile(),
    val progress: Map<String, Int> = emptyMap(),
    val chartNotes: Map<String, String> = emptyMap(),
    val journalEntries: List<String> = emptyList(),
    val journeyCompleted: Map<String, Boolean> = emptyMap(),
    val humanDesign: HumanDesignNotes = HumanDesignNotes(),
    val frequencyLab: FrequencyLabState = FrequencyLabState(),
    val lunarCalendar: LunarCalendarState = LunarCalendarState(),
    val dailyDashboard: DailyDashboardState = DailyDashboardState(),
    val chakraStudio: ChakraStudioState = ChakraStudioState(),
    val sacredGeometry: SacredGeometryState = SacredGeometryState(),
    val updatedAtEpochMs: Long = 0L
)
