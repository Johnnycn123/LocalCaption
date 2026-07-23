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
import com.johnny.localcaption.util.DispatchersProvider
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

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
            close(SecurityException("麦克风权限未授权"))
            return@callbackFlow
        }

        val minBufferSize = AudioRecord.getMinBufferSize(
            sampleRate,
            AudioFormat.CHANNEL_IN_MONO,
            AudioFormat.ENCODING_PCM_16BIT,
        )
        if (minBufferSize <= 0) {
            close(IllegalStateException("AudioRecord 缓冲区初始化失败: $minBufferSize"))
            return@callbackFlow
        }

        val bufferSize = maxOf(
            minBufferSize * BUFFER_SAFETY_FACTOR,
            READ_CHUNK_SAMPLES * BYTES_PER_SAMPLE * BUFFER_SAFETY_FACTOR,
        )
        val recorder = AudioRecord.Builder()
            .setAudioSource(MediaRecorder.AudioSource.MIC)
            .setAudioFormat(
                AudioFormat.Builder()
                    .setSampleRate(sampleRate)
                    .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                    .setChannelMask(AudioFormat.CHANNEL_IN_MONO)
                    .build(),
            )
            .setBufferSizeInBytes(bufferSize)
            .build()

        val job = launch(dispatchers.audio) {
            try {
                Process.setThreadPriority(Process.THREAD_PRIORITY_AUDIO)
                val shortBuffer = ShortArray(READ_CHUNK_SAMPLES)
                recorder.startRecording()

                while (isActive) {
                    val read = recorder.read(shortBuffer, 0, shortBuffer.size)
                    if (read > 0) {
                        val samples = FloatArray(read)
                        for (i in 0 until read) {
                            samples[i] = shortBuffer[i] / SHORT_SCALE
                        }
                        val sendResult = trySend(
                            AudioChunk(
                                samples = samples,
                                sampleRate = sampleRate,
                                capturedAtMillis = System.currentTimeMillis(),
                            ),
                        )
                        if (sendResult.isFailure) break
                    }
                }
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (error: Throwable) {
                close(error)
            } finally {
                withContext(dispatchers.io) {
                    runCatching { recorder.stop() }
                    recorder.release()
                }
            }
        }

        awaitClose {
            job.cancel()
        }
    }

    companion object {
        const val SAMPLE_RATE = 16_000
        private const val BYTES_PER_SAMPLE = 2
        private const val BUFFER_SAFETY_FACTOR = 4
        private const val READ_CHUNK_SAMPLES = SAMPLE_RATE / 50
        private const val SHORT_SCALE = 32768.0f
    }
}
