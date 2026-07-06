package com.example.projekuas.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "tb_kosakata")
data class Vocabulary(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val kanji_word: String,
    val romaji_word: String,
    val meaning: String,
    val category: String,
    val is_memorized: Int = 0 // 0 = Belum hafal, 1 = Sudah hafal
)
