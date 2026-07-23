package com.johnny.localcaption.asr

data class TokenTimestamp(
    val token: String,
    val timestampSeconds: Float,
)

data class RecognitionUpdate(
    val partialText: String,
    val finalText: String? = null,
    val tokens: List<TokenTimestamp> = emptyList(),
    val endpointReached: Boolean = false,
    val capturedAtMillis: Long = System.currentTimeMillis(),
)

sealed interface RecognitionEvent {
    data class Partial(val update: RecognitionUpdate) : RecognitionEvent
    data class Final(val update: RecognitionUpdate) : RecognitionEvent
    data class Error(val message: String, val cause: Throwable? = null) : RecognitionEvent
}
