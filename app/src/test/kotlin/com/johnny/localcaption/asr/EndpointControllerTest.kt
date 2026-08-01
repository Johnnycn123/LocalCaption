package com.johnny.localcaption.asr

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class EndpointControllerTest {
    private val controller = EndpointController()

    @Test
    fun `persists a non-empty final result at an endpoint`() {
        val update = RecognitionUpdate(
            partialText = "",
            finalText = "测试完成",
            endpointReached = true,
        )

        assertTrue(controller.shouldPersist(update))
    }

    @Test
    fun `does not persist partial results`() {
        val update = RecognitionUpdate(
            partialText = "正在识别",
            endpointReached = false,
        )

        assertFalse(controller.shouldPersist(update))
    }

    @Test
    fun `does not persist a blank final result`() {
        val update = RecognitionUpdate(
            partialText = "",
            finalText = "   ",
            endpointReached = true,
        )

        assertFalse(controller.shouldPersist(update))
    }
}
