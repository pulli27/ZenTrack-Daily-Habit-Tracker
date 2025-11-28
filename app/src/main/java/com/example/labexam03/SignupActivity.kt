package com.example.labexam03

import android.content.Intent
import android.os.Bundle
import android.widget.EditText
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import com.example.labexam03.data.UserPrefs

class SignupActivity : AppCompatActivity() {

    private lateinit var prefs: UserPrefs

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.signup)

        prefs = UserPrefs(this)

        val etName = findViewById<EditText>(R.id.nEmail)   // Name
        val etEmail= findViewById<EditText>(R.id.Email)
        val etPass = findViewById<EditText>(R.id.enterPassword)
        val etPass2= findViewById<EditText>(R.id.Password)

        // CREATE ACCOUNT
        findViewById<android.view.View>(R.id.bLogin).setOnClickListener {
            val name  = etName.text.toString().trim()
            val email = etEmail.text.toString().trim()
            val p1    = etPass.text.toString()
            val p2    = etPass2.text.toString()

            if (name.isEmpty() || email.isEmpty() || p1.isEmpty() || p2.isEmpty()) {
                Toast.makeText(this, "Fill all fields", Toast.LENGTH_SHORT).show(); return@setOnClickListener
            }
            if (p1.length < 6) {
                Toast.makeText(this, "Password must be at least 6 chars", Toast.LENGTH_SHORT).show(); return@setOnClickListener
            }
            if (p1 != p2) {
                Toast.makeText(this, "Passwords do not match", Toast.LENGTH_SHORT).show(); return@setOnClickListener
            }

            // Save user locally
            prefs.saveUser(name, email, p1)

            // Do NOT set logged in here (so we return to the Login page)
            // prefs.setLoggedIn(true)

            Toast.makeText(this, "Account created! Please log in.", Toast.LENGTH_SHORT).show()

            // Go to Login and clear Signup from back stack
            startActivity(
                Intent(this, LoginActivity::class.java)
                    .addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK)
            )
            finish()
        }
    }
}
