package com.example.habitverse

import android.os.Bundle
import android.widget.ProgressBar
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class InsightsActivity : AppCompatActivity() {

    private lateinit var habitStorage: HabitStorage

    private lateinit var tvInsightsPercentage: TextView
    private lateinit var tvInsightsMessage: TextView
    private lateinit var tvTotalHabits: TextView
    private lateinit var tvCompletedHabits: TextView
    private lateinit var tvPendingHabits: TextView
    private lateinit var tvInsightsScore: TextView
    private lateinit var insightsProgressBar: ProgressBar

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_insights)

        habitStorage = HabitStorage(this)

        tvInsightsPercentage = findViewById(R.id.tvInsightsPercentage)
        tvInsightsMessage = findViewById(R.id.tvInsightsMessage)
        tvTotalHabits = findViewById(R.id.tvTotalHabits)
        tvCompletedHabits = findViewById(R.id.tvCompletedHabits)
        tvPendingHabits = findViewById(R.id.tvPendingHabits)
        tvInsightsScore = findViewById(R.id.tvInsightsScore)

        insightsProgressBar =
            findViewById(R.id.insightsProgressBar)

        findViewById<TextView>(R.id.btnBackInsights)
            .setOnClickListener {
                finish()
            }

        updateInsights()
    }

    override fun onResume() {
        super.onResume()

        if (::habitStorage.isInitialized) {
            updateInsights()
        }
    }

    private fun updateInsights() {

        val habits = habitStorage.getHabits()

        val total = habits.size
        val completed = habits.count { it.isCompleted }
        val pending = total - completed

        val percentage = if (total > 0) {
            (completed * 100) / total
        } else {
            0
        }

        tvTotalHabits.text = total.toString()
        tvCompletedHabits.text = completed.toString()
        tvPendingHabits.text = pending.toString()

        tvInsightsPercentage.text = "$percentage%"
        tvInsightsScore.text = "$percentage%"

        insightsProgressBar.progress = percentage

        tvInsightsMessage.text = when {
            total == 0 ->
                "Add your first habit and begin your journey! ✨"

            percentage == 100 ->
                "Amazing! You've completed every habit! 🎉"

            percentage >= 75 ->
                "Fantastic progress! Keep going! 🌟"

            percentage >= 40 ->
                "You're building great momentum! 💪"

            else ->
                "Every small step counts. Keep trying! 🌱"
        }
    }
}