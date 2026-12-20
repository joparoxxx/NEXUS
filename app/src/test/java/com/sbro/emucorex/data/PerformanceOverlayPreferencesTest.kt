package com.sbro.emucorex.data

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PerformanceOverlayPreferencesTest {
    @Test
    fun batteryAndTemperatureMetricsAreAvailableAsIndependentOptions() {
        assertTrue((PerformanceOverlayMetrics.ALL and PerformanceOverlayMetrics.BATTERY) != 0)
        assertTrue((PerformanceOverlayMetrics.ALL and PerformanceOverlayMetrics.TEMPERATURE) != 0)
        assertFalse(PerformanceOverlayMetrics.BATTERY == PerformanceOverlayMetrics.TEMPERATURE)
    }

    @Test
    fun batteryAndTemperatureRemainOptInUntilThePlayerEnablesThem() {
        assertFalse(PerformanceOverlayMetrics.isEnabled(PerformanceOverlayMetrics.DEFAULT, PerformanceOverlayMetrics.BATTERY))
        assertFalse(PerformanceOverlayMetrics.isEnabled(PerformanceOverlayMetrics.DEFAULT, PerformanceOverlayMetrics.TEMPERATURE))
        assertTrue(PerformanceOverlayMetrics.isEnabled(PerformanceOverlayMetrics.DEFAULT or PerformanceOverlayMetrics.BATTERY, PerformanceOverlayMetrics.BATTERY))
        assertTrue(PerformanceOverlayMetrics.isEnabled(PerformanceOverlayMetrics.DEFAULT or PerformanceOverlayMetrics.TEMPERATURE, PerformanceOverlayMetrics.TEMPERATURE))
    }

    @Test
    fun sanitizingAnOverlayMaskPreservesBothDeviceMetrics() {
        val selected = PerformanceOverlayMetrics.BATTERY or PerformanceOverlayMetrics.TEMPERATURE
        assertTrue((PerformanceOverlayMetrics.sanitize(selected) and selected) == selected)
    }
}
