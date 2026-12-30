package com.example.habitverse

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

class HabitStorage(context: Context) {

    private val preferences = context.getSharedPreferences(
        "HabitVerseData",
        Context.MODE_PRIVATE
    )

    fun getHabits(): MutableList<Habit> {

        val habits = mutableListOf<Habit>()

        val json = preferences.getString("habits", "[]") ?: "[]"

        try {
            val array = JSONArray(json)

            for (i in 0 until array.length()) {

                val item = array.getJSONObject(i)

                val completedDates = mutableListOf<String>()

                val datesArray = item.optJSONArray("completedDates")

                if (datesArray != null) {
                    for (j in 0 until datesArray.length()) {
                        completedDates.add(datesArray.getString(j))
                    }
                }

                habits.add(
                    Habit(
                        name = item.getString("name"),
                        description = item.optString("description"),
                        category = item.optString(
                            "category",
                            "Personal Growth"
                        ),
                        isCompleted = item.optBoolean(
                            "isCompleted",
                            false
                        ),
                        completedDates = completedDates
                    )
                )
            }

        } catch (e: Exception) {
            e.printStackTrace()
        }

        return habits
    }

    fun saveHabits(habits: List<Habit>) {

        val array = JSONArray()

        habits.forEach { habit ->

            val datesArray = JSONArray()

            habit.completedDates.forEach { date ->
                datesArray.put(date)
            }

            val item = JSONObject().apply {
                put("name", habit.name)
                put("description", habit.description)
                put("category", habit.category)
                put("isCompleted", habit.isCompleted)
                put("completedDates", datesArray)
            }

            array.put(item)
        }

        preferences.edit()
            .putString("habits", array.toString())
            .apply()
    }
}