package com.example.wegointprog

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInAccount
import com.google.android.gms.auth.api.signin.GoogleSignInClient
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.android.gms.common.api.ApiException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.firestore.FirebaseFirestore

class LoginActivity : AppCompatActivity() {

    private lateinit var emailContinueBtn: LinearLayout
    private lateinit var googleContinueBtn: LinearLayout
    private lateinit var adminSimpleBtn: LinearLayout
    private lateinit var privacyPolicyLink: TextView
    private lateinit var termsLink: TextView

    // Firebase
    private lateinit var auth: FirebaseAuth
    private lateinit var db: FirebaseFirestore
    private lateinit var googleSignInClient: GoogleSignInClient

    // Google Sign-In Launcher
    private lateinit var googleSignInLauncher: ActivityResultLauncher<Intent>

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)

        // Initialize Firebase
        auth = FirebaseAuth.getInstance()
        db = FirebaseFirestore.getInstance()

        if (auth.currentUser != null) {
            startActivity(Intent(this, DashboardActivity::class.java))
            finish()
            return
        }

        // Configure Google Sign-In - REMOVE setPrompt if causing issues
        val gso = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
            .requestIdToken(getString(R.string.default_web_client_id))
            .requestEmail()
            .build()  // Remove .setPrompt if it's causing errors

        googleSignInClient = GoogleSignIn.getClient(this, gso)

        // Register Google Sign-In launcher
        googleSignInLauncher = registerForActivityResult(
            ActivityResultContracts.StartActivityForResult()
        ) { result ->
            if (result.resultCode == RESULT_OK) {
                val task = GoogleSignIn.getSignedInAccountFromIntent(result.data)
                handleGoogleSignInResult(task)
            } else {
                Toast.makeText(this, "Google Sign-In cancelled", Toast.LENGTH_SHORT).show()
            }
        }

        // Initialize views
        emailContinueBtn = findViewById(R.id.btn_continue_email)
        googleContinueBtn = findViewById(R.id.btn_continue_google)
        adminSimpleBtn = findViewById(R.id.btn_admin_simple)
        privacyPolicyLink = findViewById(R.id.link_privacy_policy)
        termsLink = findViewById(R.id.link_terms)

        // Set click listeners
        emailContinueBtn.setOnClickListener {
            showEmailLoginDialog()
        }

        googleContinueBtn.setOnClickListener {
            signInWithGoogle()
        }

        adminSimpleBtn.setOnClickListener {
            showAdminLoginDialog()
        }

        privacyPolicyLink.setOnClickListener {
            showPolicyDialog(
                "Privacy Policy",
                "We respect your privacy. Your data is never sold.\n\nWe collect email and usage data to improve your experience."
            )
        }

        termsLink.setOnClickListener {
            showPolicyDialog(
                "Terms & Conditions",
                "By using Wego, you agree to our terms.\n\n1. You must be 18+ years old.\n2. Travel bookings are non-refundable.\n3. We are not liable for third-party services."
            )
        }
    }

    private fun signInWithGoogle() {
        // Force account picker by signing out first
        googleSignInClient.signOut().addOnCompleteListener {
            val signInIntent = googleSignInClient.signInIntent
            googleSignInLauncher.launch(signInIntent)
        }
    }

    private fun handleGoogleSignInResult(task: com.google.android.gms.tasks.Task<GoogleSignInAccount>) {
        try {
            val account = task.getResult(ApiException::class.java)
            firebaseAuthWithGoogle(account)
        } catch (e: ApiException) {
            Toast.makeText(this, "Google Sign-In failed: ${e.message}", Toast.LENGTH_LONG).show()
        }
    }

    private fun firebaseAuthWithGoogle(account: GoogleSignInAccount) {
        Toast.makeText(this, "Authenticating with Google...", Toast.LENGTH_SHORT).show()

        val credential = GoogleAuthProvider.getCredential(account.idToken, null)
        auth.signInWithCredential(credential)
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    val user = auth.currentUser
                    Toast.makeText(this, "Welcome, ${user?.displayName ?: user?.email}!", Toast.LENGTH_LONG).show()
                    saveGoogleUserToFirestore(user)
                    startActivity(Intent(this, DashboardActivity::class.java))
                    finish()
                } else {
                    Toast.makeText(this, "Authentication failed: ${task.exception?.message}", Toast.LENGTH_LONG).show()
                }
            }
    }

    private fun saveGoogleUserToFirestore(user: FirebaseUser?) {
        if (user == null) return

        val userData = hashMapOf(
            "email" to user.email,
            "name" to user.displayName,
            "photoUrl" to (user.photoUrl?.toString() ?: ""),
            "createdAt" to System.currentTimeMillis(),
            "isAdmin" to false
        )

        db.collection("users").document(user.uid)
            .set(userData)
            .addOnSuccessListener {
                Log.d("Firebase", "✅ Google user saved to Firestore")
            }
            .addOnFailureListener { e ->
                Log.e("Firebase", "❌ Failed to save user: ${e.message}")
            }
    }

    private fun showEmailLoginDialog() {
        val dialogView = layoutInflater.inflate(R.layout.dialog_email_login, null)
        val emailInput = dialogView.findViewById<EditText>(R.id.dialog_email_input)
        val passwordInput = dialogView.findViewById<EditText>(R.id.dialog_password_input)
        val forgotPasswordText = dialogView.findViewById<TextView>(R.id.tv_forgot_password)

        val dialog = AlertDialog.Builder(this)
            .setTitle("Sign in with Email")
            .setView(dialogView)
            .setPositiveButton("Login") { _, _ ->
                val email = emailInput.text.toString().trim()
                val password = passwordInput.text.toString().trim()

                if (email.isNotEmpty() && password.isNotEmpty()) {
                    loginWithEmail(email, password)
                } else {
                    Toast.makeText(this, "Please enter email and password", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("Cancel", null)
            .create()

        forgotPasswordText.setOnClickListener {
            dialog.dismiss()
            showForgotPasswordDialog()
        }

        dialog.show()
    }

    private fun showForgotPasswordDialog() {
        val dialogView = layoutInflater.inflate(R.layout.dialog_forgot_password, null)
        val emailInput = dialogView.findViewById<EditText>(R.id.dialog_forgot_email)

        AlertDialog.Builder(this)
            .setTitle("Reset Password")
            .setMessage("Enter your email address and we'll send you a password reset link.")
            .setView(dialogView)
            .setPositiveButton("Send Reset Link") { _, _ ->
                val email = emailInput.text.toString().trim()
                if (email.isNotEmpty()) {
                    sendPasswordResetEmail(email)
                } else {
                    Toast.makeText(this, "Please enter your email address", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun sendPasswordResetEmail(email: String) {
        Toast.makeText(this, "Sending reset link to $email...", Toast.LENGTH_SHORT).show()

        auth.sendPasswordResetEmail(email)
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    Toast.makeText(
                        this,
                        "✅ Password reset link sent to $email\nCheck your inbox.",
                        Toast.LENGTH_LONG
                    ).show()
                } else {
                    val errorMessage = task.exception?.message ?: "Failed to send reset email"
                    Toast.makeText(this, "❌ $errorMessage", Toast.LENGTH_LONG).show()
                }
            }
    }

    private fun loginWithEmail(email: String, password: String) {
        Toast.makeText(this, "Logging in...", Toast.LENGTH_SHORT).show()

        auth.signInWithEmailAndPassword(email, password)
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    val user = auth.currentUser
                    Toast.makeText(this, "Welcome back, ${user?.email}!", Toast.LENGTH_LONG).show()
                    saveUserToFirestore(user?.uid, email)
                    startActivity(Intent(this, DashboardActivity::class.java))
                    finish()
                } else {
                    val errorMessage = task.exception?.message ?: "Login failed"
                    Toast.makeText(this, errorMessage, Toast.LENGTH_LONG).show()
                    showRegisterDialog(email, password)
                }
            }
    }

    private fun showRegisterDialog(email: String, password: String) {
        AlertDialog.Builder(this)
            .setTitle("Create Account")
            .setMessage("No account found for $email. Would you like to create one?")
            .setPositiveButton("Create Account") { _, _ ->
                registerWithEmail(email, password)
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun registerWithEmail(email: String, password: String) {
        Toast.makeText(this, "Creating account...", Toast.LENGTH_SHORT).show()

        auth.createUserWithEmailAndPassword(email, password)
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    val user = auth.currentUser
                    Toast.makeText(this, "Account created! Welcome ${user?.email}!", Toast.LENGTH_LONG).show()
                    saveUserToFirestore(user?.uid, email)
                    startActivity(Intent(this, DashboardActivity::class.java))
                    finish()
                } else {
                    val errorMessage = task.exception?.message ?: "Registration failed"
                    Toast.makeText(this, errorMessage, Toast.LENGTH_LONG).show()
                }
            }
    }

    private fun saveUserToFirestore(userId: String?, email: String) {
        if (userId == null) return

        val userData = hashMapOf(
            "email" to email,
            "createdAt" to System.currentTimeMillis(),
            "isAdmin" to false
        )

        db.collection("users").document(userId)
            .set(userData)
            .addOnSuccessListener {
                Log.d("Firebase", "✅ User saved to Firestore")
            }
            .addOnFailureListener { e ->
                Log.e("Firebase", "❌ Failed to save user: ${e.message}")
            }
    }

    private fun showAdminLoginDialog() {
        val dialogView = layoutInflater.inflate(R.layout.dialog_admin_login, null)
        val usernameInput = dialogView.findViewById<EditText>(R.id.dialog_admin_username)
        val passwordInput = dialogView.findViewById<EditText>(R.id.dialog_admin_password)

        AlertDialog.Builder(this)
            .setTitle("Admin Login")
            .setView(dialogView)
            .setPositiveButton("Login") { _, _ ->
                val username = usernameInput.text.toString().trim()
                val password = passwordInput.text.toString().trim()

                if (username == "admin" && password == "admin123") {
                    Toast.makeText(this, "Admin login successful!", Toast.LENGTH_LONG).show()
                } else {
                    Toast.makeText(this, "Invalid admin credentials", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun showPolicyDialog(title: String, message: String) {
        AlertDialog.Builder(this)
            .setTitle(title)
            .setMessage(message)
            .setPositiveButton("Got it", null)
            .show()
    }
}