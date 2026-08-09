package com.johnny.localcaption.audio

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.media.AudioFormat
import android.media.AudioRecord
import android.media.MediaRecorder
import android.os.Process
import androidx.core.content.ContextCompat
import com.johnny.localcaption.asr.RecognitionError
import com.johnny.localcaption.asr.RecognitionException
import com.johnny.localcaption.util.DispatchersProvider
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.buffer
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

class AudioRecorder(
    private val context: Context,
    private val dispatchers: DispatchersProvider = DispatchersProvider(),
    private val sampleRate: Int = SAMPLE_RATE,
) {
    @SuppressLint("MissingPermission")
    fun chunks(): Flow<AudioChunk> = callbackFlow {
        if (ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) !=
            PackageManager.PERMISSION_GRANTED
        ) {
            close(SecurityException("RECORD_AUDIO not granted"))
            return@callbackFlow
        }

        val minBufferSize = AudioRecord.getMinBufferSize(
            sampleRate,
            AudioFormat.CHANNEL_IN_MONO,
            AudioFormat.ENCODING_PCM_16BIT,
        )
        if (minBufferSize <= 0) {
            close(microphoneError("AudioRecord.getMinBufferSize returned $minBufferSize"))
            return@callbackFlow
        }

        val recorder = try {
            AudioRecord.Builder()
                .setAudioSource(MediaRecorder.AudioSource.MIC)
                .setAudioFormat(
                    AudioFormat.Builder()
                        .setSampleRate(sampleRate)
                        .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                        .setChannelMask(AudioFormat.CHANNEL_IN_MONO)
                        .build(),
                )
                .setBufferSizeInBytes(
                    maxOf(minBufferSize, READ_CHUNK_SAMPLES * BYTES_PER_SAMPLE) * BUFFER_SAFETY_FACTOR,
                )
                .build()
        } catch (error: Exception) {
            close(microphoneError("AudioRecord could not be created", error))
            return@callbackFlow
        }
        if (recorder.state != AudioRecord.STATE_INITIALIZED) {
            recorder.release()
            close(microphoneError("AudioRecord failed to initialize"))
            return@callbackFlow
        }

        val job = launch(dispatchers.audio) {
            try {
                Process.setThreadPriority(Process.THREAD_PRIORITY_AUDIO)
                recorder.startRecording()
                if (recorder.recordingState != AudioRecord.RECORDSTATE_RECORDING) {
                    throw microphoneError("Microphone is busy")
                }
                val shortBuffer = ShortArray(READ_CHUNK_SAMPLES)
                while (isActive) {
                    val read = recorder.read(shortBuffer, 0, shortBuffer.size)
                    if (read < 0) throw microphoneError("AudioRecord.read returned $read")
                    if (read == 0) continue
                    val samples = FloatArray(read) { shortBuffer[it] / SHORT_SCALE }
                    val chunk = AudioChunk(samples, sampleRate, System.currentTimeMillis())
                    if (trySend(chunk).isClosed) break
                }
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (error: Throwable) {
                close(error)
            } finally {
                // Plain calls: a suspending call here would be skipped after cancellation.
                runCatching { recorder.stop() }
                recorder.release()
            }
        }

        awaitClose { job.cancel() }
    }.buffer(capacity = MAX_QUEUED_CHUNKS, onBufferOverflow = BufferOverflow.DROP_OLDEST)

    private fun microphoneError(message: String, cause: Throwable? = null) =
        RecognitionException(RecognitionError.MicrophoneUnavailable, message, cause)

    companion object {
        const val SAMPLE_RATE = 16_000
        private const val BYTES_PER_SAMPLE = 2
        private const val BUFFER_SAFETY_FACTOR = 4
        private const val READ_CHUNK_SAMPLES = SAMPLE_RATE / 10
        private const val MAX_QUEUED_CHUNKS = 50
        private const val SHORT_SCALE = 32768.0f
    }
}
