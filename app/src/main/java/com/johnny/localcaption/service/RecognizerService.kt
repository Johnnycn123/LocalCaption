package com.johnny.localcaption.service

import android.app.Service
import android.content.Intent
import android.os.IBinder
import com.johnny.localcaption.LocalCaptionApp
import com.johnny.localcaption.R
import com.johnny.localcaption.asr.EndpointController
import com.johnny.localcaption.asr.FirstPassEngine
import com.johnny.localcaption.asr.RecognitionMode
import com.johnny.localcaption.asr.RecognitionEvent
import com.johnny.localcaption.asr.SecondPassCorrector
import com.johnny.localcaption.asr.SherpaRecognizer
import com.johnny.localcaption.audio.AudioRecorder
import com.johnny.localcaption.util.DispatchersProvider
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking

class RecognizerService : Service() {
    private val dispatchers = DispatchersProvider()
    private val serviceScope = CoroutineScope(SupervisorJob() + dispatchers.default)
    private lateinit var notification: RecognizerNotification

    private var recognitionJob: kotlinx.coroutines.Job? = null
    private var activeRecognizer: SherpaRecognizer? = null
    private var isStopping = false
    private var sessionStartedAtMillis: Long = 0L
    private var sessionPersisted = false
    private var latestPartialText: String = ""
    private val sessionSegments = mutableListOf<String>()

    override fun onCreate() {
        super.onCreate()
        notification = RecognizerNotification(this)
        notification.ensureChannel()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_STOP -> stopRecognition()
            ACTION_START, null -> startRecognition(intent)
        }
        return START_STICKY
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onDestroy() {
        stopRecognition()
        serviceScope.cancel()
        super.onDestroy()
    }

    override fun onTaskRemoved(rootIntent: Intent?) {
        stopRecognition()
        super.onTaskRemoved(rootIntent)
    }

    private fun startRecognition(intent: Intent?) {
        if (recognitionJob?.isActive == true) return

        val mode = RecognitionMode.fromName(intent?.getStringExtra(EXTRA_MODE))
        sessionStartedAtMillis = System.currentTimeMillis()
        sessionPersisted = false
        latestPartialText = ""
        sessionSegments.clear()
        isStopping = false

        RecognitionStateStore.startListening(mode)
        startForeground(
            RecognizerNotification.NOTIFICATION_ID,
            notification.build("${getString(R.string.notification_running)}：${mode.title}"),
        )

        val recorder = AudioRecorder(this, dispatchers)
        val recognizer = SherpaRecognizer(assets, mode)
        activeRecognizer = recognizer
        val engine = FirstPassEngine(recognizer, dispatchers)
        val secondPassCorrector = SecondPassCorrector()
        val endpointController = EndpointController()

        recognitionJob = serviceScope.launch {
            engine.recognize(recorder.chunks()).collect { event ->
                when (event) {
                    is RecognitionEvent.Partial -> {
                        latestPartialText = event.update.partialText.trim()
                        RecognitionStateStore.updatePartial(event.update.partialText)
                    }

                    is RecognitionEvent.Final -> {
                        if (endpointController.shouldPersist(event.update)) {
                            val corrected = secondPassCorrector.correct(event.update.finalText.orEmpty())
                            val endedAt = event.update.capturedAtMillis
                            if (corrected.isNotBlank()) {
                                sessionSegments += corrected
                            }
                            latestPartialText = ""
                            RecognitionStateStore.appendFinal(corrected, endedAt)
                        }
                    }

                    is RecognitionEvent.Error -> {
                        persistSession(System.currentTimeMillis())
                        RecognitionStateStore.error(event.message)
                        stopSelf()
                    }
                }
            }
        }
    }

    private fun stopRecognition() {
        if (isStopping) return
        isStopping = true

        val endedAtMillis = System.currentTimeMillis()
        recognitionJob?.cancel()
        persistSession(endedAtMillis)
        RecognitionStateStore.stop()
        recognitionJob = null
        activeRecognizer?.release()
        activeRecognizer = null
        stopForeground(STOP_FOREGROUND_REMOVE)
        stopSelf()
    }

    private fun persistSession(endedAtMillis: Long) {
        if (sessionPersisted || sessionStartedAtMillis == 0L) return

        val sessionText = buildString {
            sessionSegments.forEach { segment ->
                if (segment.isNotBlank()) appendLine(segment.trim())
            }
            val tail = latestPartialText.trim()
            if (tail.isNotBlank() && sessionSegments.lastOrNull()?.trim() != tail) {
                appendLine(tail)
            }
        }.trim()

        if (sessionText.isBlank()) {
            sessionPersisted = true
            return
        }

        runBlocking(dispatchers.io) {
            (application as LocalCaptionApp).repository.saveTranscript(
                text = sessionText,
                startTimeMillis = sessionStartedAtMillis,
                endTimeMillis = endedAtMillis,
            )
        }
        sessionPersisted = true
    }

    companion object {
        const val ACTION_START = "com.johnny.localcaption.action.START_RECOGNITION"
        const val ACTION_STOP = "com.johnny.localcaption.action.STOP_RECOGNITION"
        const val EXTRA_MODE = "com.johnny.localcaption.extra.MODE"
    }
}
