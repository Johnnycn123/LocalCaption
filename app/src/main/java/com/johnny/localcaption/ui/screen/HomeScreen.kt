package com.johnny.localcaption.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.johnny.localcaption.ui.statusRes
import com.johnny.localcaption.ui.messageRes
import com.johnny.localcaption.asr.RecognitionError
import com.johnny.localcaption.R
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Icon
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.Icons
import androidx.annotation.StringRes
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.isTraversalGroup
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.semantics.traversalIndex
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.johnny.localcaption.asr.RecognitionMode
import com.johnny.localcaption.data.TranscriptEntity
import com.johnny.localcaption.service.RecognitionStatus
import com.johnny.localcaption.service.RecognitionUiState
import com.johnny.localcaption.ui.CaptionFontScale
import com.johnny.localcaption.ui.component.FontScaleSelector
import com.johnny.localcaption.ui.component.RecordingControls

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun HomeScreen(
    recognitionState: RecognitionUiState,
    transcripts: List<TranscriptEntity>,
    fontScale: CaptionFontScale,
    selectedMode: RecognitionMode,
    onStart: () -> Unit,
    onStop: () -> Unit,
    onModeChange: (RecognitionMode) -> Unit,
    onFontScaleChange: (CaptionFontScale) -> Unit,
    onFavorite: (Long, Boolean) -> Unit,
    onDelete: (Long) -> Unit,
    onOpenAppSettings: () -> Unit,
    onOpenLanguageSettings: (() -> Unit)?,
) {
    var selectedTab by rememberSaveable { mutableStateOf(MainTab.Caption) }
    var activeSheet by rememberSaveable { mutableStateOf<SettingsSheet?>(null) }

    activeSheet?.let { sheet ->
        ModalBottomSheet(onDismissRequest = { activeSheet = null }) {
            when (sheet) {
                SettingsSheet.Font -> FontSizeSheet(
                    selected = fontScale,
                    onSelected = {
                        onFontScaleChange(it)
                        activeSheet = null
                    },
                )

                SettingsSheet.Mode -> RecognitionModeSheet(
                    selectedMode = selectedMode,
                    recognitionRunning = recognitionState.isRunning,
                    onModeChange = {
                        onModeChange(it)
                        activeSheet = null
                    },
                )
            }
            Spacer(Modifier.height(24.dp).navigationBarsPadding())
        }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        contentWindowInsets = WindowInsets.safeDrawing,
        bottomBar = {
            BottomArea(
                selectedTab = selectedTab,
                isCaptionTab = selectedTab == MainTab.Caption,
                isRunning = recognitionState.isRunning,
                onStart = onStart,
                onStop = onStop,
                onTabSelected = { selectedTab = it },
            )
        },
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .consumeWindowInsets(innerPadding),
        ) {
            when (selectedTab) {
                MainTab.Caption -> CaptionPage(
                    recognitionState = recognitionState,
                    fontScale = fontScale,
                    selectedMode = selectedMode,
                    onModeClick = { activeSheet = SettingsSheet.Mode },
                    onFontClick = { activeSheet = SettingsSheet.Font },
                    onOpenAppSettings = onOpenAppSettings,
                )

                MainTab.History -> HistoryScreen(
                    transcripts = transcripts,
                    onFavorite = onFavorite,
                    onDelete = onDelete,
                )

                MainTab.Favorites -> FavoritesScreen(
                    transcripts = transcripts.filter { it.isFavorite },
                    onFavorite = onFavorite,
                    onDelete = onDelete,
                )

                MainTab.Settings -> SettingsScreen(
                    fontScale = fontScale,
                    selectedMode = selectedMode,
                    recognitionRunning = recognitionState.isRunning,
                    onFontScaleChange = onFontScaleChange,
                    onModeChange = onModeChange,
                    onOpenLanguageSettings = onOpenLanguageSettings,
                )
            }
        }
    }
}

