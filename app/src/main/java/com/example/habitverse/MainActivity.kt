package com.example.habitverse

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.google.android.material.button.MaterialButton
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainActivity : AppCompatActivity() {

    private lateinit var habitStorage: HabitStorage
    private lateinit var habitsContainer: LinearLayout
    private lateinit var dailyProgressBar: ProgressBar
    private lateinit var tvDailyProgress: TextView
    private lateinit var tvStreak: TextView
    private lateinit var tvLongestStreak: TextView
    private fun dp(value: Int): Int {
        return (value * resources.displayMetrics.density).toInt()
    }

    private fun getTodayDate(): String {
        return SimpleDateFormat(
            "yyyy-MM-dd",
            Locale.getDefault()
        ).format(Date())
    }

    // Add Habit Result
    private val addHabitLauncher =
        registerForActivityResult(
            ActivityResultContracts.StartActivityForResult()
        ) { result ->

            if (result.resultCode == Activity.RESULT_OK) {

                val name =
                    result.data?.getStringExtra("habit_name") ?: ""

                val description =
                    result.data?.getStringExtra("habit_description") ?: ""

                val category =
                    result.data?.getStringExtra("habit_category")
                        ?: "🧘 Personal Growth"

                if (name.isNotEmpty()) {

                    val habits = habitStorage.getHabits()

                    habits.add(
                        Habit(
                            name = name,
                            description = description,
                            category = category
                        )
                    )

                    habitStorage.saveHabits(habits)

                    displayHabits()

                    Toast.makeText(
                        this,
                        "Habit added successfully! ✨",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        habitStorage = HabitStorage(this)

        // Initialize views
        habitsContainer = findViewById(R.id.habitsContainer)
        dailyProgressBar = findViewById(R.id.dailyProgressBar)
        tvDailyProgress = findViewById(R.id.tvDailyProgress)
        tvStreak = findViewById(R.id.tvStreak)
        tvLongestStreak = findViewById(R.id.tvLongestStreak)

        // Add Habit Button
        val btnAddHabit =
            findViewById<MaterialButton>(R.id.btnAddHabit)

        btnAddHabit.setOnClickListener {
            val intent = Intent(this, AddHabitActivity::class.java)
            addHabitLauncher.launch(intent)
        }

        // Bottom Navigation
        val bottomNavigation =
            findViewById<BottomNavigationView>(R.id.bottomNavigation)

        bottomNavigation.selectedItemId = R.id.nav_home

        bottomNavigation.setOnItemSelectedListener { item ->

            when (item.itemId) {

                R.id.nav_home -> true

                R.id.nav_calendar -> {
                    startActivity(
                        Intent(this, CalendarActivity::class.java)
                    )
                    true
                }

                R.id.nav_insights -> {
                    startActivity(
                        Intent(this, InsightsActivity::class.java)
                    )
                    true
                }

                R.id.nav_profile -> {
                    startActivity(
                        Intent(this, ProfileActivity::class.java)
                    )
                    true
                }

                else -> false
            }
        }

        displayHabits()
    }

    override fun onResume() {
        super.onResume()

        if (::habitStorage.isInitialized &&
            ::habitsContainer.isInitialized
        ) {
            displayHabits()
        }
    }

    // Display Habits


    private fun displayHabits() {
        val habits = habitStorage.getHabits()
        val today = getTodayDate()

        habits.forEach { habit ->
            habit.isCompleted = habit.completedDates.contains(today)
        }

        habitStorage.saveHabits(habits)
        habitsContainer.removeAllViews()

        habits.forEachIndexed { index, habit ->

            // Habit Card
            val card = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                setPadding(dp(14), dp(16), dp(14), dp(16))
                background = getDrawable(R.drawable.habit_card)

                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                ).apply {
                    bottomMargin = dp(16)
                }
            }

            // Completion Checkbox
            val checkbox = TextView(this).apply {
                text = if (habit.isCompleted) "✓" else "○"
                textSize = 23f
                gravity = Gravity.CENTER
                setTextColor(
                    getColor(
                        if (habit.isCompleted)
                            R.color.champagne_gold
                        else
                            R.color.muted_lavender
                    )
                )

                layoutParams = LinearLayout.LayoutParams(
                    dp(44),
                    dp(44)
                )

                setOnClickListener {
                    val updatedHabits = habitStorage.getHabits()
                    val selectedHabit = updatedHabits[index]

                    if (selectedHabit.completedDates.contains(today)) {
                        selectedHabit.completedDates.remove(today)
                    } else {
                        selectedHabit.completedDates.add(today)
                    }

                    selectedHabit.isCompleted =
                        selectedHabit.completedDates.contains(today)

                    habitStorage.saveHabits(updatedHabits)
                    displayHabits()
                }
            }

            // Habit Information
            val textLayout = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL

                layoutParams = LinearLayout.LayoutParams(
                    0,
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    1f
                ).apply {
                    marginStart = dp(10)
                    marginEnd = dp(6)
                }
            }

            val title = TextView(this).apply {
                text = habit.name
                textSize = 16f
                setTextColor(
                    getColor(
                        if (habit.isCompleted)
                            R.color.champagne_gold
                        else
                            R.color.warm_white
                    )
                )
                setTypeface(null, android.graphics.Typeface.BOLD)
            }

            val category = TextView(this).apply {
                text = habit.category
                textSize = 12f
                setTextColor(getColor(R.color.champagne_gold))
                setPadding(0, dp(5), 0, 0)
            }

            val description = TextView(this).apply {
                text = habit.description
                textSize = 12f
                setTextColor(getColor(R.color.muted_lavender))
                visibility =
                    if (habit.description.isEmpty()) View.GONE
                    else View.VISIBLE

                setPadding(0, dp(4), 0, 0)
            }

            textLayout.addView(title)
            textLayout.addView(category)
            textLayout.addView(description)

            // Delete Button
            val deleteButton = TextView(this).apply {
                text = "✕"
                textSize = 18f
                gravity = Gravity.CENTER
                setTextColor(getColor(R.color.dusty_rose))

                layoutParams = LinearLayout.LayoutParams(
                    dp(44),
                    dp(44)
                )

                setOnClickListener {
                    val updatedHabits = habitStorage.getHabits()

                    updatedHabits.removeAt(index)
                    habitStorage.saveHabits(updatedHabits)

                    displayHabits()

                    Toast.makeText(
                        this@MainActivity,
                        "Habit deleted",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }

            card.addView(checkbox)
            card.addView(textLayout)
            card.addView(deleteButton)

            habitsContainer.addView(card)
        }

        // Daily Progress
        val totalHabits = habits.size
        val completedHabits = habits.count { it.isCompleted }

        val percentage =
            if (totalHabits > 0)
                (completedHabits * 100) / totalHabits
            else 0

        dailyProgressBar.progress = percentage

        tvDailyProgress.text =
            "$completedHabits of $totalHabits habits completed • $percentage%"

        updateStreak(habits)
    }

    // Current Streak Calculation
    private fun updateStreak(habits: List<Habit>) {

        val dateFormat = SimpleDateFormat(
            "yyyy-MM-dd",
            Locale.getDefault()
        )

        val completedDates = habits
            .flatMap { it.completedDates }
            .toSet()

        val calendar = java.util.Calendar.getInstance()

        val today = dateFormat.format(calendar.time)

        // If today is not completed, check yesterday
        if (!completedDates.contains(today)) {
            calendar.add(
                java.util.Calendar.DAY_OF_YEAR,
                -1
            )
        }

        var streak = 0

        while (
            completedDates.contains(
                dateFormat.format(calendar.time)
            )
        ) {

            streak++

            calendar.add(
                java.util.Calendar.DAY_OF_YEAR,
                -1
            )
        }

        tvStreak.text = "$streak Days"

        // Longest Streak
        val longestStreak = calculateLongestStreak(habits)

        tvLongestStreak.text =
            "🏆 Best: $longestStreak Days"
    }

    // Longest Streak Calculation
    private fun calculateLongestStreak(habits: List<Habit>): Int {

        val completedDates = habits
            .flatMap { it.completedDates }
            .toSet()

        if (completedDates.isEmpty()) return 0

        val dateFormat = SimpleDateFormat(
            "yyyy-MM-dd",
            Locale.getDefault()
        )

        val sortedDates = completedDates
            .mapNotNull { date ->
                try {
                    dateFormat.parse(date)
                } catch (e: Exception) {
                    null
                }
            }
            .sorted()

        if (sortedDates.isEmpty()) return 0

        val calendar = java.util.Calendar.getInstance()

        calendar.time = sortedDates.first()

        var currentStreak = 1
        var longestStreak = 1

        for (i in 1 until sortedDates.size) {

            val previousDate = sortedDates[i - 1]
            val currentDate = sortedDates[i]

            calendar.time = previousDate

            calendar.add(
                java.util.Calendar.DAY_OF_YEAR,
                1
            )

            if (
                dateFormat.format(calendar.time) ==
                dateFormat.format(currentDate)
            ) {
                currentStreak++
            } else {
                currentStreak = 1
            }

            longestStreak = maxOf(
                longestStreak,
                currentStreak
            )
        }

        return longestStreak
    }
}