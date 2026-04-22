package com.example.wegointprog

import android.os.Bundle
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import com.google.firebase.auth.FirebaseAuth

class AccountActivity : AppCompatActivity() {

    private lateinit var backBtn: Button
    private lateinit var userNameText: TextView
    private lateinit var userEmailText: TextView

    // Menu items
    private lateinit var menuProfile: LinearLayout
    private lateinit var menuPersonalInfo: LinearLayout
    private lateinit var menuVouchers: LinearLayout
    private lateinit var menuPaymentMethod: LinearLayout
    private lateinit var menuAddTraveller: LinearLayout
    private lateinit var menuWegoPro: LinearLayout
    private lateinit var menuLanguage: LinearLayout
    private lateinit var menuCurrency: LinearLayout
    private lateinit var menuRegion: LinearLayout
    private lateinit var menuDisplay: LinearLayout
    private lateinit var menuNotifications: LinearLayout
    private lateinit var menuAccountSecurity: LinearLayout
    private lateinit var menuHelpCenter: LinearLayout
    private lateinit var menuContactUs: LinearLayout
    private lateinit var menuLogout: LinearLayout
    private lateinit var versionText: TextView

    private lateinit var auth: FirebaseAuth

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_account)

        auth = FirebaseAuth.getInstance()

        initViews()
        setupUserInfo()
        setupClickListeners()
    }

    private fun initViews() {
        backBtn = findViewById(R.id.btn_back)
        userNameText = findViewById(R.id.tv_user_name)
        userEmailText = findViewById(R.id.tv_user_email)

        // Menu items
        menuProfile = findViewById(R.id.menu_profile)
        menuPersonalInfo = findViewById(R.id.menu_personal_info)
        menuVouchers = findViewById(R.id.menu_vouchers)
        menuPaymentMethod = findViewById(R.id.menu_payment_method)
        menuAddTraveller = findViewById(R.id.menu_add_traveller)
        menuWegoPro = findViewById(R.id.menu_wego_pro)
        menuLanguage = findViewById(R.id.menu_language)
        menuCurrency = findViewById(R.id.menu_currency)
        menuRegion = findViewById(R.id.menu_region)
        menuDisplay = findViewById(R.id.menu_display)
        menuNotifications = findViewById(R.id.menu_notifications)
        menuAccountSecurity = findViewById(R.id.menu_account_security)
        menuHelpCenter = findViewById(R.id.menu_help_center)
        menuContactUs = findViewById(R.id.menu_contact_us)
        menuLogout = findViewById(R.id.menu_logout)
        versionText = findViewById(R.id.tv_version)

        // Set version
        versionText.text = "Version: 1.0.0"
    }

    private fun setupUserInfo() {
        val currentUser = auth.currentUser
        if (currentUser != null) {
            val name = currentUser.displayName ?: currentUser.email?.split("@")?.first() ?: "Traveler"
            userNameText.text = "Hi, $name!"
            userEmailText.text = currentUser.email ?: "user@example.com"
        }
    }

    private fun setupClickListeners() {
        backBtn.setOnClickListener {
            finish()
        }

        // Profile Section
        menuProfile.setOnClickListener {
            showComingSoon("Profile Setup")
        }

        menuPersonalInfo.setOnClickListener {
            showComingSoon("Personal Info")
        }

        menuVouchers.setOnClickListener {
            showComingSoon("Vouchers")
        }

        menuPaymentMethod.setOnClickListener {
            showPaymentMethodDialog()
        }

        menuAddTraveller.setOnClickListener {
            showComingSoon("Add/Edit Traveller")
        }

        // Business Travel
        menuWegoPro.setOnClickListener {
            showWegoProDialog()
        }

        // Settings
        menuLanguage.setOnClickListener {
            showLanguageDialog()
        }

        menuCurrency.setOnClickListener {
            showCurrencyDialog()
        }

        menuRegion.setOnClickListener {
            showRegionDialog()
        }

        menuDisplay.setOnClickListener {
            showDisplayDialog()
        }

        menuNotifications.setOnClickListener {
            showComingSoon("Notifications")
        }

        menuAccountSecurity.setOnClickListener {
            showComingSoon("Account & Security")
        }

        // Help
        menuHelpCenter.setOnClickListener {
            showComingSoon("Help Center")
        }

        menuContactUs.setOnClickListener {
            showContactUsDialog()
        }

        // Logout
        menuLogout.setOnClickListener {
            showLogoutDialog()
        }
    }

    private fun showPaymentMethodDialog() {
        val methods = arrayOf("Credit Card", "Debit Card", "GCash", "PayMaya", "Cash")
        AlertDialog.Builder(this)
            .setTitle("Preferred Payment Method")
            .setItems(methods) { _, which ->
                Toast.makeText(this, "Selected: ${methods[which]}", Toast.LENGTH_SHORT).show()
            }
            .show()
    }

    private fun showLanguageDialog() {
        val languages = arrayOf("English", "Filipino", "Japanese", "Korean", "Chinese")
        AlertDialog.Builder(this)
            .setTitle("Language")
            .setItems(languages) { _, which ->
                Toast.makeText(this, "Language: ${languages[which]}", Toast.LENGTH_SHORT).show()
            }
            .show()
    }

    private fun showCurrencyDialog() {
        val currencies = arrayOf("PHP (₱)", "USD ($)", "EUR (€)", "JPY (¥)", "SGD (S$)")
        AlertDialog.Builder(this)
            .setTitle("Currency")
            .setItems(currencies) { _, which ->
                Toast.makeText(this, "Currency: ${currencies[which]}", Toast.LENGTH_SHORT).show()
            }
            .show()
    }

    private fun showRegionDialog() {
        val regions = arrayOf("Philippines", "USA", "Japan", "Singapore", "Thailand", "Vietnam")
        AlertDialog.Builder(this)
            .setTitle("Region")
            .setItems(regions) { _, which ->
                Toast.makeText(this, "Region: ${regions[which]}", Toast.LENGTH_SHORT).show()
            }
            .show()
    }

    private fun showDisplayDialog() {
        val modes = arrayOf("Light", "Dark", "Auto")
        AlertDialog.Builder(this)
            .setTitle("Display Mode")
            .setItems(modes) { _, which ->
                when (which) {
                    0 -> AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO)
                    1 -> AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES)
                    2 -> AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM)
                }
                Toast.makeText(this, "Display: ${modes[which]}", Toast.LENGTH_SHORT).show()
            }
            .show()
    }

    private fun showWegoProDialog() {
        AlertDialog.Builder(this)
            .setTitle("WegoPro")
            .setMessage("Sign up for free on WegoPro and enjoy exclusive savings on your corporate travel plans!")
            .setPositiveButton("Sign Up") { _, _ ->
                Toast.makeText(this, "WegoPro feature coming soon!", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton("Maybe Later", null)
            .show()
    }

    private fun showContactUsDialog() {
        AlertDialog.Builder(this)
            .setTitle("Contact Us")
            .setMessage("Email: support@wego.com\n\nHotline: +63 2 1234 5678\n\n24/7 Customer Support")
            .setPositiveButton("OK", null)
            .show()
    }

    private fun showComingSoon(feature: String) {
        Toast.makeText(this, "$feature feature coming soon!", Toast.LENGTH_SHORT).show()
    }

    private fun showLogoutDialog() {
        AlertDialog.Builder(this)
            .setTitle("Logout")
            .setMessage("Are you sure you want to logout?")
            .setPositiveButton("Yes") { _, _ ->
                auth.signOut()
                Toast.makeText(this, "Logged out successfully", Toast.LENGTH_SHORT).show()
                val intent = android.content.Intent(this, LoginActivity::class.java)
                intent.flags = android.content.Intent.FLAG_ACTIVITY_NEW_TASK or android.content.Intent.FLAG_ACTIVITY_CLEAR_TASK
                startActivity(intent)
                finish()
            }
            .setNegativeButton("No", null)
            .show()
    }
}