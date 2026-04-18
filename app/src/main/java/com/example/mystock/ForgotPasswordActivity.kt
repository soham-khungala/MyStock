package com.example.mystock

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch

class ForgotPasswordActivity : AppCompatActivity() {

    private lateinit var db: AppDatabase

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_forgot_password)

        db = AppDatabase.getDatabase(this)

        val etUsername = findViewById<EditText>(R.id.etForgotUsername)
        val etNewPassword = findViewById<EditText>(R.id.etNewPassword)
        val btnReset = findViewById<Button>(R.id.btnResetPassword)
        val txtBackToLogin = findViewById<TextView>(R.id.txtBackToLogin)

        btnReset.setOnClickListener {
            val username = etUsername.text.toString().trim()
            val newPassword = etNewPassword.text.toString().trim()

            if (username.isNotEmpty() && newPassword.isNotEmpty()) {
                lifecycleScope.launch {
                    val user = db.userDao().getUserByUsername(username)
                    if (user != null) {
                        val updatedUser = user.copy(password = newPassword)
                        db.userDao().updateUser(updatedUser)
                        Toast.makeText(this@ForgotPasswordActivity, "Password Updated Successfully", Toast.LENGTH_SHORT).show()
                        finish() // Go back to login
                    } else {
                        Toast.makeText(this@ForgotPasswordActivity, "User not found", Toast.LENGTH_SHORT).show()
                    }
                }
            } else {
                Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show()
            }
        }

        txtBackToLogin.setOnClickListener {
            finish()
        }
    }
}