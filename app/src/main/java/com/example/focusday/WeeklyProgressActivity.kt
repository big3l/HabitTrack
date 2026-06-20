package com.example.focusday

import android.os.Bundle
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import com.example.focusday.data.local.AppDatabase
import com.example.focusday.data.repository.HabitRepository
import com.example.focusday.viewmodel.HabitViewModel
import com.example.focusday.viewmodel.HabitViewModelFactory
import java.time.LocalDate
import com.google.android.material.progressindicator.LinearProgressIndicator

class WeeklyProgressActivity : AppCompatActivity() {

    private lateinit var habitViewModel: HabitViewModel

    private lateinit var tvWeeklyHabitName: TextView
    private lateinit var tvWeeklySummary: TextView
    private lateinit var tvWeeklyPercent: TextView
    private lateinit var progressWeekly: LinearProgressIndicator
    private lateinit var dayViews: List<TextView>

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_weekly_progress)

        tvWeeklyHabitName = findViewById(R.id.tvWeeklyHabitName)
        tvWeeklySummary = findViewById(R.id.tvWeeklySummary)
        tvWeeklyPercent = findViewById(R.id.tvWeeklyPercent)
        progressWeekly = findViewById(R.id.progressWeekly)

        dayViews = listOf(
            findViewById(R.id.tvDay1),
            findViewById(R.id.tvDay2),
            findViewById(R.id.tvDay3),
            findViewById(R.id.tvDay4),
            findViewById(R.id.tvDay5),
            findViewById(R.id.tvDay6),
            findViewById(R.id.tvDay7)
        )

        val database = AppDatabase.getDatabase(this)
        val repository = HabitRepository(
            database.habitDao(),
            database.habitLogDao()
        )
        val factory = HabitViewModelFactory(repository)
        habitViewModel = ViewModelProvider(this, factory)[HabitViewModel::class.java]

        val habitId = intent.getIntExtra("habit_id", -1)
        val habitTitle = intent.getStringExtra("habit_title") ?: "Привычка"

        tvWeeklyHabitName.text = habitTitle

        if (habitId != -1) {
            loadWeeklyProgress(habitId)
        }
    }

    private fun loadWeeklyProgress(habitId: Int) {
        habitViewModel.loadWeeklyProgress(habitId) { completionDates ->
            val last7Days = (0..6).map { LocalDate.now().minusDays(it.toLong()).toString() }
            var completedCount = 0

            for (i in last7Days.indices) {
                val date = last7Days[i]
                val done = completionDates.contains(date)

                if (done) {
                    completedCount++
                    dayViews[i].text = "$date   ✓ Выполнено"
                    dayViews[i].setTextColor(getColor(android.R.color.holo_green_dark))
                } else {
                    dayViews[i].text = "$date   — Не выполнено"
                    dayViews[i].setTextColor(getColor(android.R.color.darker_gray))
                }
            }

            val percent = (completedCount * 100) / 7
            tvWeeklySummary.text = "Итого: $completedCount из 7 дней"
            tvWeeklyPercent.text = "$percent%"
            progressWeekly.progress = percent
        }
    }
}