package com.johnny.localcaption.util

import org.junit.Assert.assertEquals
import org.junit.Test

class TimeUtilsTest {
    @Test
    fun `formats elapsed time to one decimal place`() {
        assertEquals("1.5 秒", TimeUtils.durationSeconds(1_000, 2_500))
    }

    @Test
    fun `returns zero for incomplete or reversed ranges`() {
        assertEquals("0.0 秒", TimeUtils.durationSeconds(null, 2_000))
        assertEquals("0.0 秒", TimeUtils.durationSeconds(2_000, null))
        assertEquals("0.0 秒", TimeUtils.durationSeconds(2_000, 1_000))
    }
}
