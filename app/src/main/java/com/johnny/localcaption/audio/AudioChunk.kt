package com.johnny.localcaption.audio

data class AudioChunk(
    val samples: FloatArray,
    val sampleRate: Int,
    val capturedAtMillis: Long,
)
