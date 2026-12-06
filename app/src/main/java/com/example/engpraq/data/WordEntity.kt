package com.example.engpraq.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.logging.Level

@Entity(tableName = "words_all_levels")
data class WordEntity(
    @PrimaryKey val id: Int,
    val en: String,
    val ru: String,
    val transcription: String,
    val description: String,
    val example: String,
    val level: String,
    val isSaved: Boolean = false
)