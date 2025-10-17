package com.example.flores_mp5

import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast

class MainActivity : AppCompatActivity() {

    private lateinit var dbHandler: DatabaseHandler

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        dbHandler = DatabaseHandler(this)

        val loginButton = findViewById<Button>(R.id.btnLogin)
        val signupButton = findViewById<Button>(R.id.btnSignUp)

        loginButton.setOnClickListener {
            val txtUsername = findViewById<EditText>(R.id.txtUsername)
            val txtPassword = findViewById<EditText>(R.id.txtPassword)

            val uname = txtUsername.text.toString()
            val password = txtPassword.text.toString()

            if (uname.trim().isNotEmpty() && password.trim().isNotEmpty()) {
                val success = dbHandler.loginUser(uname, password)

                if (success) {
                    val user = dbHandler.getUserInfo(uname)

                    if (user != null) {
                        Toast.makeText(this, "Login Successful", Toast.LENGTH_LONG).show()

                        // Save user email in SharedPreferences
                        val sharedPreferences: SharedPreferences = getSharedPreferences("user_prefs", Context.MODE_PRIVATE)
                        val editor: SharedPreferences.Editor = sharedPreferences.edit()
                        editor.putString("user_email", user.EmailAddress)
                        editor.apply()

                        // Create an Intent for the WelcomePage activity
                        val intent = Intent(this, WelcomePage::class.java)

                        // Add extra information to the intent
                        intent.putExtra("Username", uname)
                        intent.putExtra("FirstName", user.FirstName)
                        intent.putExtra("LastName", user.LastName)
                        intent.putExtra("EmailAddress", user.EmailAddress)

                        // Start the WelcomePage activity
                        startActivity(intent)

                        txtUsername.text.clear()
                        txtPassword.text.clear()
                        finish()
                    } else {
                        Toast.makeText(this, "ERROR 101", Toast.LENGTH_LONG).show()
                    }
                } else {
                    Toast.makeText(this, "ERROR 201. Kindly double check fields", Toast.LENGTH_LONG).show()
                }
            } else {
                Toast.makeText(this, "ERROR 301. Kindly double check fields", Toast.LENGTH_LONG).show()
            }
        }

        signupButton.setOnClickListener {
            val i = Intent(this, signup::class.java)
            startActivity(i)
        }
    }
}
