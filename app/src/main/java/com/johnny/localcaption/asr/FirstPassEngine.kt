package com.johnny.localcaption.asr

import com.johnny.localcaption.audio.AudioChunk
import com.johnny.localcaption.util.DispatchersProvider
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn

class FirstPassEngine(
    private val recognizer: SherpaRecognizer,
    private val dispatchers: DispatchersProvider = DispatchersProvider(),
) {
    fun recognize(chunks: Flow<AudioChunk>): Flow<RecognitionEvent> = flow {
        recognizer.initialize()
        chunks.collect { chunk ->
            val update = recognizer.accept(chunk)
            emit(RecognitionEvent.Partial(update))
            if (update.endpointReached && !update.finalText.isNullOrBlank()) {
                emit(RecognitionEvent.Final(update))
            }
        }

        recognizer.finish()?.let { update ->
            if (!update.finalText.isNullOrBlank()) {
                emit(RecognitionEvent.Final(update))
            }
        }
    }.catch { error ->
        emit(RecognitionEvent.Error(error.message ?: "识别流程异常", error))
    }.flowOn(dispatchers.default)
}
