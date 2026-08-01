package com.johnny.localcaption.asr

enum class RecognitionMode(
    val title: String,
    val description: String,
    val modelName: String,
    val modelDir: String,
    val numThreads: Int,
) {
    Quick(
        title = "短停顿模式",
        description = "较短停顿后分段，适合节奏较快的对话",
        modelName = "中文普通话 Zipformer 14M（INT8）",
        modelDir = "sherpa-onnx-streaming-zipformer-zh-14M-2023-02-23",
        numThreads = 4,
    ),
    Accurate(
        title = "长停顿模式",
        description = "等待更长停顿后分段，减少短暂停顿造成的断句",
        modelName = "中文普通话 Zipformer 14M（INT8）",
        modelDir = "sherpa-onnx-streaming-zipformer-zh-14M-2023-02-23",
        numThreads = 4,
    );

    companion object {
        fun fromName(name: String?): RecognitionMode {
            return entries.firstOrNull { it.name == name } ?: Quick
        }
    }
}
