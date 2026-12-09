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
import androidx.compose.ui.res.stringResource
import com.johnny.localcaption.R
import com.johnny.localcaption.ui.CaptionFontScale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FontScaleSelector(
    selected: CaptionFontScale,
    onSelected: (CaptionFontScale) -> Unit,
    modifier: Modifier = Modifier,
) {
    val description = stringResource(R.string.adjust_font_cd)
    val state = stringResource(R.string.current_font_state, stringResource(selected.labelRes))
    SingleChoiceSegmentedButtonRow(
        modifier = modifier
            .fillMaxWidth()
            .semantics {
                contentDescription = description
                stateDescription = state
            },
    ) {
        CaptionFontScale.entries.forEachIndexed { index, scale ->
            val label = stringResource(scale.labelRes)
            val optionDescription = stringResource(R.string.font_option_cd, label)
            SegmentedButton(
                selected = selected == scale,
                onClick = { onSelected(scale) },
                shape = SegmentedButtonDefaults.itemShape(
                    index = index,
                    count = CaptionFontScale.entries.size,
                ),
                label = { Text(label) },
                modifier = Modifier.semantics {
                    contentDescription = optionDescription
                },
            )
        }
    }
}
