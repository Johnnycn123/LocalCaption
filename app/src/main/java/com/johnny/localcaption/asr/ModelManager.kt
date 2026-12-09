package com.johnny.localcaption.asr

import android.content.res.AssetManager
import com.johnny.localcaption.audio.AudioRecorder
import com.k2fsa.sherpa.onnx.EndpointConfig
import com.k2fsa.sherpa.onnx.EndpointRule
import com.k2fsa.sherpa.onnx.FeatureConfig
import com.k2fsa.sherpa.onnx.OnlineModelConfig
import com.k2fsa.sherpa.onnx.OnlineRecognizerConfig
import com.k2fsa.sherpa.onnx.OnlineTransducerModelConfig

class ModelManager(
    private val assetManager: AssetManager,
) {
    fun config(mode: RecognitionMode): OnlineRecognizerConfig {
        val endpointConfig = when (mode) {
            RecognitionMode.Quick, RecognitionMode.English -> EndpointConfig(
                rule1 = EndpointRule(false, 1.6f, 0.0f),
                rule2 = EndpointRule(true, 0.65f, 0.0f),
                rule3 = EndpointRule(false, 0.0f, 12.0f),
            )

            RecognitionMode.Accurate -> EndpointConfig(
                rule1 = EndpointRule(false, 2.2f, 0.0f),
                rule2 = EndpointRule(true, 1.0f, 0.0f),
                rule3 = EndpointRule(false, 0.0f, 18.0f),
            )
        }
        return OnlineRecognizerConfig(
            featConfig = FeatureConfig(
                sampleRate = AudioRecorder.SAMPLE_RATE,
                featureDim = 80,
                dither = 0.0f,
            ),
            modelConfig = OnlineModelConfig(
                transducer = OnlineTransducerModelConfig(
                    encoder = "${mode.modelDir}/encoder-epoch-99-avg-1.int8.onnx",
                    decoder = "${mode.modelDir}/decoder-epoch-99-avg-1.int8.onnx",
                    joiner = "${mode.modelDir}/joiner-epoch-99-avg-1.int8.onnx",
                ),
                tokens = "${mode.modelDir}/tokens.txt",
                numThreads = mode.numThreads,
                provider = "cpu",
            ),
            endpointConfig = endpointConfig,
            enableEndpoint = true,
            decodingMethod = "greedy_search",
        )
    }

    fun missingAssets(mode: RecognitionMode): List<String> {
        return requiredAssets(mode).filterNot { assetPath ->
            runCatching { assetManager.open(assetPath).close() }.isSuccess
        }
    }

    companion object {
        fun requiredAssets(mode: RecognitionMode) = listOf(
            "${mode.modelDir}/encoder-epoch-99-avg-1.int8.onnx",
            "${mode.modelDir}/decoder-epoch-99-avg-1.int8.onnx",
            "${mode.modelDir}/joiner-epoch-99-avg-1.int8.onnx",
            "${mode.modelDir}/tokens.txt",
        )
    }
}
