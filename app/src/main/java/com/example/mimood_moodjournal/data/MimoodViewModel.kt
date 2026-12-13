package com.example.mimood_moodjournal.data

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class MimoodViewModel(private val repository: MoodRepository) : ViewModel() {
    val entries = repository.entries.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
    fun save(entry: MoodEntry, onDone: () -> Unit = {}) {
        viewModelScope.launch {
            if (entry.id == 0) repository.insert(entry) else repository.update(entry)
            onDone()
        }
    }
    fun delete(entry: MoodEntry, onDone: () -> Unit = {}) {
        viewModelScope.launch { repository.delete(entry); onDone() }
    }
}
class MimoodViewModelFactory(private val repository: MoodRepository) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(MimoodViewModel::class.java)) return MimoodViewModel(repository) as T
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}