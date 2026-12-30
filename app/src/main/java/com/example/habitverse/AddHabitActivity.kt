package com.example.habitverse

import android.app.Activity
import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.EditText
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.button.MaterialButton

class AddHabitActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_add_habit)

        val etHabitName = findViewById<EditText>(R.id.etHabitName)
        val etHabitDescription =
            findViewById<EditText>(R.id.etHabitDescription)

        val spinnerCategory =
            findViewById<Spinner>(R.id.spinnerCategory)

        val btnSaveHabit =
            findViewById<MaterialButton>(R.id.btnSaveHabit)

        val btnBack = findViewById<TextView>(R.id.btnBack)

        val categories = listOf(
            "📚 Study",
            "💪 Fitness",
            "🧘 Personal Growth",
            "🌿 Health"
        )

        val adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_item,
            categories
        )

        adapter.setDropDownViewResource(
            android.R.layout.simple_spinner_dropdown_item
        )

        spinnerCategory.adapter = adapter

        btnBack.setOnClickListener {
            finish()
        }

        btnSaveHabit.setOnClickListener {

            val name = etHabitName.text.toString().trim()
            val description =
                etHabitDescription.text.toString().trim()

            if (name.isEmpty()) {
                etHabitName.error = "Please enter a habit name"
                etHabitName.requestFocus()
                return@setOnClickListener
            }

            val selectedCategory =
                spinnerCategory.selectedItem.toString()

            val result = intent.apply {
                putExtra("habit_name", name)
                putExtra("habit_description", description)
                putExtra("habit_category", selectedCategory)
            }

            setResult(Activity.RESULT_OK, result)

            Toast.makeText(
                this,
                "Habit created successfully! ✨",
                Toast.LENGTH_SHORT
            ).show()

            finish()
        }
    }
}