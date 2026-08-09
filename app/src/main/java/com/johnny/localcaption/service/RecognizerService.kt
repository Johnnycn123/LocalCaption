package com.johnny.localcaption.service

import android.app.Service
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import androidx.core.app.ServiceCompat
import com.johnny.localcaption.LocalCaptionApp
import com.johnny.localcaption.R
import com.johnny.localcaption.asr.EndpointController
import com.johnny.localcaption.asr.FirstPassEngine
import com.johnny.localcaption.asr.RecognitionError
import com.johnny.localcaption.asr.RecognitionEvent
import com.johnny.localcaption.asr.RecognitionMode
import com.johnny.localcaption.asr.SecondPassCorrector
import com.johnny.localcaption.asr.SherpaRecognizer
import com.johnny.localcaption.audio.AudioRecorder
import com.johnny.localcaption.util.PermissionUtils
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.takeWhile
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class RecognizerService : Service() {
    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private lateinit var notification: RecognizerNotification
    private var recognitionJob: Job? = null

    @Volatile
    private var stopRequested = false

    override fun onCreate() {
        super.onCreate()
        notification = RecognizerNotification(this)
        notification.ensureChannel()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_START -> startRecognition(RecognitionMode.fromName(intent.getStringExtra(EXTRA_MODE)))
            ACTION_STOP -> requestStop()
            // A null intent is a system restart; never resume recording without the user.
            else -> if (recognitionJob == null) stopSelf()
        }
        return START_NOT_STICKY
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onTaskRemoved(rootIntent: Intent?) {
        requestStop()
        super.onTaskRemoved(rootIntent)
    }

    override fun onDestroy() {
        serviceScope.cancel()
        super.onDestroy()
    }

    private fun startRecognition(mode: RecognitionMode) {
        if (recognitionJob?.isActive == true) return
        if (!PermissionUtils.hasRecordAudio(this)) {
            RecognitionStateStore.fail(RecognitionError.MicrophonePermissionDenied)
            promoteToForeground(mode)
            shutDown()
            return
        }
        if (!promoteToForeground(mode)) {
            RecognitionStateStore.fail(RecognitionError.ForegroundServiceBlocked)
            shutDown()
            return
        }

        val session = CaptionSession(System.currentTimeMillis())
        stopRequested = false
        RecognitionStateStore.startListening(mode, session.startedAtMillis)

        val engine = FirstPassEngine(SherpaRecognizer(assets, mode))
        val corrector = SecondPassCorrector()
        val endpointController = EndpointController()
        val audio = AudioRecorder(this).chunks().takeWhile { !stopRequested }

        recognitionJob = serviceScope.launch {
            var failure: RecognitionError? = null
            try {
                engine.recognize(audio).collect { event ->
                    when (event) {
                        is RecognitionEvent.Partial -> {
                            session.updatePartial(event.update.partialText)
                            RecognitionStateStore.updatePartial(event.update.partialText.trim())
                        }

                        is RecognitionEvent.Final -> if (endpointController.shouldPersist(event.update)) {
                            val text = corrector.correct(event.update.finalText.orEmpty())
                            session.addFinal(text)
                            if (text.isNotBlank()) {
                                RecognitionStateStore.appendFinal(text, event.update.capturedAtMillis)
                            }
                        }

                        is RecognitionEvent.Error -> failure = event.error
                    }
                }
            } finally {
                withContext(NonCancellable) {
                    persist(session)
                    RecognitionStateStore.finish(failure)
                }
                recognitionJob = null
                shutDown()
            }
        }
    }

    private fun requestStop() {
        val job = recognitionJob
        if (job == null || !job.isActive) {
            shutDown()
            return
        }
        if (stopRequested) return
        stopRequested = true
        RecognitionStateStore.stopping()
        serviceScope.launch {
            delay(STOP_TIMEOUT_MILLIS)
            if (job.isActive) job.cancel()
        }
    }

    private fun promoteToForeground(mode: RecognitionMode): Boolean = try {
        ServiceCompat.startForeground(
            this,
            RecognizerNotification.NOTIFICATION_ID,
            notification.build(getString(R.string.notification_running, getString(mode.titleRes))),
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                ServiceInfo.FOREGROUND_SERVICE_TYPE_MICROPHONE
            } else {
                0
            },
        )
        true
    } catch (error: RuntimeException) {
        // SecurityException or ForegroundServiceStartNotAllowedException.
        false
    }

    private suspend fun persist(session: CaptionSession) {
        val text = session.transcript()
        if (text.isBlank()) return
        withContext(Dispatchers.IO) {
            (application as LocalCaptionApp).repository.saveTranscript(
                text = text,
                startTimeMillis = session.startedAtMillis,
                endTimeMillis = System.currentTimeMillis(),
            )
        }
    }

    private fun shutDown() {
        ServiceCompat.stopForeground(this, ServiceCompat.STOP_FOREGROUND_REMOVE)
        stopSelf()
    }

    companion object {
        const val ACTION_START = "com.johnny.localcaption.action.START_RECOGNITION"
        const val ACTION_STOP = "com.johnny.localcaption.action.STOP_RECOGNITION"
        const val EXTRA_MODE = "com.johnny.localcaption.extra.MODE"
        private const val STOP_TIMEOUT_MILLIS = 3_000L
    }
}
