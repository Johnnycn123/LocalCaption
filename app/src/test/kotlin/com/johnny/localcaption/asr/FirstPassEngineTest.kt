package com.johnny.localcaption.asr

import com.johnny.localcaption.audio.AudioChunk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class FirstPassEngineTest {
    private class FakeRecognizer(
        private val updates: List<RecognitionUpdate>,
        private val tail: RecognitionUpdate? = null,
        private val failOnInit: Throwable? = null,
    ) : StreamingRecognizer {
        var released = false
        private var index = 0

        override fun initialize() {
            failOnInit?.let { throw it }
        }

        override fun accept(chunk: AudioChunk) = updates[index++]
        override fun finish() = tail
        override fun release() {
            released = true
        }
    }

    private fun chunks(count: Int) = flowOf(*Array(count) { AudioChunk(FloatArray(4), 16_000, 0L) })

    @Test
    fun `emits partials, endpoint finals and the flushed tail, then releases`() = runBlocking {
        val recognizer = FakeRecognizer(
            updates = listOf(
                RecognitionUpdate(partialText = "你"),
                RecognitionUpdate(partialText = "你好", finalText = "你好", endpointReached = true),
            ),
            tail = RecognitionUpdate(partialText = "再见", finalText = "再见", endpointReached = true),
        )

        val events = FirstPassEngine(recognizer, Dispatchers.Unconfined).recognize(chunks(2)).toList()

        val finals = events.filterIsInstance<RecognitionEvent.Final>().map { it.update.finalText }
        assertEquals(listOf("你好", "再见"), finals)
        assertEquals(2, events.count { it is RecognitionEvent.Partial })
        assertTrue(recognizer.released)
    }

    @Test
    fun `maps initialization failures to a typed error and still releases`() = runBlocking {
        val recognizer = FakeRecognizer(
            updates = emptyList(),
            failOnInit = RecognitionException(RecognitionError.ModelFilesMissing, "missing"),
        )

        val events = FirstPassEngine(recognizer, Dispatchers.Unconfined).recognize(chunks(1)).toList()

        assertEquals(RecognitionError.ModelFilesMissing, (events.single() as RecognitionEvent.Error).error)
        assertTrue(recognizer.released)
    }

    @Test
    fun `maps a missing native runtime to its own error`() {
        assertEquals(RecognitionError.NativeRuntimeMissing, UnsatisfiedLinkError("x").toRecognitionError())
        assertEquals(RecognitionError.MicrophonePermissionDenied, SecurityException("x").toRecognitionError())
    }
}
