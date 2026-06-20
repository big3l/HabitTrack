package com.example.focusday

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.Spinner
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.widget.doAfterTextChanged
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.focusday.data.local.AppDatabase
import com.example.focusday.data.local.HabitEntity
import com.example.focusday.data.repository.HabitRepository
import com.example.focusday.ui.home.HabitAdapter
import com.example.focusday.viewmodel.HabitViewModel
import com.example.focusday.viewmodel.HabitViewModelFactory
import com.google.android.material.dialog.MaterialAlertDialogBuilder

class MainActivity : AppCompatActivity() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var btnAddHabit: Button
    private lateinit var etSearchHabit: EditText
    private lateinit var layoutEmptyState: LinearLayout
    private lateinit var habitAdapter: HabitAdapter

    private lateinit var habitViewModel: HabitViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val database = AppDatabase.getDatabase(this)
        val repository = HabitRepository(
            database.habitDao(),
            database.habitLogDao()
        )
        val factory = HabitViewModelFactory(repository)
        habitViewModel = ViewModelProvider(this, factory)[HabitViewModel::class.java]

        recyclerView = findViewById(R.id.recyclerViewHabits)
        btnAddHabit = findViewById(R.id.btnAddHabit)
        etSearchHabit = findViewById(R.id.etSearchHabit)
        layoutEmptyState = findViewById(R.id.layoutEmptyState)

        habitAdapter = HabitAdapter(
            onItemClick = { habit ->
                openHabitDetails(habit)
            },
            onDeleteClick = { habit ->
                habitViewModel.deleteHabit(habit)
            }
        )

        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.adapter = habitAdapter

        habitViewModel.habits.observe(this) { habits ->
            habitAdapter.submitList(habits)
            habitAdapter.filter(etSearchHabit.text.toString())
            updateEmptyState()
            recyclerView.scheduleLayoutAnimation()
        }

        etSearchHabit.doAfterTextChanged { text ->
            habitAdapter.filter(text.toString())
            updateEmptyState()
            recyclerView.scheduleLayoutAnimation()
        }

        btnAddHabit.setOnClickListener {
            showAddHabitDialog()
        }
    }

    private fun updateEmptyState() {
        if (habitAdapter.itemCount == 0) {
            recyclerView.visibility = View.GONE
            layoutEmptyState.visibility = View.VISIBLE
        } else {
            recyclerView.visibility = View.VISIBLE
            layoutEmptyState.visibility = View.GONE
        }
    }

    private fun showAddHabitDialog() {
        val dialogView = layoutInflater.inflate(R.layout.dialog_add_habit, null)

        val titleInput = dialogView.findViewById<EditText>(R.id.etAddTitle)
        val descriptionInput = dialogView.findViewById<EditText>(R.id.etAddDescription)
        val categorySpinner = dialogView.findViewById<Spinner>(R.id.spinnerAddCategory)
        val partOfDaySpinner = dialogView.findViewById<Spinner>(R.id.spinnerAddPartOfDay)

        val categories = listOf("Общее", "Здоровье", "Учёба", "Спорт", "Работа", "Отдых")
        val categoryAdapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_item,
            categories
        )
        categoryAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        categorySpinner.adapter = categoryAdapter

        val partsOfDay = listOf("Утро", "День", "Вечер", "Ночь")
        val partOfDayAdapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_item,
            partsOfDay
        )
        partOfDayAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        partOfDaySpinner.adapter = partOfDayAdapter

        val dialog = MaterialAlertDialogBuilder(this)
            .setTitle("Новая привычка")
            .setView(dialogView)
            .setNegativeButton("Отмена", null)
            .setPositiveButton("Сохранить", null)
            .show()

        dialog.getButton(androidx.appcompat.app.AlertDialog.BUTTON_POSITIVE).setOnClickListener {
            val title = titleInput.text.toString().trim()
            val description = descriptionInput.text.toString().trim()
            val category = categorySpinner.selectedItem.toString()
            val partOfDay = partOfDaySpinner.selectedItem.toString()

            if (title.isNotEmpty() && description.isNotEmpty()) {
                val newHabit = HabitEntity(
                    title = title,
                    description = description,
                    category = category,
                    partOfDay = partOfDay,
                    reminderTime = null,
                    color = "#6750A4",
                    isReminderEnabled = false
                )

                habitViewModel.addHabit(newHabit)
                Toast.makeText(this, "Привычка добавлена", Toast.LENGTH_SHORT).show()
                dialog.dismiss()
            } else {
                Toast.makeText(this, "Заполните название и описание", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun openHabitDetails(habit: HabitEntity) {
        val intent = Intent(this, HabitDetailActivity::class.java)
        intent.putExtra("id", habit.id)
        intent.putExtra("title", habit.title)
        intent.putExtra("description", habit.description)
        intent.putExtra("category", habit.category)
        intent.putExtra("partOfDay", habit.partOfDay)
        intent.putExtra("reminderTime", habit.reminderTime)
        intent.putExtra("color", habit.color)
        intent.putExtra("isReminderEnabled", habit.isReminderEnabled)
        startActivity(intent)
    }
}