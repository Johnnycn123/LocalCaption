package com.k2fsa.sherpa.onnx

import android.content.res.AssetManager

data class FeatureConfig(
    var sampleRate: Int = 16000,
    var featureDim: Int = 80,
    var dither: Float = 0.0f,
)

data class EndpointRule(
    var mustContainNonSilence: Boolean,
    var minTrailingSilence: Float,
    var minUtteranceLength: Float,
)

data class EndpointConfig(
    var rule1: EndpointRule = EndpointRule(false, 2.4f, 0.0f),
    var rule2: EndpointRule = EndpointRule(true, 1.4f, 0.0f),
    var rule3: EndpointRule = EndpointRule(false, 0.0f, 20.0f),
)

data class OnlineZipformer2CtcModelConfig(
    var model: String = "",
)

data class OnlineTransducerModelConfig(
    var encoder: String = "",
    var decoder: String = "",
    var joiner: String = "",
)

data class OnlineModelConfig(
    var transducer: OnlineTransducerModelConfig = OnlineTransducerModelConfig(),
    var zipformer2Ctc: OnlineZipformer2CtcModelConfig = OnlineZipformer2CtcModelConfig(),
    var tokens: String = "",
    var numThreads: Int = 2,
    var provider: String = "cpu",
)

data class OnlineRecognizerConfig(
    var featConfig: FeatureConfig = FeatureConfig(),
    var modelConfig: OnlineModelConfig = OnlineModelConfig(),
    var endpointConfig: EndpointConfig = EndpointConfig(),
    var enableEndpoint: Boolean = true,
    var decodingMethod: String = "greedy_search",
)

data class OnlineRecognizerResult(
    val text: String,
    val tokens: Array<String>,
    val timestamps: FloatArray,
    val ysProbs: FloatArray = FloatArray(0),
)

class OnlineStream {
    fun acceptWaveform(samples: FloatArray, sampleRate: Int): Unit = missingRuntime()
    fun inputFinished(): Unit = missingRuntime()
    fun release() = Unit
}

class OnlineRecognizer(
    assetManager: AssetManager? = null,
    val config: OnlineRecognizerConfig,
) {
    init {
        missingRuntime()
    }

    fun release() = Unit
    fun createStream(hotwords: String = ""): OnlineStream = missingRuntime()
    fun reset(stream: OnlineStream): Unit = missingRuntime()
    fun decode(stream: OnlineStream): Unit = missingRuntime()
    fun isEndpoint(stream: OnlineStream): Boolean = missingRuntime()
    fun isReady(stream: OnlineStream): Boolean = missingRuntime()
    fun getResult(stream: OnlineStream): OnlineRecognizerResult = missingRuntime()
}

private fun missingRuntime(): Nothing {
    throw IllegalStateException(
        "Missing sherpa-onnx runtime AAR. Run tools/setup-runtime-assets.ps1 and rebuild.",
    )
}
