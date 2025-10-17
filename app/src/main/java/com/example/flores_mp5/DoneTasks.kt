package com.example.flores_mp5

import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.widget.Button
import android.widget.ListView

class DoneTasks : AppCompatActivity() {
    lateinit var dbHandler: DatabaseHandler
    lateinit var listView: ListView
    lateinit var userEmail: String // Variable to store the user's email

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_donetasks)

        dbHandler = DatabaseHandler(this)
        listView = findViewById(R.id.listDoneTasks)

        // Retrieve user's email from SharedPreferences
        val sharedPreferences = getSharedPreferences("user_prefs", MODE_PRIVATE)
        userEmail = sharedPreferences.getString("user_email", "") ?: ""

        // Use the retrieved email to get tasks for the user
        val tasks = dbHandler.getDoneTasksForUser(userEmail) // Update with your method

        val adapter = DoneTaskAdapter(this, tasks)
        listView.adapter = adapter

        val btnhm = findViewById<Button>(R.id.btnHome)
        btnhm.setOnClickListener {
            val intent = Intent(this, WelcomePage::class.java)
            startActivity(intent)
            finish()
        }

        val btnBack = findViewById<Button>(R.id.btnBackk)
        btnBack.setOnClickListener {
            val intent = Intent(this, AllReminders::class.java)
            startActivity(intent)
            finish()
        }
    }

}
