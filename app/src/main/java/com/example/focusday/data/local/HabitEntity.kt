package com.example.focusday.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "habits")
data class HabitEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val title: String,
    val description: String,
    val category: String,
    val partOfDay: String,
    val reminderTime: String?,
    val color: String,
    val isReminderEnabled: Boolean
)