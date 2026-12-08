package com.example

import com.example.data.AtlasCalculators
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {
    @Test
    fun lifePath_validatesLeapYearsAndMasterNumbers() {
        assertEquals("8", AtlasCalculators.calculateLifePath("1995-08-21"))
        assertEquals("", AtlasCalculators.calculateLifePath("1995-02-29"))
        assertEquals("6", AtlasCalculators.calculateLifePath("2000-02-29"))
        assertEquals("11", AtlasCalculators.calculateLifePath("1991-09-09"))
    }

    @Test
    fun lunarSnapshot_validatesDatesAndReturnsPhase() {
        val valid = AtlasCalculators.calculateLunarSnapshot("2026-12-07")
        assertTrue(valid.valid)
        assertTrue(valid.phase.isNotEmpty())
        assertEquals("Sagittarius", valid.sunSign)

        val invalid = AtlasCalculators.calculateLunarSnapshot("2026-02-30")
        assertFalse(invalid.valid)
    }

    @Test
    fun frequencyMetrics_computesPeriodAndWavelength() {
        val metrics = AtlasCalculators.computeFrequencyMetrics(440f)
        assertEquals(440, metrics.hz)
        assertEquals(2.2727, metrics.periodMs, 0.01)
        assertEquals(0.7795, metrics.wavelengthMeters, 0.01)
    }
}
