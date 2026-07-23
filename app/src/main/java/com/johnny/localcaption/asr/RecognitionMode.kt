package com.johnny.localcaption.asr

enum class RecognitionMode(
    val title: String,
    val description: String,
    val modelName: String,
    val modelDir: String,
    val numThreads: Int,
) {
    Quick(
        title = "快速模式",
        description = "出字更快，适合日常对话",
        modelName = "Zipformer Small CTC 25MB",
        modelDir = "sherpa-onnx-streaming-zipformer-small-ctc-zh-int8-2025-04-01",
        numThreads = 4,
    ),
    Accurate(
        title = "精准模式",
        description = "识别更稳，适合重要内容",
        modelName = "Zipformer CTC 155MB",
        modelDir = "sherpa-onnx-streaming-zipformer-ctc-zh-int8-2025-06-30",
        numThreads = 3,
    );

    companion object {
        fun fromName(name: String?): RecognitionMode {
            return entries.firstOrNull { it.name == name } ?: Quick
        }
    }
}
