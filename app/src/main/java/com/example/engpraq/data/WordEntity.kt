package com.example.engpraq.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "words")
data class WordEntity(
    @PrimaryKey val word: String,
    val translation: String,
    val isSaved: Boolean = false
)