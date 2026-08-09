package com.johnny.localcaption.asr

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Test

class RecognitionModeTest {
    @Test
    fun `restores a persisted mode`() {
        assertEquals(RecognitionMode.Accurate, RecognitionMode.fromName("Accurate"))
        assertEquals(RecognitionMode.English, RecognitionMode.fromName("English"))
    }

    @Test
    fun `falls back to quick mode for missing or unknown values`() {
        assertEquals(RecognitionMode.Quick, RecognitionMode.fromName(null))
        assertEquals(RecognitionMode.Quick, RecognitionMode.fromName("unknown"))
    }

    @Test
    fun `mandarin pause modes share one model and english uses its own`() {
        assertEquals(RecognitionMode.Quick.modelDir, RecognitionMode.Accurate.modelDir)
        assertNotEquals(RecognitionMode.Quick.modelDir, RecognitionMode.English.modelDir)
    }
}
