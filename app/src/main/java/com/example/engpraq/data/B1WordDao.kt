package com.example.engpraq.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface B1WordDao {

    @Query("SELECT * FROM b1_words")
    fun getAllWords(): Flow<List<B1WordEntity>>

    @Query("SELECT * FROM b1_words")
    suspend fun getAllWordsList(): List<B1WordEntity>

    @Query("SELECT * FROM b1_words WHERE isSaved = 1")
    fun getSavedWords(): Flow<List<B1WordEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(words: List<B1WordEntity>)

    @Query("UPDATE b1_words set isSaved = :isSaved WHERE id = :id")
    suspend fun updateSavedStatus(id: Int, isSaved: Boolean)
}