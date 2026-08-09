package com.johnny.localcaption.service

import com.johnny.localcaption.asr.RecognitionError
import com.johnny.localcaption.asr.RecognitionMode
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

object RecognitionStateStore {
    private val mutableState = MutableStateFlow(RecognitionUiState())
    val state: StateFlow<RecognitionUiState> = mutableState.asStateFlow()

    fun startListening(mode: RecognitionMode, startedAtMillis: Long) {
        mutableState.value = RecognitionUiState(
            status = RecognitionStatus.Listening,
            isRunning = true,
            startedAtMillis = startedAtMillis,
            mode = mode,
        )
    }

    fun updatePartial(text: String) {
        mutableState.update {
            if (it.partialText == text || it.status == RecognitionStatus.Stopping) return@update it
            it.copy(
                status = if (text.isBlank()) RecognitionStatus.Listening else RecognitionStatus.Recognizing,
                partialText = text,
            )
        }
    }

    fun appendFinal(text: String, endedAtMillis: Long) {
        mutableState.update {
            val spacer = if (it.finalText.isBlank()) "" else "\n"
            it.copy(
                status = if (it.status == RecognitionStatus.Stopping) it.status else RecognitionStatus.Listening,
                partialText = "",
                finalText = it.finalText + spacer + text,
                latestSegmentEndedAtMillis = endedAtMillis,
            )
        }
    }

    fun stopping() {
        mutableState.update { it.copy(status = RecognitionStatus.Stopping) }
    }

    /** Ends the session; a non-null [error] is kept on screen until the next start. */
    fun finish(error: RecognitionError? = null) {
        mutableState.update {
            it.copy(
                status = if (error != null) RecognitionStatus.Error else RecognitionStatus.Idle,
                error = error ?: it.error,
                partialText = "",
                isRunning = false,
            )
        }
    }

    fun fail(error: RecognitionError) = finish(error)
}
