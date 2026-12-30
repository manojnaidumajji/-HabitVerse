package com.example.habitverse

import android.graphics.Typeface
import android.os.Bundle
import android.view.Gravity
import android.widget.GridLayout
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

class CalendarActivity : AppCompatActivity() {

    private lateinit var habitStorage: HabitStorage
    private lateinit var calendarGrid: GridLayout
    private lateinit var tvMonthYear: TextView
    private lateinit var tvSelectedDate: TextView
    private lateinit var tvCompletionSummary: TextView
    private lateinit var dateProgressBar: ProgressBar
    private lateinit var completedHabitsContainer: LinearLayout

    private val displayedMonth = Calendar.getInstance()
    private val selectedDate = Calendar.getInstance()

    private val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
    private val displayFormat =
        SimpleDateFormat("EEEE, dd MMMM yyyy", Locale.getDefault())
    private val monthFormat =
        SimpleDateFormat("MMMM yyyy", Locale.getDefault())

    private fun dp(value: Int): Int {
        return (value * resources.displayMetrics.density).toInt()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_calendar)

        habitStorage = HabitStorage(this)

        calendarGrid = findViewById(R.id.calendarGrid)
        tvMonthYear = findViewById(R.id.tvMonthYear)
        tvSelectedDate = findViewById(R.id.tvSelectedDate)
        tvCompletionSummary = findViewById(R.id.tvCompletionSummary)
        dateProgressBar = findViewById(R.id.dateProgressBar)
        completedHabitsContainer =
            findViewById(R.id.completedHabitsContainer)

        findViewById<TextView>(R.id.btnBack).setOnClickListener {
            finish()
        }

        findViewById<TextView>(R.id.btnPreviousMonth).setOnClickListener {
            displayedMonth.add(Calendar.MONTH, -1)
            renderCalendar()
        }

        findViewById<TextView>(R.id.btnNextMonth).setOnClickListener {
            displayedMonth.add(Calendar.MONTH, 1)
            renderCalendar()
        }

        renderCalendar()
        updateSelectedDate()
    }

    override fun onResume() {
        super.onResume()

        if (::habitStorage.isInitialized && ::calendarGrid.isInitialized) {
            renderCalendar()
            updateSelectedDate()
        }
    }

    private fun renderCalendar() {

        calendarGrid.removeAllViews()
        tvMonthYear.text = monthFormat.format(displayedMonth.time)

        val habits = habitStorage.getHabits()

        val completedDates = habits
            .flatMap { it.completedDates }
            .toSet()

        val calendar = displayedMonth.clone() as Calendar
        calendar.set(Calendar.DAY_OF_MONTH, 1)

        val firstDayOffset = calendar.get(Calendar.DAY_OF_WEEK) - 1
        val daysInMonth = calendar.getActualMaximum(Calendar.DAY_OF_MONTH)

        val today = dateFormat.format(Date())

        for (i in 0 until firstDayOffset) {
            addEmptyCell()
        }

        for (day in 1..daysInMonth) {

            calendar.set(Calendar.DAY_OF_MONTH, day)

            val dateKey = dateFormat.format(calendar.time)
            val isCompleted = completedDates.contains(dateKey)
            val isSelected =
                dateFormat.format(selectedDate.time) == dateKey
            val isToday = today == dateKey

            val cell = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                gravity = Gravity.CENTER
                setPadding(0, dp(5), 0, dp(5))

                layoutParams = GridLayout.LayoutParams().apply {
                    width = 0
                    height = dp(52)
                    columnSpec = GridLayout.spec(
                        GridLayout.UNDEFINED,
                        1f
                    )
                    setMargins(dp(2), dp(2), dp(2), dp(2))
                }

                if (isSelected) {
                    background = getDrawable(R.drawable.circle_gold)
                } else if (isToday) {
                    background = getDrawable(R.drawable.pending_circle)
                }

                setOnClickListener {
                    selectedDate.time = calendar.time
                    renderCalendar()
                    updateSelectedDate()
                }
            }

            val dayText = TextView(this).apply {
                text = day.toString()
                gravity = Gravity.CENTER
                textSize = 14f
                setTypeface(null, Typeface.BOLD)

                setTextColor(
                    getColor(
                        if (isSelected) R.color.midnight_plum
                        else R.color.warm_white
                    )
                )
            }

            val indicator = TextView(this).apply {
                text = if (isCompleted) "●" else " "
                textSize = 8f
                gravity = Gravity.CENTER
                setTextColor(
                    getColor(
                        if (isSelected) R.color.midnight_plum
                        else R.color.champagne_gold
                    )
                )
            }

            cell.addView(dayText)
            cell.addView(indicator)
            calendarGrid.addView(cell)
        }

        val totalCells = firstDayOffset + daysInMonth
        val remainingCells = (7 - (totalCells % 7)) % 7

        repeat(remainingCells) {
            addEmptyCell()
        }
    }

    private fun addEmptyCell() {
        val empty = TextView(this).apply {
            layoutParams = GridLayout.LayoutParams().apply {
                width = 0
                height = dp(52)
                columnSpec = GridLayout.spec(
                    GridLayout.UNDEFINED,
                    1f
                )
            }
        }

        calendarGrid.addView(empty)
    }

    private fun updateSelectedDate() {

        val habits = habitStorage.getHabits()
        val selectedKey = dateFormat.format(selectedDate.time)

        val completedHabits = habits.filter {
            it.completedDates.contains(selectedKey)
        }

        val total = habits.size
        val completed = completedHabits.size

        val percentage = if (total > 0) {
            (completed * 100) / total
        } else {
            0
        }

        tvSelectedDate.text = displayFormat.format(selectedDate.time)

        tvCompletionSummary.text =
            "$completed of $total habits completed • $percentage%"

        dateProgressBar.progress = percentage

        completedHabitsContainer.removeAllViews()

        if (completedHabits.isEmpty()) {

            val emptyMessage = TextView(this).apply {
                text = "No completed habits on this date. Every new day is a fresh start! 🌱"
                textSize = 13f
                setTextColor(getColor(R.color.muted_lavender))
                setPadding(0, dp(8), 0, dp(8))
            }

            completedHabitsContainer.addView(emptyMessage)

        } else {

            completedHabits.forEach { habit ->

                val habitRow = LinearLayout(this).apply {
                    orientation = LinearLayout.HORIZONTAL
                    gravity = Gravity.CENTER_VERTICAL
                    setPadding(0, dp(9), 0, dp(9))
                }

                val check = TextView(this).apply {
                    text = "✓"
                    textSize = 17f
                    setTextColor(getColor(R.color.champagne_gold))
                }

                val name = TextView(this).apply {
                    text = habit.name
                    textSize = 14f
                    setTextColor(getColor(R.color.warm_white))
                    setPadding(dp(12), 0, 0, 0)
                }

                habitRow.addView(check)
                habitRow.addView(name)

                completedHabitsContainer.addView(habitRow)
            }
        }
    }
}