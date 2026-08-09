package com.johnny.localcaption.ui

import android.app.Application
import android.content.Context
import android.content.Intent
import androidx.annotation.StringRes
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.johnny.localcaption.LocalCaptionApp
import com.johnny.localcaption.R
import com.johnny.localcaption.asr.RecognitionError
import com.johnny.localcaption.asr.RecognitionMode
import com.johnny.localcaption.data.TranscriptEntity
import com.johnny.localcaption.service.RecognitionStateStore
import com.johnny.localcaption.service.RecognizerService
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class CaptionFontScale(
    @StringRes val labelRes: Int,
    val bodySp: Float,
    val lineHeightMultiplier: Float,
) {
    Standard(R.string.font_standard, 28f, 1.35f),
    Large(R.string.font_large, 36f, 1.35f),
    ExtraLarge(R.string.font_extra_large, 44f, 1.3f);

    companion object {
        fun fromStoredName(name: String?): CaptionFontScale {
            return entries.firstOrNull { it.name == name } ?: when (name) {
                "Small" -> Standard
                "Medium" -> Large
                "Large" -> ExtraLarge
                else -> Large
            }
        }
    }
}

class MainViewModel(application: Application) : AndroidViewModel(application) {
    private val app = application as LocalCaptionApp
    private val preferences = application.getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE)

    val recognitionState = RecognitionStateStore.state
    val fontScale = MutableStateFlow(CaptionFontScale.fromStoredName(preferences.getString(KEY_FONT_SCALE, null)))
    val selectedMode = MutableStateFlow(RecognitionMode.fromName(preferences.getString(KEY_RECOGNITION_MODE, null)))

    val transcripts: StateFlow<List<TranscriptEntity>> = app.repository.observeTranscripts(false)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    fun startRecognition() {
        val context = getApplication<Application>()
        val intent = Intent(context, RecognizerService::class.java)
            .setAction(RecognizerService.ACTION_START)
            .putExtra(RecognizerService.EXTRA_MODE, selectedMode.value.name)
        context.startForegroundService(intent)
    }

    fun stopRecognition() {
        val context = getApplication<Application>()
        context.startService(
            Intent(context, RecognizerService::class.java)
                .setAction(RecognizerService.ACTION_STOP),
        )
    }

    fun setFontScale(scale: CaptionFontScale) {
        fontScale.value = scale
        preferences.edit().putString(KEY_FONT_SCALE, scale.name).apply()
    }

    fun setRecognitionMode(mode: RecognitionMode) {
        if (recognitionState.value.isRunning) return
        selectedMode.value = mode
        preferences.edit().putString(KEY_RECOGNITION_MODE, mode.name).apply()
    }

    fun setFavorite(id: Long, favorite: Boolean) {
        viewModelScope.launch {
            app.repository.setFavorite(id, favorite)
        }
    }

    fun deleteTranscript(id: Long) {
        viewModelScope.launch {
            app.repository.delete(id)
        }
    }

    fun reportPermissionDenied() {
        RecognitionStateStore.fail(RecognitionError.MicrophonePermissionDenied)
    }

    companion object {
        private const val PREFERENCES_NAME = "ui_settings"
        private const val KEY_FONT_SCALE = "caption_font_scale"
        private const val KEY_RECOGNITION_MODE = "recognition_mode"
    }
}
