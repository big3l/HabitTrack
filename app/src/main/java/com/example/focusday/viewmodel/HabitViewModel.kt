package com.example.focusday.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.focusday.data.local.HabitEntity
import com.example.focusday.data.repository.HabitRepository
import kotlinx.coroutines.launch
import java.time.LocalDate

class HabitViewModel(private val repository: HabitRepository) : ViewModel() {

    val habits: LiveData<List<HabitEntity>> = repository.allHabits

    private val _isHabitDoneToday = MutableLiveData<Boolean>()
    val isHabitDoneToday: LiveData<Boolean> = _isHabitDoneToday

    private val _totalCompletions = MutableLiveData<Int>()
    val totalCompletions: LiveData<Int> = _totalCompletions

    private val _currentStreak = MutableLiveData<Int>()
    val currentStreak: LiveData<Int> = _currentStreak

    fun addHabit(title: String) {
        val newHabit = HabitEntity(
            title = title,
            description = "Новая привычка",
            category = "Общее",
            partOfDay = "День",
            reminderTime = null,
            color = "#2196F3",
            isReminderEnabled = false
        )

        viewModelScope.launch {
            repository.insertHabit(newHabit)
        }
    }

    fun addHabit(habit: HabitEntity) {
        viewModelScope.launch {
            repository.insertHabit(habit)
        }
    }

    fun deleteHabit(habit: HabitEntity) {
        viewModelScope.launch {
            repository.deleteHabit(habit)
        }
    }

    fun updateHabit(habit: HabitEntity) {
        viewModelScope.launch {
            repository.updateHabit(habit)
        }
    }

    fun checkIfHabitDoneToday(habitId: Int, date: String) {
        viewModelScope.launch {
            _isHabitDoneToday.postValue(
                repository.isHabitDoneOnDate(habitId, date)
            )
        }
    }

    fun markHabitDone(habitId: Int, date: String, onResult: (Boolean) -> Unit) {
        viewModelScope.launch {
            val success = repository.markHabitDone(habitId, date)
            _isHabitDoneToday.postValue(repository.isHabitDoneOnDate(habitId, date))
            loadStatistics(habitId)
            onResult(success)
        }
    }

    fun loadStatistics(habitId: Int) {
        viewModelScope.launch {
            val total = repository.getTotalCompletions(habitId)
            val dates = repository.getCompletionDates(habitId)

            _totalCompletions.postValue(total)
            _currentStreak.postValue(calculateStreak(dates))
        }
    }

    fun loadWeeklyProgress(habitId: Int, onResult: (List<String>) -> Unit) {
        viewModelScope.launch {
            val dates = repository.getCompletionDates(habitId)
            onResult(dates)
        }
    }

    private fun calculateStreak(dates: List<String>): Int {
        if (dates.isEmpty()) return 0

        val localDates = dates.map { LocalDate.parse(it) }.distinct().sortedDescending()
        var streak = 0
        var expectedDate = localDates.first()

        for (date in localDates) {
            if (date == expectedDate) {
                streak++
                expectedDate = expectedDate.minusDays(1)
            } else if (date.isBefore(expectedDate)) {
                break
            }
        }

        return streak
    }
}

class HabitViewModelFactory(
    private val repository: HabitRepository
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(HabitViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return HabitViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}