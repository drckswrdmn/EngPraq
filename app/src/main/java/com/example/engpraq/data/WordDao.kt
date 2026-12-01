package com.example.engpraq.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface WordDao {
    @Query("SELECT * FROM words")
    fun getAllWords(): Flow<List<WordEntity>>

    @Query("SELECT * FROM words")
    suspend fun getAllWordsList(): List<WordEntity>

    @Query("SELECT * FROM words WHERE isSaved = 1")
    fun getSavedWords(): Flow<List<WordEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(words: List<WordEntity>)

    @Query("UPDATE words SET isSaved = :isSaved WHERE word = :word")
    suspend fun updateSavedStatus(word: String, isSaved: Boolean)
}