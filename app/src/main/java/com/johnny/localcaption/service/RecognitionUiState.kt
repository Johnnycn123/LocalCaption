package com.johnny.localcaption.service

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
    val latestError: String? = null,
    val isRunning: Boolean = false,
    val startedAtMillis: Long? = null,
    val latestSegmentEndedAtMillis: Long? = null,
    val modeTitle: String = "快速模式",
    val modelName: String = "Zipformer Small CTC 25MB",
)
