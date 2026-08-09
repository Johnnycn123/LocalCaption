package com.johnny.localcaption.ui.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.johnny.localcaption.R
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.johnny.localcaption.data.TranscriptEntity
import com.johnny.localcaption.ui.component.TranscriptCard

@Composable
fun HistoryScreen(
    transcripts: List<TranscriptEntity>,
    onFavorite: (Long, Boolean) -> Unit,
    onDelete: (Long) -> Unit,
    modifier: Modifier = Modifier,
) {
    var query by rememberSaveable { mutableStateOf("") }
    var favoritesOnly by rememberSaveable { mutableStateOf(false) }
    val searchLabel = stringResource(R.string.search_transcripts)
    val allCd = stringResource(R.string.filter_all_cd)
    val favoritesCd = stringResource(R.string.filter_favorites_cd)
    val filtered = transcripts.filter { transcript ->
        val matchesFavorite = !favoritesOnly || transcript.isFavorite
        val matchesQuery = query.isBlank() || transcript.text.contains(query, ignoreCase = true)
        matchesFavorite && matchesQuery
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(
            stringResource(R.string.history),
            style = MaterialTheme.typography.headlineSmall,
            modifier = Modifier.semantics { heading() },
        )

        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            modifier = Modifier
                .fillMaxWidth()
                .semantics { contentDescription = searchLabel },
            label = { Text(searchLabel) },
            singleLine = true,
        )

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(
                selected = !favoritesOnly,
                onClick = { favoritesOnly = false },
                label = { Text(stringResource(R.string.filter_all)) },
                modifier = Modifier.semantics {
                    contentDescription = allCd
                },
            )
            FilterChip(
                selected = favoritesOnly,
                onClick = { favoritesOnly = true },
                label = { Text(stringResource(R.string.filter_favorites)) },
                modifier = Modifier.semantics {
                    contentDescription = favoritesCd
                },
            )
        }

        TranscriptList(
            transcripts = filtered,
            emptyText = stringResource(if (transcripts.isEmpty()) R.string.no_transcripts else R.string.no_matches),
            onFavorite = onFavorite,
            onDelete = onDelete,
        )
    }
}

@Composable
internal fun TranscriptList(
    transcripts: List<TranscriptEntity>,
    emptyText: String,
    onFavorite: (Long, Boolean) -> Unit,
    onDelete: (Long) -> Unit,
    modifier: Modifier = Modifier,
) {
    if (transcripts.isEmpty()) {
        Text(
            emptyText,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = modifier.padding(top = 24.dp),
        )
        return
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        items(transcripts, key = { it.id }) { transcript ->
            TranscriptCard(
                transcript = transcript,
                onFavorite = onFavorite,
                onDelete = onDelete,
            )
        }
    }
}
