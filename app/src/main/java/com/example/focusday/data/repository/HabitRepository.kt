package com.example.focusday.data.repository

import androidx.lifecycle.LiveData
import com.example.focusday.data.local.HabitDao
import com.example.focusday.data.local.HabitEntity
import com.example.focusday.data.local.HabitLogDao
import com.example.focusday.data.local.HabitLogEntity

class HabitRepository(
    private val habitDao: HabitDao,
    private val habitLogDao: HabitLogDao
) {

    val allHabits: LiveData<List<HabitEntity>> = habitDao.getAllHabits()

    suspend fun insertHabit(habit: HabitEntity) {
        habitDao.insertHabit(habit)
    }

    suspend fun deleteHabit(habit: HabitEntity) {
        habitDao.deleteHabit(habit)
    }

    suspend fun updateHabit(habit: HabitEntity) {
        habitDao.updateHabit(habit)
    }

    suspend fun markHabitDone(habitId: Int, date: String): Boolean {
        val result = habitLogDao.insertHabitLog(
            HabitLogEntity(
                habitId = habitId,
                date = date
            )
        )
        return result != -1L
    }

    suspend fun isHabitDoneOnDate(habitId: Int, date: String): Boolean {
        return habitLogDao.getLogCountForDate(habitId, date) > 0
    }

    suspend fun getTotalCompletions(habitId: Int): Int {
        return habitLogDao.getTotalCompletions(habitId)
    }

    suspend fun getCompletionDates(habitId: Int): List<String> {
        return habitLogDao.getCompletionDates(habitId)
    }
}