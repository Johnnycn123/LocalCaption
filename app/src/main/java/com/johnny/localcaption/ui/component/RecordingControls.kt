package com.johnny.localcaption.ui.component

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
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
    val label = if (isRunning) "停止实时字幕" else "开始实时字幕"
    Button(
        onClick = if (isRunning) onStop else onStart,
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 60.dp)
            .semantics {
                contentDescription = label
                stateDescription = if (isRunning) "正在将普通话语音转为字幕" else "普通话识别尚未开始"
            },
    ) {
        Text(label, fontSize = 20.sp, fontWeight = FontWeight.Bold)
    }
}