@Composable
private fun CaptionPage(
    recognitionState: RecognitionUiState,
    fontScale: CaptionFontScale,
    selectedMode: RecognitionMode,
    onModeClick: () -> Unit,
    onFontClick: () -> Unit,
    onOpenAppSettings: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 12.dp)
            .semantics { isTraversalGroup = true },
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        CompactStatusHeader(
            state = recognitionState,
            selectedMode = selectedMode,
            fontScale = fontScale,
            onModeClick = onModeClick,
            onFontClick = onFontClick,
            onOpenAppSettings = onOpenAppSettings,
            modifier = Modifier.semantics { traversalIndex = 0f },
        )
        LiveCaptionPanel(
            state = recognitionState,
            fontScale = fontScale,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .semantics { traversalIndex = 1f },
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CompactStatusHeader(
    state: RecognitionUiState,
    selectedMode: RecognitionMode,
    fontScale: CaptionFontScale,
    onModeClick: () -> Unit,
    onFontClick: () -> Unit,
    onOpenAppSettings: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val status = rememberStatusPresentation(state)
    val modeTitle = stringResource(selectedMode.titleRes)
    val fontLabel = stringResource(fontScale.labelRes)
    val modeCd = stringResource(R.string.adjust_mode_cd)
    val modeState = stringResource(R.string.current_mode_state, modeTitle)
    val fontCd = stringResource(R.string.adjust_font_cd)
    val fontState = stringResource(R.string.current_font_state, fontLabel)
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top,
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    Text(stringResource(R.string.caption_title), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    Text(
                        stringResource(R.string.caption_subtitle),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(
                        "$modeTitle · ${stringResource(selectedMode.modelNameRes)}",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                StatusChip(status)
            }

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                AssistChip(
                    onClick = onModeClick,
                    label = { Text(modeTitle) },
                    modifier = Modifier.semantics {
                        contentDescription = modeCd
                        stateDescription = modeState
                    },
                )
                AssistChip(
                    onClick = onFontClick,
                    label = { Text(stringResource(R.string.font_chip, fontLabel)) },
                    modifier = Modifier.semantics {
                        contentDescription = fontCd
                        stateDescription = fontState
                    },
                )
            }

            state.error?.let { error ->
                Text(
                    text = stringResource(error.messageRes()),
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodyMedium,
                )
                if (error == RecognitionError.MicrophonePermissionDenied) {
                    OutlinedButton(onClick = onOpenAppSettings) { Text(stringResource(R.string.open_settings)) }
                }
            }
        }
    }
}

