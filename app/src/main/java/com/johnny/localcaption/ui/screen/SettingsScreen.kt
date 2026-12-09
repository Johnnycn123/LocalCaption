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
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.johnny.localcaption.R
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
    onOpenLanguageSettings: (() -> Unit)?,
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
                stringResource(R.string.settings),
                style = MaterialTheme.typography.headlineSmall,
                modifier = Modifier.semantics { heading() },
            )
        }

        item {
            SettingsSection(title = stringResource(R.string.font_size)) {
                FontScaleSelector(selected = fontScale, onSelected = onFontScaleChange)
            }
        }

        item {
            SettingsSection(title = stringResource(R.string.recognition_mode)) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        stringResource(if (recognitionRunning) R.string.mode_locked_hint else R.string.mode_hint),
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
            SettingsSection(title = stringResource(R.string.language)) {
                Text(
                    stringResource(R.string.language_body),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                onOpenLanguageSettings?.let {
                    OutlinedButton(onClick = it) { Text(stringResource(R.string.open_language_settings)) }
                }
            }
        }

        item {
            SettingsSection(title = stringResource(R.string.privacy)) {
                Text(
                    stringResource(R.string.privacy_body),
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
