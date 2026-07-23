package com.johnny.localcaption.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface TranscriptDao {
    @Query("SELECT * FROM transcripts ORDER BY createdAtMillis DESC")
    fun observeAll(): Flow<List<TranscriptEntity>>

    @Query("SELECT * FROM transcripts WHERE isFavorite = 1 ORDER BY createdAtMillis DESC")
    fun observeFavorites(): Flow<List<TranscriptEntity>>

    @Insert
    suspend fun insert(entity: TranscriptEntity): Long

    @Update
    suspend fun update(entity: TranscriptEntity)

    @Delete
    suspend fun delete(entity: TranscriptEntity)

    @Query("DELETE FROM transcripts WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("UPDATE transcripts SET isFavorite = :favorite, updatedAtMillis = :updatedAtMillis WHERE id = :id")
    suspend fun setFavorite(id: Long, favorite: Boolean, updatedAtMillis: Long = System.currentTimeMillis())
}
