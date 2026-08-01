package com.johnny.localcaption.asr

import org.junit.Assert.assertEquals
import org.junit.Test

class SecondPassCorrectorTest {
    @Test
    fun `normalizes whitespace phrases and Chinese punctuation`() {
        val result = SecondPassCorrector().correct(
            "  sherpa onnx ,  zip former !  ",
        )

        assertEquals("sherpa-onnx， Zipformer！", result)
    }

    @Test
    fun `supports a custom correction dictionary`() {
        val corrector = SecondPassCorrector(mapOf("本地字幕" to "LocalCaption"))

        assertEquals("LocalCaption。", corrector.correct("本地字幕."))
    }
}
