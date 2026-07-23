package com.johnny.localcaption.asr

import org.junit.Assert.assertEquals
import org.junit.Test

class RecognitionModeTest {
    @Test
    fun `restores a persisted mode`() {
        assertEquals(RecognitionMode.Accurate, RecognitionMode.fromName("Accurate"))
    }

    @Test
    fun `falls back to quick mode for missing or unknown values`() {
        assertEquals(RecognitionMode.Quick, RecognitionMode.fromName(null))
        assertEquals(RecognitionMode.Quick, RecognitionMode.fromName("unknown"))
    }
}
