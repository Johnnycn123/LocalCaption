package com.johnny.localcaption.ui.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.dp
import com.johnny.localcaption.asr.RecognitionMode

@Composable
fun RecognitionModeSelector(
    selectedMode: RecognitionMode,
    enabled: Boolean,
    onModeChange: (RecognitionMode) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        RecognitionMode.entries.forEach { mode ->
            AssistChip(
                onClick = { if (enabled) onModeChange(mode) },
                label = { Text(mode.title) },
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .semantics {
                        contentDescription = "选择${mode.title}"
                        stateDescription = if (selectedMode == mode) "已选择" else "未选择"
                    },
            )
        }
    }
}
