package com.example.flores_mp5

import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast

class taskadd : AppCompatActivity() {
    lateinit var dbHandler: DatabaseHandler // Instantiate DatabaseHandler
    lateinit var userEmail: String // Variable to store the user's email

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_taskadd) // Set your XML layout

        dbHandler = DatabaseHandler(this) // Initialize DatabaseHandler

        // Retrieve user's email from SharedPreferences
        val sharedPreferences: SharedPreferences = getSharedPreferences("user_prefs", Context.MODE_PRIVATE)
        userEmail = sharedPreferences.getString("user_email", "") ?: ""

        val btnAdd: Button = findViewById(R.id.btnadd) // Get reference to your "Add" button
        btnAdd.setOnClickListener {
            // Retrieve data from EditText fields
            val title = findViewById<EditText>(R.id.txtCT).text.toString()
            val description = findViewById<EditText>(R.id.editTextText4).text.toString()
            val time = findViewById<EditText>(R.id.editTextText3).text.toString()

            // Create a TaskModelClass object using the retrieved data
            val task = TaskViewModel(title = title, description = description, time = time)

            // Add the task to the database using addTaskForUser function with the retrieved user's email
            val success = dbHandler.addTaskForUser(task, userEmail)

            if (success != -1L) {
                // Task added successfully
                // Perform any necessary actions after adding the task
                Toast.makeText(this, "Task added successfully!", Toast.LENGTH_SHORT).show()
                val intent = Intent(this, AllReminders::class.java)
                startActivity(intent)
            } else {
                // Failed to add task
                Toast.makeText(this, "Failed to add task", Toast.LENGTH_SHORT).show()
            }
        }

        val back = findViewById<Button>(R.id.btnBK)
        back.setOnClickListener {
            val i = Intent(this, AllReminders::class.java)
            startActivity(i)
        }
    }

}



//val btnadd = findViewById<Button>(R.id.btnadd)
//btnadd.setOnClickListener {
//    val intent = Intent(this, AllReminders::class.java)
//
//    finish()
//}