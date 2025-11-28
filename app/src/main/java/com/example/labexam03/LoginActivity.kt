package com.example.labexam03

import android.content.Intent
import android.os.Bundle
import android.widget.EditText
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import com.example.labexam03.data.UserPrefs

class LoginActivity : AppCompatActivity() {

    private lateinit var prefs: UserPrefs

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.login)

        prefs = UserPrefs(this)



        val etEmail = findViewById<EditText>(R.id.Email)
        val etPass  = findViewById<EditText>(R.id.Password)

        // LOGIN
        findViewById<android.view.View>(R.id.Login).setOnClickListener {
            val email = etEmail.text.toString().trim()
            val pass  = etPass.text.toString()

            if (email.isEmpty() || pass.isEmpty()) {
                Toast.makeText(this, "Enter email and password", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (!prefs.hasUser()) {
                Toast.makeText(this, "No account yet. Please Sign Up.", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (prefs.validate(email, pass)) {
                prefs.setLoggedIn(true)
                Toast.makeText(this, "Welcome!", Toast.LENGTH_SHORT).show()
                startActivity(
                    Intent(this, HomeActivity::class.java)
                        .addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK)
                )
                finish()
            } else {
                Toast.makeText(this, "Incorrect email or password", Toast.LENGTH_SHORT).show()
            }
        }

        // GO TO SIGNUP
        findViewById<android.view.View>(R.id.Signup).setOnClickListener {
            startActivity(Intent(this, SignupActivity::class.java))
        }
    }
}
