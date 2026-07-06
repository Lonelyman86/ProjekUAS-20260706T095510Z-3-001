package com.example.projekuas.ui.viewmodels

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.example.projekuas.data.model.TskDataResponse
import com.example.projekuas.data.model.TskItem
import com.example.projekuas.data.repository.TskRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class TskViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = TskRepository(application)

    private val _tskData = MutableLiveData<TskDataResponse?>()
    val tskData: LiveData<TskDataResponse?> = _tskData

    private val _filteredTsks = MutableLiveData<List<TskItem>>()
    val filteredTsks: LiveData<List<TskItem>> = _filteredTsks

    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading

    init {
        loadData()
    }

    fun loadData() {
        viewModelScope.launch {
            _isLoading.value = true
            val data = withContext(Dispatchers.IO) {
                repository.getTskData()
            }
            _tskData.value = data
            _filteredTsks.value = data?.tsks ?: emptyList()
            _isLoading.value = false
        }
    }

    fun search(query: String) {
        val all = _tskData.value?.tsks ?: return
        if (query.isBlank()) {
            _filteredTsks.value = all
            return
        }
        viewModelScope.launch(Dispatchers.Default) {
            val filtered = all.filter {
                it.name.contains(query, ignoreCase = true) || it.address.contains(query, ignoreCase = true)
            }
            _filteredTsks.postValue(filtered)
        }
    }

    fun applyFilters(location: String, language: String, isNewest: Boolean, isMandatory: Boolean) {
        val all = _tskData.value?.tsks ?: return
        viewModelScope.launch(Dispatchers.Default) {
            var filtered = all

            if (location != "Semua Prefektur") {
                filtered = filtered.filter { it.address.contains(location, ignoreCase = true) }
            }

            if (language != "Semua Bahasa") {
                filtered = filtered.filter { it.languages.contains(language, ignoreCase = true) }
            }

            filtered = if (isNewest) {
                filtered.sortedByDescending { it.startDate }
            } else {
                filtered.sortedBy { it.startDate }
            }

            filtered = filtered.filter {
                if (isMandatory) it.supportType.contains("accordance", ignoreCase = true)
                else it.supportType.contains("optional", ignoreCase = true)
            }

            _filteredTsks.postValue(filtered)
        }
    }
}
