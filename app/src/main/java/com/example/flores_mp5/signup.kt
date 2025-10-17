package com.example.flores_mp5
import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.Toast

class signup : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.sign_up)

        val backButton = findViewById<Button>(R.id.btnBack)
        backButton.setOnClickListener {
            val i = Intent(this, MainActivity::class.java)
            startActivity(i)
        }
    }

    fun createUser(view: View) {
        val firstNameEditText = findViewById<EditText>(R.id.txtFirstName)
        val lastNameEditText = findViewById<EditText>(R.id.txtLastName)
        val emailEditText = findViewById<EditText>(R.id.txtEmail)
        val usernameEditText = findViewById<EditText>(R.id.txtUName)
        val passwordEditText = findViewById<EditText>(R.id.txtPword)
        val signUpButton: Button = findViewById(R.id.btnSignUp2)

        val firstName = firstNameEditText.text.toString()
        val lastName = lastNameEditText.text.toString()
        val email = emailEditText.text.toString()
        val username = usernameEditText.text.toString()
        val password = passwordEditText.text.toString()

        val databaseHandler: DatabaseHandler = DatabaseHandler(this)
        if (email.trim() != "" && firstName.trim() != "" && lastName.trim() != "" && username.trim() != "" && password.trim() != "") {
            val status = databaseHandler.addUser(
                UserModelClass(
                    email,
                    firstName,
                    lastName,
                    username,
                    password
                )
            )
            if (status > -1) {
                Toast.makeText(this, "Welcome! Sign up successful.", Toast.LENGTH_LONG).show()
                firstNameEditText.text.clear()
                lastNameEditText.text.clear()
                emailEditText.text.clear()
                usernameEditText.text.clear()
                passwordEditText.text.clear()
            }
        } else {
            // Display a toast message for invalid input
            Toast.makeText(this, "Please enter valid information", Toast.LENGTH_SHORT).show()
        }
    }
}






