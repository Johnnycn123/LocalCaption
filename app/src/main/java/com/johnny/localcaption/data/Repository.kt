package com.johnny.localcaption.data

import kotlinx.coroutines.flow.Flow

class Repository(
    private val transcriptDao: TranscriptDao,
) {
    fun observeTranscripts(favoritesOnly: Boolean = false): Flow<List<TranscriptEntity>> {
        return if (favoritesOnly) transcriptDao.observeFavorites() else transcriptDao.observeAll()
    }

    suspend fun saveTranscript(
        text: String,
        startTimeMillis: Long,
        endTimeMillis: Long?,
    ): Long {
        val cleanText = text.trim()
        if (cleanText.isBlank()) return 0
        val now = System.currentTimeMillis()
        return transcriptDao.insert(
            TranscriptEntity(
                text = cleanText,
                summary = cleanText.take(60),
                startTimeMillis = startTimeMillis,
                endTimeMillis = endTimeMillis,
                createdAtMillis = now,
                updatedAtMillis = now,
            ),
        )
    }

    suspend fun setFavorite(id: Long, favorite: Boolean) {
        transcriptDao.setFavorite(id, favorite)
    }

    suspend fun delete(id: Long) {
        transcriptDao.deleteById(id)
    }
}
