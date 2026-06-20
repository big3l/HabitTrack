package com.example.focusday.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

@Dao
interface HabitLogDao {

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertHabitLog(habitLog: HabitLogEntity): Long

    @Query("SELECT COUNT(*) FROM habit_logs WHERE habitId = :habitId AND date = :date")
    suspend fun getLogCountForDate(habitId: Int, date: String): Int

    @Query("SELECT COUNT(*) FROM habit_logs WHERE habitId = :habitId")
    suspend fun getTotalCompletions(habitId: Int): Int

    @Query("SELECT date FROM habit_logs WHERE habitId = :habitId ORDER BY date DESC")
    suspend fun getCompletionDates(habitId: Int): List<String>
}