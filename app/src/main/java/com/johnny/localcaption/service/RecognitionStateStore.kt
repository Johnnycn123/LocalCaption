package com.johnny.localcaption.service

import com.johnny.localcaption.asr.RecognitionMode
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

object RecognitionStateStore {
    private val mutableState = MutableStateFlow(RecognitionUiState())
    val state: StateFlow<RecognitionUiState> = mutableState.asStateFlow()

    private val mutableAnnouncements = MutableSharedFlow<String>(extraBufferCapacity = 8)
    val announcements: SharedFlow<String> = mutableAnnouncements.asSharedFlow()

    fun startListening(mode: RecognitionMode) {
        val now = System.currentTimeMillis()
        mutableState.value = RecognitionUiState(
            status = RecognitionStatus.Listening,
            isRunning = true,
            startedAtMillis = now,
            modeTitle = mode.title,
            modelName = mode.modelName,
        )
        announce("${mode.title}，正在聆听普通话语音")
    }

    fun updatePartial(text: String) {
        mutableState.update {
            if (it.partialText == text && it.status == RecognitionStatus.Recognizing) return@update it
            it.copy(
                status = RecognitionStatus.Recognizing,
                partialText = text,
                latestError = null,
            )
        }
    }

    fun appendFinal(text: String, endedAtMillis: Long) {
        mutableState.update {
            val spacer = if (it.finalText.isBlank()) "" else "\n"
            it.copy(
                status = RecognitionStatus.Listening,
                partialText = "",
                finalText = it.finalText + spacer + text,
                latestSegmentEndedAtMillis = endedAtMillis,
            )
        }
        announce("已生成一段普通话字幕")
    }

    fun stop() {
        mutableState.update {
            it.copy(
                status = RecognitionStatus.Idle,
                partialText = "",
                isRunning = false,
            )
        }
        announce("已停止普通话实时字幕")
    }

    fun error(message: String) {
        mutableState.update {
            it.copy(
                status = RecognitionStatus.Error,
                latestError = message,
                isRunning = false,
            )
        }
        announce(message)
    }

    private fun announce(message: String) {
        mutableAnnouncements.tryEmit(message)
    }
}
