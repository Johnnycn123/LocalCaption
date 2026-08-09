package com.johnny.localcaption

import android.Manifest
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalView
import com.johnny.localcaption.ui.MainViewModel
import com.johnny.localcaption.ui.screen.HomeScreen
import com.johnny.localcaption.ui.theme.LocalCaptionTheme
import com.johnny.localcaption.util.PermissionUtils

class MainActivity : ComponentActivity() {
    private val viewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        setContent {
            val recognitionState by viewModel.recognitionState.collectAsState()
            val transcripts by viewModel.transcripts.collectAsState()
            val fontScale by viewModel.fontScale.collectAsState()
            val selectedMode by viewModel.selectedMode.collectAsState()

            // Keep the screen on while captions are running so the reader never loses them.
            val view = LocalView.current
            DisposableEffect(recognitionState.isRunning) {
                view.keepScreenOn = recognitionState.isRunning
                onDispose { view.keepScreenOn = false }
            }

            val permissionLauncher = rememberLauncherForActivityResult(
                contract = ActivityResultContracts.RequestMultiplePermissions(),
            ) { result ->
                if (result[Manifest.permission.RECORD_AUDIO] == true) {
                    viewModel.startRecognition()
                } else {
                    viewModel.reportPermissionDenied()
                }
            }

            LocalCaptionTheme {
                HomeScreen(
                    recognitionState = recognitionState,
                    transcripts = transcripts,
                    fontScale = fontScale,
                    selectedMode = selectedMode,
                    onStart = {
                        if (PermissionUtils.hasRecordAudio(this)) {
                            viewModel.startRecognition()
                        } else {
                            permissionLauncher.launch(PermissionUtils.runtimePermissions())
                        }
                    },
                    onStop = viewModel::stopRecognition,
                    onModeChange = viewModel::setRecognitionMode,
                    onFontScaleChange = viewModel::setFontScale,
                    onFavorite = viewModel::setFavorite,
                    onDelete = viewModel::deleteTranscript,
                    onOpenAppSettings = { openSettings(Settings.ACTION_APPLICATION_DETAILS_SETTINGS) },
                    onOpenLanguageSettings = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        { openSettings(Settings.ACTION_APP_LOCALE_SETTINGS) }
                    } else {
                        null
                    },
                )
            }
        }
    }

    private fun openSettings(action: String) {
        runCatching {
            startActivity(Intent(action, Uri.fromParts("package", packageName, null)))
        }
    }
}
