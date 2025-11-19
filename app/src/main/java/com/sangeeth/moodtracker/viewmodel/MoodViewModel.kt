package com.sangeeth.moodtracker.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.sangeeth.moodtracker.data.MoodDatabase
import  com.sangeeth.moodtracker.data.MoodEntry
import  com.sangeeth.moodtracker.data.MoodDao
import com.sangeeth.moodtracker.data.MoodRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

class MoodViewModel(application: Application) : AndroidViewModel(application) {
    private val repository: MoodRepository

    val moodEntries: StateFlow<List<MoodEntry>>

    private val _selectedMoodEntry = MutableStateFlow<MoodEntry?>(null)
    val selectedMoodEntry: StateFlow<MoodEntry?> = _selectedMoodEntry.asStateFlow()

    init {
        val moodDao = MoodDatabase.getDatabase(application).moodDao()
        repository = MoodRepository(moodDao)

        moodEntries = repository.allMoods.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )
    }

    fun addMoodEntry(mood: String) {
        viewModelScope.launch {
            val entry = MoodEntry(mood = mood)
            repository.insertMood(entry)
        }
    }

    fun deleteMoodEntry(mood: MoodEntry) {
        viewModelScope.launch {
            repository.deleteMood(mood)
        }
    }

    fun loadMoodEntry(id: Long) {
        viewModelScope.launch {
            _selectedMoodEntry.value = repository.getMoodById(id)
        }
    }

    fun updateMoodEntry(id: Long, newMood: String, note: String) {
        viewModelScope.launch {
            val existingEntry = repository.getMoodById(id)
            existingEntry?.let {
                val updatedEntry = it.copy(mood = newMood, note = note)
                repository.updateMood(updatedEntry)
                _selectedMoodEntry.value = updatedEntry
            }
        }
    }

    fun getWeeklyMoodStats(): Map<String, Int> {
        val calendar = Calendar.getInstance()
        val endDate = calendar.time
        calendar.add(Calendar.DAY_OF_YEAR, -7)
        val startDate = calendar.time

        val dateFormat = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())

        return moodEntries.value
            .filter {
                try {
                    val entryDateStr = it.timestamp.split(",")[0]
                    val entryDate = dateFormat.parse(entryDateStr)
                    entryDate != null && entryDate.after(startDate) && entryDate.before(endDate)
                } catch (e: Exception) {
                    false
                }
            }
            .groupBy { it.mood }
            .mapValues { it.value.size }
    }
}