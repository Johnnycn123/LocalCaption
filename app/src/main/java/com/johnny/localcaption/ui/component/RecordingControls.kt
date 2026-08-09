package com.johnny.localcaption.ui.component

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.johnny.localcaption.R
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun RecordingControls(
    isRunning: Boolean,
    onStart: () -> Unit,
    onStop: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val label = stringResource(if (isRunning) R.string.stop_transcription else R.string.start_transcription)
    val state = stringResource(if (isRunning) R.string.recording_state_running else R.string.recording_state_idle)
    Button(
        onClick = if (isRunning) onStop else onStart,
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 60.dp)
            .semantics {
                contentDescription = label
                stateDescription = state
            },
    ) {
        Text(label, fontSize = 20.sp, fontWeight = FontWeight.Bold)
    }
}
