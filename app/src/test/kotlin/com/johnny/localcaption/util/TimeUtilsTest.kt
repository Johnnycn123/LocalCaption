package com.johnny.localcaption.util

import java.time.ZoneOffset
import org.junit.Assert.assertEquals
import org.junit.Test

class TimeUtilsTest {
    @Test
    fun `computes elapsed seconds`() {
        assertEquals(1.5, TimeUtils.durationSeconds(1_000, 2_500), 0.0001)
    }

    @Test
    fun `returns zero for incomplete or reversed ranges`() {
        assertEquals(0.0, TimeUtils.durationSeconds(null, 2_000), 0.0)
        assertEquals(0.0, TimeUtils.durationSeconds(2_000, null), 0.0)
        assertEquals(0.0, TimeUtils.durationSeconds(2_000, 1_000), 0.0)
    }

    @Test
    fun `formats date and time independent of locale`() {
        assertEquals("1970-01-01 00:01", TimeUtils.dateTime(60_000, ZoneOffset.UTC))
    }
}
