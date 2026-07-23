package com.johnny.localcaption.ui.component

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import com.johnny.localcaption.ui.CaptionFontScale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FontScaleSelector(
    selected: CaptionFontScale,
    onSelected: (CaptionFontScale) -> Unit,
    modifier: Modifier = Modifier,
) {
    SingleChoiceSegmentedButtonRow(
        modifier = modifier
            .fillMaxWidth()
            .semantics {
                contentDescription = "调整字幕字号"
                stateDescription = "当前字号：${selected.label}"
            },
    ) {
        CaptionFontScale.entries.forEachIndexed { index, scale ->
            SegmentedButton(
                selected = selected == scale,
                onClick = { onSelected(scale) },
                shape = SegmentedButtonDefaults.itemShape(
                    index = index,
                    count = CaptionFontScale.entries.size,
                ),
                label = { Text(scale.label) },
                modifier = Modifier.semantics {
                    contentDescription = "选择${scale.label}字号"
                },
            )
        }
    }
}
