package com.example.projekuas.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.viewModelScope
import com.example.projekuas.data.local.AppDatabase
import com.example.projekuas.data.local.Vocabulary
import com.example.projekuas.data.local.VocabularyDao
import kotlinx.coroutines.launch

class VocabularyViewModel(application: Application) : AndroidViewModel(application) {
    private val vocabularyDao: VocabularyDao = AppDatabase.getDatabase(application).vocabularyDao()
    val allVocabulary: LiveData<List<Vocabulary>> = vocabularyDao.getAllVocabulary()

    fun insert(vocabulary: Vocabulary) = viewModelScope.launch {
        vocabularyDao.insert(vocabulary)
    }

    fun update(vocabulary: Vocabulary) = viewModelScope.launch {
        vocabularyDao.update(vocabulary)
    }

    fun delete(vocabulary: Vocabulary) = viewModelScope.launch {
        vocabularyDao.delete(vocabulary)
    }

    fun searchVocabulary(query: String): LiveData<List<Vocabulary>> {
        return vocabularyDao.searchVocabulary("%$query%")
    }
}
