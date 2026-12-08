package com.example.data

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone
import kotlin.math.PI
import kotlin.math.cos

data class LunarSnapshot(
    val valid: Boolean,
    val phase: String = "",
    val ageDays: Double = 0.0,
    val illumination: Double = 0.0,
    val direction: String = "",
    val sunSign: String = "",
    val signNote: String = ""
)

data class FrequencyMetrics(
    val hz: Int,
    val periodMs: Double,
    val wavelengthMeters: Double,
    val rangeNote: String
)

object AtlasCalculators {

    fun todayIsoString(): String {
        val cal = Calendar.getInstance()
        return String.format(
            Locale.US,
            "%04d-%02d-%02d",
            cal.get(Calendar.YEAR),
            cal.get(Calendar.MONTH) + 1,
            cal.get(Calendar.DAY_OF_MONTH)
        )
    }

    fun currentTimestampString(): String {
        val fmt = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US)
        return fmt.format(Calendar.getInstance().time)
    }

    fun dailySeedIndex(modulo: Int): Int {
        if (modulo <= 0) return 0
        val cal = Calendar.getInstance()
        val dayNumber = cal.get(Calendar.DAY_OF_MONTH) + (cal.get(Calendar.MONTH) + 1) * 31
        return dayNumber % modulo
    }

    fun calculateLifePath(dateText: String): String {
        val trimmed = dateText.trim()
        val parts = trimmed.split("-")
        if (parts.size != 3 || parts[0].length != 4 || parts[1].length != 2 || parts[2].length != 2) {
            return ""
        }
        val y = parts[0].toIntOrNull() ?: return ""
        val m = parts[1].toIntOrNull() ?: return ""
        val d = parts[2].toIntOrNull() ?: return ""
        if (y < 1 || m < 1 || m > 12 || d < 1) return ""

        val daysInMonth = intArrayOf(31, 28, 31, 30, 31, 30, 31, 31, 30, 31, 30, 31)
        if (y % 400 == 0 || (y % 4 == 0 && y % 100 != 0)) {
            daysInMonth[1] = 29
        }
        if (d > daysInMonth[m - 1]) return ""

        var n = trimmed.filter { it.isDigit() }.sumOf { it.digitToInt() }
        while (n > 9 && n != 11 && n != 22 && n != 33) {
            n = n.toString().sumOf { it.digitToInt() }
        }
        return n.toString()
    }

    fun lifePathMeaning(lifePath: String): String = when (lifePath) {
        "1" -> "initiative"
        "2" -> "cooperation"
        "3" -> "creativity"
        "4" -> "structure"
        "5" -> "curiosity"
        "6" -> "care"
        "7" -> "reflection"
        "8" -> "stewardship"
        "9" -> "compassion"
        "11" -> "inspiration"
        "22" -> "practical vision"
        "33" -> "service"
        else -> "reflection"
    }

    fun calculateLunarSnapshot(dateText: String): LunarSnapshot {
        val trimmed = dateText.trim()
        val parts = trimmed.split("-")
        if (parts.size != 3 || parts[0].length != 4 || parts[1].length != 2 || parts[2].length != 2) {
            return LunarSnapshot(valid = false)
        }
        val year = parts[0].toIntOrNull() ?: return LunarSnapshot(valid = false)
        val month = parts[1].toIntOrNull() ?: return LunarSnapshot(valid = false)
        val day = parts[2].toIntOrNull() ?: return LunarSnapshot(valid = false)
        if (year < 1900 || year > 2200 || month < 1 || month > 12 || day < 1 || day > 31) {
            return LunarSnapshot(valid = false)
        }
        val cal = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
            isLenient = false
            set(year, month - 1, day, 12, 0, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val stampSeconds = try {
            cal.timeInMillis / 1000.0
        } catch (_: IllegalArgumentException) {
            return LunarSnapshot(valid = false)
        }

        val referenceNewMoon = 946728840.0
        val synodicMonth = 29.530588853
        val rawDays = (stampSeconds - referenceNewMoon) / 86400.0
        val ageDays = ((rawDays % synodicMonth) + synodicMonth) % synodicMonth
        val fraction = ageDays / synodicMonth
        val angle = 2.0 * PI * fraction
        val illuminated = (1.0 - cos(angle)) * 0.5

        val phaseName = when {
            fraction >= 0.0625 && fraction < 0.1875 -> "Waxing Crescent"
            fraction >= 0.1875 && fraction < 0.3125 -> "First Quarter"
            fraction >= 0.3125 && fraction < 0.4375 -> "Waxing Gibbous"
            fraction >= 0.4375 && fraction < 0.5625 -> "Full Moon"
            fraction >= 0.5625 && fraction < 0.6875 -> "Waning Gibbous"
            fraction >= 0.6875 && fraction < 0.8125 -> "Last Quarter"
            fraction >= 0.8125 && fraction < 0.9375 -> "Waning Crescent"
            else -> "New Moon"
        }

        val direction = if (fraction < 0.5) {
            "Waxing (illumination generally increasing)"
        } else {
            "Waning (illumination generally decreasing)"
        }

        val (sunSign, signNote) = approximateSunSign(month, day)
        return LunarSnapshot(
            valid = true,
            phase = phaseName,
            ageDays = ageDays,
            illumination = illuminated,
            direction = direction,
            sunSign = sunSign,
            signNote = signNote
        )
    }

    private fun approximateSunSign(month: Int, day: Int): Pair<String, String> {
        val key = month * 100 + day
        val sunSignName = when {
            key in 321..419 -> "Aries"
            key in 420..520 -> "Taurus"
            key in 521..620 -> "Gemini"
            key in 621..722 -> "Cancer"
            key in 723..822 -> "Leo"
            key in 823..922 -> "Virgo"
            key in 923..1022 -> "Libra"
            key in 1023..1121 -> "Scorpio"
            key in 1122..1221 -> "Sagittarius"
            key >= 1222 || key <= 119 -> "Capricorn"
            key in 120..218 -> "Aquarius"
            else -> "Pisces"
        }
        val note = "Approximate tropical date range; exact Sun-sign boundaries vary by year and time zone."
        return sunSignName to note
    }

    fun computeFrequencyMetrics(hzFloat: Float): FrequencyMetrics {
        val safeHz = hzFloat.coerceIn(40f, 1000f)
        val rounded = Math.round(safeHz)
        val periodMs = 1000.0 / safeHz
        val wavelength = 343.0 / safeHz
        val note = when {
            safeHz < 250f -> "Lower part of this explorer's range. Frequency is one factor in perceived pitch; loudness and tone quality are different properties."
            safeHz < 600f -> "Middle part of this explorer's range. The selected number describes cycles per second, not a wellness effect."
            else -> "Upper part of this explorer's range. Individual hearing varies; keep listening levels comfortable if using external audio."
        }
        return FrequencyMetrics(
            hz = rounded,
            periodMs = periodMs,
            wavelengthMeters = wavelength,
            rangeNote = note
        )
    }
}