@Composable
private fun StatusChip(status: StatusPresentation) {
    val statusCd = stringResource(R.string.status_cd, status.label)
    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(999.dp),
        modifier = Modifier
            .heightIn(min = 36.dp)
            .semantics { contentDescription = statusCd },
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .background(status.color, CircleShape),
            )
            Text(status.label, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun LiveCaptionPanel(
    state: RecognitionUiState,
    fontScale: CaptionFontScale,
    modifier: Modifier = Modifier,
) {
    val scrollState = rememberScrollState()
    val finalText = state.finalText.trim()
    val partialText = state.partialText.trim()
    val hasText = finalText.isNotBlank() || partialText.isNotBlank()
    val lineHeight = (fontScale.bodySp * fontScale.lineHeightMultiplier).sp
    val partialSize = (fontScale.bodySp * 0.72f).coerceAtLeast(20f).sp
    val partialLineHeight = (fontScale.bodySp * 0.96f).coerceAtLeast(28f).sp
    val panelCd = stringResource(R.string.caption_panel_cd)

    LaunchedEffect(finalText, partialText, scrollState.maxValue) {
        scrollState.animateScrollTo(scrollState.maxValue)
    }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .semantics {
                contentDescription = panelCd
            },
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Text(stringResource(R.string.caption_panel_title), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)

            if (!hasText) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        stringResource(
                            if (state.isRunning) R.string.caption_empty_running else R.string.caption_empty_idle,
                        ),
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                    )
                }
            } else {
                SelectionContainer {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(scrollState),
                        verticalArrangement = Arrangement.spacedBy(18.dp),
                    ) {
                        if (finalText.isNotBlank()) {
                            Text(
                                text = finalText,
                                modifier = Modifier.semantics {
                                    liveRegion = LiveRegionMode.Polite
                                },
                                fontSize = fontScale.bodySp.sp,
                                lineHeight = lineHeight,
                                color = MaterialTheme.colorScheme.onSurface,
                                fontWeight = FontWeight.Medium,
                            )
                        }
                        if (partialText.isNotBlank()) {
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(
                                    text = stringResource(R.string.caption_partial_label),
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                                Text(
                                    text = partialText,
                                    fontSize = partialSize,
                                    lineHeight = partialLineHeight,
                                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.72f),
                                    fontWeight = FontWeight.Normal,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun BottomArea(
    selectedTab: MainTab,
    isCaptionTab: Boolean,
    isRunning: Boolean,
    onStart: () -> Unit,
    onStop: () -> Unit,
    onTabSelected: (MainTab) -> Unit,
) {
    Surface(shadowElevation = 6.dp) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding(),
        ) {
            if (isCaptionTab) {
                RecordingControls(
                    isRunning = isRunning,
                    onStart = onStart,
                    onStop = onStop,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                )
            }
            NavigationBar {
                MainTab.entries.forEach { tab ->
                    NavigationBarItem(
                        selected = selectedTab == tab,
                        onClick = { onTabSelected(tab) },
                        icon = { Icon(tab.icon, contentDescription = null) },
                        label = { Text(stringResource(tab.labelRes)) },
                    )
                }
            }
        }
    }
}

@Composable
private fun FontSizeSheet(
    selected: CaptionFontScale,
    onSelected: (CaptionFontScale) -> Unit,
) {
    Column(
        modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(stringResource(R.string.font_size), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        Text(stringResource(R.string.font_sheet_hint), color = MaterialTheme.colorScheme.onSurfaceVariant)
        FontScaleSelector(selected = selected, onSelected = onSelected)
    }
}

@Composable
private fun RecognitionModeSheet(
    selectedMode: RecognitionMode,
    recognitionRunning: Boolean,
    onModeChange: (RecognitionMode) -> Unit,
) {
    Column(
        modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(stringResource(R.string.recognition_mode), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        Text(
            stringResource(if (recognitionRunning) R.string.mode_locked_hint else R.string.mode_hint),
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

@Composable
internal fun RecognitionModeOption(
    mode: RecognitionMode,
    selected: Boolean,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val title = stringResource(mode.titleRes)
    val description = stringResource(mode.descriptionRes)
    val selectedState = stringResource(if (selected) R.string.state_selected else R.string.state_not_selected)
    Surface(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier
            .fillMaxWidth()
            .semantics {
                contentDescription = "$title, $description"
                stateDescription = selectedState
            },
        shape = RoundedCornerShape(20.dp),
        color = if (selected) {
            MaterialTheme.colorScheme.primaryContainer
        } else {
            MaterialTheme.colorScheme.surfaceVariant
        },
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Text(
                    description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Text(stringResource(if (selected) R.string.option_selected else R.string.option_select), fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun rememberStatusPresentation(state: RecognitionUiState): StatusPresentation {
    val label = stringResource(state.statusRes())
    val color = when (state.status) {
        RecognitionStatus.Listening,
        RecognitionStatus.Recognizing -> MaterialTheme.colorScheme.primary
        RecognitionStatus.Error -> MaterialTheme.colorScheme.error
        RecognitionStatus.Stopping -> MaterialTheme.colorScheme.outline
        RecognitionStatus.Idle -> if (state.startedAtMillis == null) {
            MaterialTheme.colorScheme.outline
        } else {
            MaterialTheme.colorScheme.primary
        }
    }
    return StatusPresentation(label, color)
}

private data class StatusPresentation(
    val label: String,
    val color: Color,
)

private enum class MainTab(
    @StringRes val labelRes: Int,
    val icon: ImageVector,
) {
    Caption(R.string.tab_caption, Icons.Filled.Home),
    History(R.string.tab_history, Icons.AutoMirrored.Filled.List),
    Favorites(R.string.tab_favorites, Icons.Filled.Star),
    Settings(R.string.tab_settings, Icons.Filled.Settings),
}

private enum class SettingsSheet {
    Font,
    Mode,
}
