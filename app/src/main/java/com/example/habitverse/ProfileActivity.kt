package com.example.habitverse

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth

class ProfileActivity : AppCompatActivity() {

    private lateinit var habitStorage: HabitStorage
    private lateinit var auth: FirebaseAuth

    private lateinit var tvProfileName: TextView
    private lateinit var tvProfileEmail: TextView
    private lateinit var tvProfileTotalHabits: TextView
    private lateinit var tvProfileCompletedHabits: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_profile)

        habitStorage = HabitStorage(this)
        auth = FirebaseAuth.getInstance()

        tvProfileName = findViewById(R.id.tvProfileName)
        tvProfileEmail = findViewById(R.id.tvProfileEmail)
        tvProfileTotalHabits = findViewById(R.id.tvProfileTotalHabits)
        tvProfileCompletedHabits =
            findViewById(R.id.tvProfileCompletedHabits)

        findViewById<TextView>(R.id.btnBack).setOnClickListener {
            finish()
        }

        findViewById<Button>(R.id.btnLogout).setOnClickListener {
            showLogoutConfirmation()
        }

        updateProfile()
    }

    override fun onResume() {
        super.onResume()

        if (::habitStorage.isInitialized) {
            updateProfile()
        }
    }

    private fun updateProfile() {

        val user = auth.currentUser

        tvProfileName.text =
            user?.displayName?.takeIf { it.isNotBlank() }
                ?: "HabitVerse Member"

        tvProfileEmail.text =
            user?.email ?: "No email available"

        val habits = habitStorage.getHabits()

        val total = habits.size
        val completed = habits.count { it.isCompleted }

        tvProfileTotalHabits.text = "$total habits"
        tvProfileCompletedHabits.text = "$completed completed"
    }

    private fun showLogoutConfirmation() {

        AlertDialog.Builder(this)
            .setTitle("Logout")
            .setMessage("Are you sure you want to logout from HabitVerse?")
            .setPositiveButton("Logout") { _, _ ->
                logoutUser()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun logoutUser() {

        auth.signOut()

        val intent = Intent(this, LoginActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or
                    Intent.FLAG_ACTIVITY_CLEAR_TASK
        }

        startActivity(intent)
        finish()
    }
}