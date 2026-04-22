package com.example.wegointprog

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth

class SplashActivity : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_splash)

        auth = FirebaseAuth.getInstance()

        Handler(Looper.getMainLooper()).postDelayed({
            checkLoggedInUser()
        }, 2000)
    }

    private fun checkLoggedInUser() {
        val currentUser = auth.currentUser

        if (currentUser != null) {
            // User is already logged in
            val loginType = if (currentUser.providerData.any { it.providerId == "google.com" }) {
                "Google"
            } else {
                "Email"
            }
            val userInfo = currentUser.displayName ?: currentUser.email ?: "User"

            Log.d("SESSION", "Already logged in: $userInfo ($loginType)")
            Toast.makeText(this, "Welcome back, $userInfo!", Toast.LENGTH_SHORT).show()

            startActivity(Intent(this, DashboardActivity::class.java))
            finish()
        } else {
            // No user logged in
            Log.d("SESSION", "No user logged in")
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
        }
    }
}