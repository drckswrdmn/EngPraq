package com.example.engpraq.data

import android.R
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "b1_words")
data class B1WordEntity(
    @PrimaryKey val id: Int,
    val word: String,
    val translation: String,
    val description: String,
    val example: String,
    val isSaved: Boolean = false
)