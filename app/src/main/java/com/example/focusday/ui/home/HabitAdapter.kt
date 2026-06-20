package com.example.focusday.ui.home

import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.focusday.R
import com.example.focusday.data.local.HabitEntity
import java.util.Locale

class HabitAdapter(
    private val onItemClick: (HabitEntity) -> Unit,
    private val onDeleteClick: (HabitEntity) -> Unit
) : RecyclerView.Adapter<HabitAdapter.HabitViewHolder>() {

    private var originalList: List<HabitEntity> = emptyList()
    private var filteredList: List<HabitEntity> = emptyList()

    inner class HabitViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvHabitTitle: TextView = itemView.findViewById(R.id.tvHabitTitle)
        val tvHabitDescription: TextView = itemView.findViewById(R.id.tvHabitDescription)
        val tvHabitCategory: TextView = itemView.findViewById(R.id.tvHabitCategory)
        val tvHabitPartOfDay: TextView = itemView.findViewById(R.id.tvHabitPartOfDay)
        val btnDeleteHabit: Button = itemView.findViewById(R.id.btnDeleteHabit)
        val viewColorAccent: View = itemView.findViewById(R.id.viewColorAccent)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): HabitViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_habit, parent, false)
        return HabitViewHolder(view)
    }

    override fun onBindViewHolder(holder: HabitViewHolder, position: Int) {
        val habit = filteredList[position]

        holder.tvHabitTitle.text = habit.title
        holder.tvHabitDescription.text = habit.description
        holder.tvHabitCategory.text = habit.category
        holder.tvHabitPartOfDay.text = habit.partOfDay

        try {
            holder.viewColorAccent.setBackgroundColor(Color.parseColor(habit.color))
        } catch (_: Exception) {
            holder.viewColorAccent.setBackgroundColor(Color.parseColor("#64B5F6"))
        }

        holder.itemView.setOnClickListener {
            onItemClick(habit)
        }

        holder.btnDeleteHabit.setOnClickListener {
            onDeleteClick(habit)
        }
    }

    override fun getItemCount(): Int = filteredList.size

    fun submitList(list: List<HabitEntity>) {
        originalList = list
        filteredList = list
        notifyDataSetChanged()
    }

    fun filter(query: String) {
        val searchText = query.trim().lowercase(Locale.getDefault())

        filteredList = if (searchText.isEmpty()) {
            originalList
        } else {
            originalList.filter {
                it.title.lowercase(Locale.getDefault()).contains(searchText)
            }
        }

        notifyDataSetChanged()
    }
}