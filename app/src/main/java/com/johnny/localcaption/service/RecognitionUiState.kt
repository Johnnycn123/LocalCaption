package com.johnny.localcaption.service

import com.johnny.localcaption.asr.RecognitionError
import com.johnny.localcaption.asr.RecognitionMode

enum class RecognitionStatus {
    Idle,
    Listening,
    Recognizing,
    Stopping,
    Error,
}

data class RecognitionUiState(
    val status: RecognitionStatus = RecognitionStatus.Idle,
    val partialText: String = "",
    val finalText: String = "",
    val error: RecognitionError? = null,
    val isRunning: Boolean = false,
    val startedAtMillis: Long? = null,
    val latestSegmentEndedAtMillis: Long? = null,
    val mode: RecognitionMode = RecognitionMode.Quick,
)
