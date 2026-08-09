package com.johnny.localcaption.ui.component

import android.content.Intent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.johnny.localcaption.R
import com.johnny.localcaption.data.TranscriptEntity
import com.johnny.localcaption.util.TimeUtils

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TranscriptCard(
    transcript: TranscriptEntity,
    onFavorite: (Long, Boolean) -> Unit,
    onDelete: (Long) -> Unit,
    modifier: Modifier = Modifier,
) {
    var showDeleteDialog by rememberSaveable { mutableStateOf(false) }
    var expanded by rememberSaveable(transcript.id) { mutableStateOf(false) }
    val clipboard = LocalClipboardManager.current
    val context = LocalContext.current
    val summary = transcript.summary?.ifBlank { null } ?: transcript.text.take(120)
    val hasMore = transcript.text.trim() != summary.trim()
    val timeText = TimeUtils.dateTime(transcript.createdAtMillis)
    val durationText = stringResource(
        R.string.duration_seconds,
        TimeUtils.durationSeconds(transcript.startTimeMillis, transcript.endTimeMillis),
    )
    val favoriteText = stringResource(if (transcript.isFavorite) R.string.favorited else R.string.not_favorited)
    val accessibilityText = stringResource(R.string.transcript_cd, timeText, favoriteText, summary)
    val shareTitle = stringResource(R.string.share_chooser)
    val copyCd = stringResource(R.string.copy_cd)
    val shareCd = stringResource(R.string.share_cd)
    val favoriteCd = stringResource(if (transcript.isFavorite) R.string.unfavorite_cd else R.string.favorite_cd)
    val deleteCd = stringResource(R.string.delete_cd)

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text(stringResource(R.string.delete_title)) },
            text = { Text(stringResource(R.string.delete_message)) },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDeleteDialog = false
                        onDelete(transcript.id)
                    },
                ) { Text(stringResource(R.string.delete)) }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) { Text(stringResource(R.string.cancel)) }
            },
        )
    }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .semantics(mergeDescendants = true) { contentDescription = accessibilityText },
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(
                text = if (expanded) transcript.text else summary,
                style = MaterialTheme.typography.titleMedium,
                maxLines = if (expanded) Int.MAX_VALUE else 4,
                overflow = TextOverflow.Ellipsis,
                fontWeight = FontWeight.SemiBold,
            )
            Text(
                text = "$timeText · $durationText",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                if (hasMore) {
                    TextButton(
                        onClick = { expanded = !expanded },
                        modifier = Modifier.heightIn(min = 48.dp),
                    ) { Text(stringResource(if (expanded) R.string.show_less else R.string.show_full)) }
                }
                TextButton(
                    onClick = { clipboard.setText(AnnotatedString(transcript.text)) },
                    modifier = Modifier.heightIn(min = 48.dp).semantics { contentDescription = copyCd },
                ) { Text(stringResource(R.string.copy)) }
                TextButton(
                    onClick = {
                        val send = Intent(Intent.ACTION_SEND)
                            .setType("text/plain")
                            .putExtra(Intent.EXTRA_TEXT, transcript.text)
                        context.startActivity(Intent.createChooser(send, shareTitle))
                    },
                    modifier = Modifier.heightIn(min = 48.dp).semantics { contentDescription = shareCd },
                ) { Text(stringResource(R.string.share)) }
                TextButton(
                    onClick = { onFavorite(transcript.id, !transcript.isFavorite) },
                    modifier = Modifier.heightIn(min = 48.dp).semantics { contentDescription = favoriteCd },
                ) { Text(stringResource(if (transcript.isFavorite) R.string.unfavorite else R.string.favorite)) }
                TextButton(
                    onClick = { showDeleteDialog = true },
                    modifier = Modifier.heightIn(min = 48.dp).semantics { contentDescription = deleteCd },
                ) { Text(stringResource(R.string.delete)) }
            }
        }
    }
}
