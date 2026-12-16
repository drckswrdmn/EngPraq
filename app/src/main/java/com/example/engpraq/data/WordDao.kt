package com.example.engpraq.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao interface WordDao {
    @Query("SELECT * FROM words_all_levels WHERE level = :lvl")
    fun getAllLevelWords(lvl: String): Flow<List<WordEntity>>

    @Query("SELECT * FROM words_all_levels WHERE level = :lvl")
    suspend fun getAllLevelWordsList(lvl: String): List<WordEntity>

    @Query("SELECT * FROM words_all_levels WHERE isSaved = 1 AND level = :lvl ")
    fun getSavedWords(lvl: String): Flow<List<WordEntity>>

    @Query("SELECT * FROM words_all_levels WHERE isSaved AND level = :lvl")
    suspend fun getSavedWordsList(lvl: String): List<WordEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(words: List<WordEntity>)

    @Query("UPDATE words_all_levels set isSaved = :isSaved WHERE id = :id")
    suspend fun updateSavedStatus(id: Int, isSaved: Boolean)

}