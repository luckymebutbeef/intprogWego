package com.example.wegointprog

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.bumptech.glide.Glide
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.firestore.FirebaseFirestore
import java.text.SimpleDateFormat
import java.util.Locale

class DashboardActivity : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth
    private lateinit var db: FirebaseFirestore
    private lateinit var welcomeText: TextView
    private lateinit var userEmailText: TextView
    private lateinit var userAvatar: ImageView
    private lateinit var logoutBtn: ImageView

    // Bottom Navigation Views
    private lateinit var navHome: LinearLayout
    private lateinit var navExplore: LinearLayout
    private lateinit var navTrips: LinearLayout
    private lateinit var navNews: LinearLayout
    private lateinit var navAccount: LinearLayout

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_dashboard)

        auth = FirebaseAuth.getInstance()
        db = FirebaseFirestore.getInstance()

        welcomeText = findViewById(R.id.welcomeText)
        userEmailText = findViewById(R.id.userEmailText)
        userAvatar = findViewById(R.id.userAvatar)
        logoutBtn = findViewById(R.id.btn_logout)

        // Initialize Bottom Navigation
        navHome = findViewById(R.id.nav_home)
        navExplore = findViewById(R.id.nav_explore)
        navTrips = findViewById(R.id.nav_trips)
        navNews = findViewById(R.id.nav_news)
        navAccount = findViewById(R.id.nav_account)

        // Get current logged in user
        val currentUser = auth.currentUser

        if (currentUser == null) {
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
            return
        }

        // Display user info based on login type
        displayUserInfo(currentUser)

        // Setup all clicks
        setupCardClicks()
        setupBottomNavigation()

        // Logout button with confirmation
        logoutBtn.setOnClickListener {
            showLogoutConfirmationDialog()
        }
    }

    private fun displayUserInfo(user: FirebaseUser) {
        // Check if user logged in with Google
        val isGoogleUser = user.providerData.any { it.providerId == "google.com" }

        // Set welcome message with name or email
        val displayName = when {
            !user.displayName.isNullOrEmpty() -> user.displayName
            else -> user.email?.split("@")?.first() ?: "Traveler"
        }
        welcomeText.text = "Welcome back, $displayName!"

        // Set email
        userEmailText.text = user.email ?: "No email"

        // Set avatar/photo for Google users
        if (isGoogleUser && user.photoUrl != null) {
            loadUserAvatar(user.photoUrl)
        } else {
            // Set default avatar for email users
            userAvatar.setImageResource(R.drawable.ic_account_default)
        }

        // Show login method toast
        val loginMethod = if (isGoogleUser) "Google Account" else "Email Account"
        Toast.makeText(this, "Logged in with: $loginMethod", Toast.LENGTH_SHORT).show()
    }

    private fun loadUserAvatar(photoUrl: Uri?) {
        try {
            Glide.with(this)
                .load(photoUrl)
                .circleCrop()
                .placeholder(R.drawable.ic_account_default)
                .error(R.drawable.ic_account_default)
                .into(userAvatar)
        } catch (e: Exception) {
            userAvatar.setImageResource(R.drawable.ic_account_default)
        }
    }

    private fun showLogoutConfirmationDialog() {
        AlertDialog.Builder(this)
            .setTitle("Logout")
            .setMessage("Are you sure you want to logout?")
            .setPositiveButton("Yes") { _, _ ->
                auth.signOut()
                Toast.makeText(this, "Logged out successfully", Toast.LENGTH_SHORT).show()
                startActivity(Intent(this, LoginActivity::class.java))
                finish()
            }
            .setNegativeButton("No", null)
            .show()
    }

    private fun showAccountDetailsDialog() {
        val currentUser = auth.currentUser ?: return

        val isGoogleUser = currentUser.providerData.any { it.providerId == "google.com" }
        val loginMethod = if (isGoogleUser) "Google Sign-In" else "Email/Password"

        val name = currentUser.displayName ?: "Not set"
        val email = currentUser.email ?: "Not set"
        val userId = currentUser.uid
        val createdAt = currentUser.metadata?.creationTimestamp?.let {
            SimpleDateFormat("MMM dd, yyyy hh:mm a", Locale.getDefault()).format(it)
        } ?: "Unknown"

        val message = """
            ┌─────────────────────────┐
            │     ACCOUNT DETAILS      │
            └─────────────────────────┘
            
            👤 Name: $name
            📧 Email: $email
            🔐 Login: $loginMethod
            🆔 User ID: ${userId.take(8)}...
            📅 Joined: $createdAt
            
            ${if (isGoogleUser) "✓ Google account connected" else "✓ Email account"}
        """.trimIndent()

        AlertDialog.Builder(this)
            .setTitle("Account Information")
            .setMessage(message)
            .setPositiveButton("OK", null)
            .setNeutralButton("View Profile") { _, _ ->
                showProfileOptions()
            }
            .show()
    }

    private fun showProfileOptions() {
        val currentUser = auth.currentUser ?: return

        val options = mutableListOf<String>()
        if (!currentUser.displayName.isNullOrEmpty()) {
            options.add("Name: ${currentUser.displayName}")
        }
        options.add("Email: ${currentUser.email}")
        options.add("Account Type: ${if (currentUser.providerData.any { it.providerId == "google.com" }) "Google" else "Email"}")

        AlertDialog.Builder(this)
            .setTitle("Profile Information")
            .setItems(options.toTypedArray()) { _, _ ->
                // Just show info, no action yet
            }
            .setNegativeButton("Close", null)
            .show()
    }

    private fun setupBottomNavigation() {
        navHome.setOnClickListener {
            // Already on home
            Toast.makeText(this, "You are already on Home", Toast.LENGTH_SHORT).show()
        }

        navExplore.setOnClickListener {
            startActivity(Intent(this, ExploreActivity::class.java))
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)
        }

        navTrips.setOnClickListener {
            startActivity(Intent(this, MyTripsActivity::class.java))
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)
        }

        navNews.setOnClickListener {
            startActivity(Intent(this, NewsActivity::class.java))
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)
        }

        navAccount.setOnClickListener {
            startActivity(Intent(this, AccountActivity::class.java))
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)
        }
    }

    private fun highlightNavItem(selectedNav: LinearLayout) {
        resetNavColors()

        val imageView = selectedNav.getChildAt(0) as ImageView
        val textView = selectedNav.getChildAt(1) as TextView
        imageView.setColorFilter(getColor(R.color.primary_text))
        textView.setTextColor(getColor(R.color.primary_text))
    }

    private fun resetNavColors() {
        val navItems = listOf(navHome, navExplore, navTrips, navNews, navAccount)
        for (nav in navItems) {
            val imageView = nav.getChildAt(0) as ImageView
            val textView = nav.getChildAt(1) as TextView
            imageView.setColorFilter(getColor(R.color.hint_text))
            textView.setTextColor(getColor(R.color.hint_text))
        }
    }

    private fun setupCardClicks() {
        findViewById<LinearLayout>(R.id.card_flights).setOnClickListener {
            Toast.makeText(this, "Flights coming soon!", Toast.LENGTH_SHORT).show()
        }

        findViewById<LinearLayout>(R.id.card_hotels).setOnClickListener {
            Toast.makeText(this, "Hotels coming soon!", Toast.LENGTH_SHORT).show()
        }

        findViewById<LinearLayout>(R.id.card_car_rentals).setOnClickListener {
            Toast.makeText(this, "Opening Car Rentals...", Toast.LENGTH_SHORT).show()
            startActivity(Intent(this, CarRentalActivity::class.java))
        }

        findViewById<LinearLayout>(R.id.card_attractions).setOnClickListener {
            Toast.makeText(this, "Attractions coming soon!", Toast.LENGTH_SHORT).show()
        }

        findViewById<LinearLayout>(R.id.card_evisa).setOnClickListener {
            Toast.makeText(this, "e-Visa coming soon!", Toast.LENGTH_SHORT).show()
        }

        findViewById<LinearLayout>(R.id.card_airport).setOnClickListener {
            Toast.makeText(this, "Airport Transfers coming soon!", Toast.LENGTH_SHORT).show()
        }

        findViewById<LinearLayout>(R.id.card_esim).setOnClickListener {
            Toast.makeText(this, "eSIM coming soon!", Toast.LENGTH_SHORT).show()
        }
    }
}