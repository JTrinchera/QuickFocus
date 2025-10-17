package com.example.flores_mp5

import android.content.Intent
import android.content.SharedPreferences
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.widget.Button
import android.widget.ListView

class AllReminders : AppCompatActivity() {
    lateinit var dbHandler: DatabaseHandler
    lateinit var listView: ListView
    lateinit var userEmail: String // Variable to store the user's email
    lateinit var sharedPreferences: SharedPreferences // Declare sharedPreferences

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_all_reminders)

        dbHandler = DatabaseHandler(this)

        listView = findViewById(R.id.Tasklist)

        // Retrieve user's email from SharedPreferences
        sharedPreferences = getSharedPreferences("user_prefs", MODE_PRIVATE)
        userEmail = sharedPreferences.getString("user_email", "") ?: ""

        // Use the retrieved email to get tasks for the user
        val tasks = dbHandler.getTasksForUser(userEmail)

        // Pass sharedPreferences and dbHandler instances to the TaskAdapter constructor
        val adapter = TaskAdapter(this, tasks, sharedPreferences, dbHandler)
        listView.adapter = adapter

        val btnaddtask = findViewById<Button>(R.id.btnAddTask)
        btnaddtask.setOnClickListener {
            val intent = Intent(this, taskadd::class.java)
            startActivity(intent)
            finish()
        }

        val btndntsk = findViewById<Button>(R.id.btnDoneTask)
        btndntsk.setOnClickListener {
            val intent = Intent(this, DoneTasks::class.java)
            startActivity(intent)
            finish()
        }
    }
}
