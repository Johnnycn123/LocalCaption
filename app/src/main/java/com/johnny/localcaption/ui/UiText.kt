package com.johnny.localcaption.ui

import androidx.annotation.StringRes
import com.johnny.localcaption.R
import com.johnny.localcaption.asr.RecognitionError
import com.johnny.localcaption.service.RecognitionStatus
import com.johnny.localcaption.service.RecognitionUiState

@StringRes
fun RecognitionError.messageRes(): Int = when (this) {
    RecognitionError.MicrophonePermissionDenied -> R.string.error_permission
    RecognitionError.ModelFilesMissing -> R.string.error_model_missing
    RecognitionError.NativeRuntimeMissing -> R.string.error_native_missing
    RecognitionError.MicrophoneUnavailable -> R.string.error_microphone
    RecognitionError.ForegroundServiceBlocked -> R.string.error_service_blocked
    RecognitionError.Unexpected -> R.string.error_unexpected
}

@StringRes
fun RecognitionUiState.statusRes(): Int = when (status) {
    RecognitionStatus.Idle -> if (startedAtMillis == null) R.string.status_idle else R.string.status_stopped
    RecognitionStatus.Listening -> R.string.status_listening
    RecognitionStatus.Recognizing -> R.string.status_recognizing
    RecognitionStatus.Stopping -> R.string.status_stopping
    RecognitionStatus.Error -> if (error == RecognitionError.MicrophonePermissionDenied) {
        R.string.status_permission
    } else {
        R.string.status_error
    }
}
