package com.example.projekuas.data.local

import androidx.lifecycle.LiveData
import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update

@Dao
interface VocabularyDao {
    @Query("SELECT * FROM tb_kosakata ORDER BY id DESC")
    fun getAllVocabulary(): LiveData<List<Vocabulary>>

    @Query("SELECT * FROM tb_kosakata")
    suspend fun getAllVocabularySync(): List<Vocabulary>

    @Query("SELECT * FROM tb_kosakata WHERE kanji_word LIKE :searchQuery OR meaning LIKE :searchQuery")
    fun searchVocabulary(searchQuery: String): LiveData<List<Vocabulary>>

    @Query("SELECT * FROM tb_kosakata ORDER BY RANDOM() LIMIT :limit")
    suspend fun getRandomVocabulary(limit: Int): List<Vocabulary>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(vocabulary: Vocabulary)

    @Update
    suspend fun update(vocabulary: Vocabulary)

    @Delete
    suspend fun delete(vocabulary: Vocabulary)
}
