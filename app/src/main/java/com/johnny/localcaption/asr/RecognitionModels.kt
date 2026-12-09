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

enum class RecognitionError {
    MicrophonePermissionDenied,
    ModelFilesMissing,
    NativeRuntimeMissing,
    MicrophoneUnavailable,
    ForegroundServiceBlocked,
    Unexpected,
}

class RecognitionException(
    val error: RecognitionError,
    message: String,
    cause: Throwable? = null,
) : Exception(message, cause)

fun Throwable.toRecognitionError(): RecognitionError = when (this) {
    is RecognitionException -> error
    is SecurityException -> RecognitionError.MicrophonePermissionDenied
    is UnsatisfiedLinkError -> RecognitionError.NativeRuntimeMissing
    else -> RecognitionError.Unexpected
}

sealed interface RecognitionEvent {
    data class Partial(val update: RecognitionUpdate) : RecognitionEvent
    data class Final(val update: RecognitionUpdate) : RecognitionEvent
    data class Error(val error: RecognitionError, val cause: Throwable? = null) : RecognitionEvent
}

/** Streaming recognizer contract; lets the pipeline be unit tested without native code. */
interface StreamingRecognizer {
    fun initialize()
    fun accept(chunk: com.johnny.localcaption.audio.AudioChunk): RecognitionUpdate
    fun finish(): RecognitionUpdate?
    fun release()
}
