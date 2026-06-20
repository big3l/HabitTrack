package com.example.focusday

import android.os.Bundle
import android.content.Intent
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import android.widget.ArrayAdapter
import android.widget.Spinner
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import com.example.focusday.data.local.AppDatabase
import com.example.focusday.data.local.HabitEntity
import com.example.focusday.data.repository.HabitRepository
import com.example.focusday.viewmodel.HabitViewModel
import com.example.focusday.viewmodel.HabitViewModelFactory
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class HabitDetailActivity : AppCompatActivity() {

    private lateinit var habitViewModel: HabitViewModel
    private lateinit var currentHabit: HabitEntity

    private lateinit var tvDetailTitle: TextView
    private lateinit var tvDetailDescription: TextView
    private lateinit var tvDetailCategory: TextView
    private lateinit var tvDetailPartOfDay: TextView
    private lateinit var tvHabitStatus: TextView
    private lateinit var tvTotalCompletions: TextView
    private lateinit var tvCurrentStreak: TextView
    private lateinit var btnMarkDone: Button
    private lateinit var btnEditHabit: Button
    private lateinit var btnWeeklyProgress: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_habit_detail)

        val database = AppDatabase.getDatabase(this)
        val repository = HabitRepository(
            database.habitDao(),
            database.habitLogDao()
        )
        val factory = HabitViewModelFactory(repository)
        habitViewModel = ViewModelProvider(this, factory)[HabitViewModel::class.java]

        val id = intent.getIntExtra("id", -1)
        val title = intent.getStringExtra("title") ?: ""
        val description = intent.getStringExtra("description") ?: ""
        val category = intent.getStringExtra("category") ?: ""
        val partOfDay = intent.getStringExtra("partOfDay") ?: ""
        val reminderTime = intent.getStringExtra("reminderTime")
        val color = intent.getStringExtra("color") ?: "#2196F3"
        val isReminderEnabled = intent.getBooleanExtra("isReminderEnabled", false)

        if (id == -1) {
            finish()
            return
        }

        currentHabit = HabitEntity(
            id = id,
            title = title,
            description = description,
            category = category,
            partOfDay = partOfDay,
            reminderTime = reminderTime,
            color = color,
            isReminderEnabled = isReminderEnabled
        )

        tvDetailTitle = findViewById(R.id.tvDetailTitle)
        tvDetailDescription = findViewById(R.id.tvDetailDescription)
        tvDetailCategory = findViewById(R.id.tvDetailCategory)
        tvDetailPartOfDay = findViewById(R.id.tvDetailPartOfDay)
        tvHabitStatus = findViewById(R.id.tvHabitStatus)
        tvTotalCompletions = findViewById(R.id.tvTotalCompletions)
        tvCurrentStreak = findViewById(R.id.tvCurrentStreak)
        btnMarkDone = findViewById(R.id.btnMarkDone)
        btnEditHabit = findViewById(R.id.btnEditHabit)
        btnWeeklyProgress = findViewById(R.id.btnWeeklyProgress)

        showHabitData()

        val today = getTodayDate()

        habitViewModel.isHabitDoneToday.observe(this) { isDone ->
            if (isDone) {
                tvHabitStatus.text = "Статус на сегодня: выполнено"
                tvHabitStatus.setTextColor(getColor(android.R.color.holo_green_dark))
                btnMarkDone.isEnabled = false
                btnMarkDone.alpha = 0.6f
            } else {
                tvHabitStatus.text = "Статус на сегодня: не выполнено"
                tvHabitStatus.setTextColor(getColor(android.R.color.holo_red_dark))
                btnMarkDone.isEnabled = true
                btnMarkDone.alpha = 1f
            }
        }

        habitViewModel.totalCompletions.observe(this) { total ->
            tvTotalCompletions.text = "Всего выполнений: $total"
        }

        habitViewModel.currentStreak.observe(this) { streak ->
            tvCurrentStreak.text = "Серия дней подряд: $streak"
        }

        habitViewModel.checkIfHabitDoneToday(currentHabit.id, today)
        habitViewModel.loadStatistics(currentHabit.id)

        btnMarkDone.setOnClickListener {
            habitViewModel.markHabitDone(currentHabit.id, today) { success ->
                runOnUiThread {
                    if (success) {
                        Toast.makeText(this, "Привычка отмечена", Toast.LENGTH_SHORT).show()
                    } else {
                        Toast.makeText(this, "Уже отмечено сегодня", Toast.LENGTH_SHORT).show()
                    }
                }
            }
        }

        btnEditHabit.setOnClickListener {
            showEditDialog()
        }

        btnWeeklyProgress.setOnClickListener {
            val intent = Intent(this, WeeklyProgressActivity::class.java)
            intent.putExtra("habit_id", currentHabit.id)
            intent.putExtra("habit_title", currentHabit.title)
            startActivity(intent)
        }
    }

    private fun showHabitData() {
        tvDetailTitle.text = currentHabit.title
        tvDetailDescription.text = currentHabit.description
        tvDetailCategory.text = "Категория: ${currentHabit.category}"
        tvDetailPartOfDay.text = "Время дня: ${currentHabit.partOfDay}"
    }

    private fun showEditDialog() {
        val dialogView = layoutInflater.inflate(R.layout.dialog_edit_habit, null)

        val titleInput = dialogView.findViewById<EditText>(R.id.etEditTitle)
        val descriptionInput = dialogView.findViewById<EditText>(R.id.etEditDescription)
        val categorySpinner = dialogView.findViewById<Spinner>(R.id.spinnerEditCategory)
        val partOfDaySpinner = dialogView.findViewById<Spinner>(R.id.spinnerEditPartOfDay)

        titleInput.setText(currentHabit.title)
        descriptionInput.setText(currentHabit.description)

        val categories = listOf("Общее", "Здоровье", "Учёба", "Спорт", "Работа", "Отдых")
        val categoryAdapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_item,
            categories
        )
        categoryAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        categorySpinner.adapter = categoryAdapter

        val currentCategoryIndex = categories.indexOf(currentHabit.category)
        if (currentCategoryIndex >= 0) {
            categorySpinner.setSelection(currentCategoryIndex)
        }

        val partsOfDay = listOf("Утро", "День", "Вечер", "Ночь")
        val partOfDayAdapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_item,
            partsOfDay
        )
        partOfDayAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        partOfDaySpinner.adapter = partOfDayAdapter

        val currentPartOfDayIndex = partsOfDay.indexOf(currentHabit.partOfDay)
        if (currentPartOfDayIndex >= 0) {
            partOfDaySpinner.setSelection(currentPartOfDayIndex)
        }

        val dialog = MaterialAlertDialogBuilder(this)
            .setTitle("Редактировать привычку")
            .setView(dialogView)
            .setNegativeButton("Отмена", null)
            .setPositiveButton("Сохранить", null)
            .show()

        dialog.getButton(androidx.appcompat.app.AlertDialog.BUTTON_POSITIVE).setOnClickListener {
            val newTitle = titleInput.text.toString().trim()
            val newDescription = descriptionInput.text.toString().trim()
            val newCategory = categorySpinner.selectedItem.toString()
            val newPartOfDay = partOfDaySpinner.selectedItem.toString()

            if (newTitle.isNotEmpty() && newDescription.isNotEmpty()) {
                currentHabit = currentHabit.copy(
                    title = newTitle,
                    description = newDescription,
                    category = newCategory,
                    partOfDay = newPartOfDay
                )

                habitViewModel.updateHabit(currentHabit)
                showHabitData()

                Toast.makeText(this, "Привычка обновлена", Toast.LENGTH_SHORT).show()
                dialog.dismiss()
            } else {
                Toast.makeText(this, "Заполните название и описание", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun getTodayDate(): String {
        val format = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        return format.format(Date())
    }
}