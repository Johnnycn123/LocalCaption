package com.johnny.localcaption.asr

import android.content.res.AssetManager
import com.johnny.localcaption.audio.AudioChunk
import com.johnny.localcaption.audio.AudioRecorder
import com.k2fsa.sherpa.onnx.OnlineRecognizer
import com.k2fsa.sherpa.onnx.OnlineStream

class SherpaRecognizer(
    private val assetManager: AssetManager,
    private val mode: RecognitionMode,
    private val modelManager: ModelManager = ModelManager(assetManager),
) : StreamingRecognizer {
    private var recognizer: OnlineRecognizer? = null
    private var stream: OnlineStream? = null

    override fun initialize() {
        val missingAssets = modelManager.missingAssets(mode)
        if (missingAssets.isNotEmpty()) {
            throw RecognitionException(
                RecognitionError.ModelFilesMissing,
                "Missing model files: ${missingAssets.joinToString()}",
            )
        }

        try {
            recognizer = OnlineRecognizer(
                assetManager = assetManager,
                config = modelManager.config(mode),
            )
            stream = recognizer?.createStream()
        } catch (error: UnsatisfiedLinkError) {
            throw RecognitionException(
                RecognitionError.NativeRuntimeMissing,
                "sherpa-onnx native library is missing; run tools/setup-runtime-assets.ps1",
                error,
            )
        }
    }

    override fun accept(chunk: AudioChunk): RecognitionUpdate {
        val activeRecognizer = recognizer ?: error("识别器尚未初始化")
        val activeStream = stream ?: error("识别流尚未初始化")

        activeStream.acceptWaveform(chunk.samples, chunk.sampleRate)
        while (activeRecognizer.isReady(activeStream)) {
            activeRecognizer.decode(activeStream)
        }

        val result = activeRecognizer.getResult(activeStream)
        val endpointReached = activeRecognizer.isEndpoint(activeStream)
        val tokens = result.tokens.zip(result.timestamps.asIterable()).map { (token, timestamp) ->
            TokenTimestamp(token = token, timestampSeconds = timestamp)
        }

        val finalText = if (endpointReached) result.text else null
        if (endpointReached) {
            activeRecognizer.reset(activeStream)
        }

        return RecognitionUpdate(
            partialText = result.text,
            finalText = finalText,
            tokens = tokens,
            endpointReached = endpointReached,
            capturedAtMillis = chunk.capturedAtMillis,
        )
    }

    override fun finish(): RecognitionUpdate? {
        val activeRecognizer = recognizer ?: return null
        val activeStream = stream ?: return null
        // Tail padding flushes the streaming encoder's look-ahead before input ends.
        activeStream.acceptWaveform(FloatArray(TAIL_PADDING_SAMPLES), AudioRecorder.SAMPLE_RATE)
        activeStream.inputFinished()
        while (activeRecognizer.isReady(activeStream)) {
            activeRecognizer.decode(activeStream)
        }
        val result = activeRecognizer.getResult(activeStream)
        return RecognitionUpdate(
            partialText = result.text,
            finalText = result.text.takeIf { it.isNotBlank() },
            tokens = result.tokens.zip(result.timestamps.asIterable()).map { (token, timestamp) ->
                TokenTimestamp(token = token, timestampSeconds = timestamp)
            },
            endpointReached = true,
        )
    }

    override fun release() {
        stream?.release()
        stream = null
        recognizer?.release()
        recognizer = null
    }

    private companion object {
        const val TAIL_PADDING_SAMPLES = AudioRecorder.SAMPLE_RATE / 2
    }
}
