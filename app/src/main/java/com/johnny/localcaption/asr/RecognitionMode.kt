package com.johnny.localcaption.asr

import androidx.annotation.StringRes
import com.johnny.localcaption.R

enum class RecognitionMode(
    @StringRes val titleRes: Int,
    @StringRes val descriptionRes: Int,
    @StringRes val modelNameRes: Int,
    val modelDir: String,
    val numThreads: Int,
) {
    Quick(
        titleRes = R.string.mode_short_pause,
        descriptionRes = R.string.mode_short_pause_description,
        modelNameRes = R.string.model_name,
        modelDir = MANDARIN_MODEL_DIR,
        numThreads = 4,
    ),
    Accurate(
        titleRes = R.string.mode_long_pause,
        descriptionRes = R.string.mode_long_pause_description,
        modelNameRes = R.string.model_name,
        modelDir = MANDARIN_MODEL_DIR,
        numThreads = 4,
    ),
    English(
        titleRes = R.string.mode_english,
        descriptionRes = R.string.mode_english_description,
        modelNameRes = R.string.model_name_english,
        modelDir = ENGLISH_MODEL_DIR,
        numThreads = 4,
    );

    companion object {
        const val MANDARIN_MODEL_DIR = "sherpa-onnx-streaming-zipformer-zh-14M-2023-02-23"
        const val ENGLISH_MODEL_DIR = "sherpa-onnx-streaming-zipformer-en-20M-2023-02-17"

        fun fromName(name: String?): RecognitionMode {
            return entries.firstOrNull { it.name == name } ?: Quick
        }
    }
}
