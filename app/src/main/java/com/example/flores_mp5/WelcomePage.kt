package com.example.flores_mp5

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class WelcomePage : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.welcome_page)



        // Retrieve username from SharedPreferences
        val sharedPreferences = getSharedPreferences("MyPrefs", MODE_PRIVATE)
        val username = sharedPreferences.getString("Username", "")

        // Set the username to tvName


        val rmnd = findViewById<Button>(R.id.btnReminders)
        rmnd.setOnClickListener {
            val intent = Intent(this, AllReminders::class.java)
            startActivity(intent)
            finish()
        }

        val btndn = findViewById<Button>(R.id.btnDone)
        btndn.setOnClickListener {
            val intent = Intent(this, DoneTasks::class.java)
            startActivity(intent)
            finish()
        }

        val signOut = findViewById<Button>(R.id.btnSignout)

        signOut.setOnClickListener {
            val intent = Intent(this, MainActivity::class.java)
            startActivity(intent)
            finish()
        }
    }
}
