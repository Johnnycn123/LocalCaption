package com.johnny.localcaption.ui.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.johnny.localcaption.asr.RecognitionMode
import com.johnny.localcaption.ui.CaptionFontScale
import com.johnny.localcaption.ui.component.FontScaleSelector

@Composable
fun SettingsScreen(
    fontScale: CaptionFontScale,
    selectedMode: RecognitionMode,
    recognitionRunning: Boolean,
    onFontScaleChange: (CaptionFontScale) -> Unit,
    onModeChange: (RecognitionMode) -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Text(
                "设置",
                style = MaterialTheme.typography.headlineSmall,
                modifier = Modifier.semantics { heading() },
            )
        }

        item {
            SettingsSection(title = "字幕字号") {
                FontScaleSelector(
                    selected = fontScale,
                    onSelected = onFontScaleChange,
                )
            }
        }

        item {
            SettingsSection(title = "识别模式") {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        if (recognitionRunning) "实时字幕运行中，停止后可切换模式。" else "选择普通话字幕的停顿分段方式。",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    RecognitionMode.entries.forEach { mode ->
                        RecognitionModeOption(
                            mode = mode,
                            selected = selectedMode == mode,
                            enabled = !recognitionRunning,
                            onClick = { onModeChange(mode) },
                        )
                    }
                }
            }
        }

        item {
            SettingsSection(title = "隐私") {
                Text(
                    "中文普通话在设备上离线识别，不上传或保存音频。",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun SettingsSection(
    title: String,
    content: @Composable () -> Unit,
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            content()
        }
    }
}
