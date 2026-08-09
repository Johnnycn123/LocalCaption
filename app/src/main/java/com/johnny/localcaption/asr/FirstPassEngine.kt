package com.johnny.localcaption.asr

import com.johnny.localcaption.audio.AudioChunk
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn

/**
 * Runs the recognizer on one coroutine for its whole life, so native decode and
 * release can never race each other.
 */
class FirstPassEngine(
    private val recognizer: StreamingRecognizer,
    private val dispatcher: CoroutineDispatcher = Dispatchers.Default,
) {
    fun recognize(chunks: Flow<AudioChunk>): Flow<RecognitionEvent> = flow {
        try {
            recognizer.initialize()
            chunks.collect { chunk ->
                val update = recognizer.accept(chunk)
                emit(RecognitionEvent.Partial(update))
                if (update.endpointReached && !update.finalText.isNullOrBlank()) {
                    emit(RecognitionEvent.Final(update))
                }
            }
            recognizer.finish()?.let { update ->
                if (!update.finalText.isNullOrBlank()) emit(RecognitionEvent.Final(update))
            }
        } finally {
            recognizer.release()
        }
    }.catch { error ->
        emit(RecognitionEvent.Error(error.toRecognitionError(), error))
    }.flowOn(dispatcher)
}
