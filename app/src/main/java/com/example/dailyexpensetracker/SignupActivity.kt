package com.example.dailyexpensetracker

import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.widget.Button
import android.widget.Toast
import com.google.android.material.textfield.TextInputEditText

class SignupActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_signup)

        val etFullName = findViewById<TextInputEditText>(R.id.etFullName)
        val etNewEmail = findViewById<TextInputEditText>(R.id.etNewEmail)
        val etNewPassword = findViewById<TextInputEditText>(R.id.etNewPassword)
        val btnCreateAccount = findViewById<Button>(R.id.btnCreateAccount)
        val btnGoToLogin = findViewById<Button>(R.id.btnGoToLogin)

        btnCreateAccount.setOnClickListener {
            val name = etFullName.text.toString().trim()
            val email = etNewEmail.text.toString().trim()
            val password = etNewPassword.text.toString().trim()

            if (name.isNotEmpty() && email.isNotEmpty() && password.isNotEmpty()) {
                if (android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                    val db = DatabaseHelper(this)
                    val result = db.insertUser(email, password)
                    if (result != -1L) {
                        Toast.makeText(this, "Welcome $name! Account Created.", Toast.LENGTH_SHORT).show()
                        val intent = Intent(this, DashboardActivity::class.java)
                        startActivity(intent)
                        finish()
                    } else {
                        Toast.makeText(this, "Email already registered", Toast.LENGTH_SHORT).show()
                    }
                } else {
                    Toast.makeText(this, "Invalid email address", Toast.LENGTH_SHORT).show()
                }
            } else {
                Toast.makeText(this, "Please fill in all fields", Toast.LENGTH_SHORT).show()
            }
        }

        btnGoToLogin.setOnClickListener {
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
        }
    }
}
