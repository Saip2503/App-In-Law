package com.example.legalaidchatbot

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class AuthActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_auth)

        val btnLogin = findViewById<Button>(R.id.btn_login)
        val btnSignup = findViewById<Button>(R.id.btn_signup)
        val tvAnonymous = findViewById<TextView>(R.id.tv_anonymous_signin)
        // You would also get the EditTexts here:
        // val etEmail = findViewById<EditText>(R.id.et_email) 

        // Placeholder logic for navigation
        val navigateToMain = {
            val intent = Intent(this, MainActivity::class.java) // MainActivity is your main app shell
            startActivity(intent)
            finish()
        }

        btnLogin.setOnClickListener {
            // Placeholder: Perform Firebase login
            Toast.makeText(this, "Logging In...", Toast.LENGTH_SHORT).show()
            // Assume success:
            navigateToMain()
        }

        btnSignup.setOnClickListener {
            // Placeholder: Navigate to a dedicated signup page or switch views
            Toast.makeText(this, "Navigating to Signup...", Toast.LENGTH_SHORT).show()
            // For now, let's just log in anonymously
            navigateToMain() 
        }

        tvAnonymous.setOnClickListener {
            // Critical feature: Anonymous sign-in for immediate help
            Toast.makeText(this, "Signing in anonymously for immediate assistance.", Toast.LENGTH_LONG).show()
            // Placeholder: Perform anonymous Firebase sign-in
            navigateToMain()
        }

        // Add listeners for Google Sign In and Forgot Password as needed.
    }
}