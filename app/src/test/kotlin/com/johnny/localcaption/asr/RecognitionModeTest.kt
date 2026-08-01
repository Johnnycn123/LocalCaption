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

    @Test
    fun `modes share the same Mandarin model and runtime settings`() {
        assertEquals(RecognitionMode.Quick.modelDir, RecognitionMode.Accurate.modelDir)
        assertEquals(RecognitionMode.Quick.modelName, RecognitionMode.Accurate.modelName)
        assertEquals(RecognitionMode.Quick.numThreads, RecognitionMode.Accurate.numThreads)
    }
}
