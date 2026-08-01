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
    val modeTitle: String = "短停顿模式",
    val modelName: String = "中文普通话 Zipformer 14M（INT8）",
)
