package com.johnny.localcaption.ui.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.johnny.localcaption.service.RecognitionStatus
import com.johnny.localcaption.service.RecognitionUiState

@Composable
fun StatusBanner(
    state: RecognitionUiState,
    modifier: Modifier = Modifier,
) {
    val statusText = when (state.status) {
        RecognitionStatus.Idle -> if (state.startedAtMillis == null) "未开始" else "已停止"
        RecognitionStatus.Listening -> "正在听"
        RecognitionStatus.Recognizing -> "正在识别"
        RecognitionStatus.Stopping -> "已停止"
        RecognitionStatus.Error -> "权限未开启"
    }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .semantics { contentDescription = "普通话实时字幕，当前状态：$statusText" },
        color = MaterialTheme.colorScheme.surfaceVariant,
        shape = MaterialTheme.shapes.large,
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text("普通话实时字幕", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Text(statusText, style = MaterialTheme.typography.bodyMedium)
        }
    }
}
