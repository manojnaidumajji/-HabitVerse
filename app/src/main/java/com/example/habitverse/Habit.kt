package com.example.habitverse

data class Habit(
    val name: String,
    val description: String,
    val category: String = "Personal Growth",
    var isCompleted: Boolean = false,
    val completedDates: MutableList<String> = mutableListOf()
)