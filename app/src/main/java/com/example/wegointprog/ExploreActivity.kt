package com.example.wegointprog

import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class ExploreActivity : AppCompatActivity() {

    private lateinit var backBtn: Button
    private lateinit var titleText: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_explore)

        backBtn = findViewById(R.id.btn_back)
        titleText = findViewById(R.id.tv_title)

        titleText.text = "Explore Destinations"

        backBtn.setOnClickListener {
            finish()
        }

        // Sample destinations
        setupDestinationCards()
    }

    private fun setupDestinationCards() {
        // You can add click listeners for destination cards here
        Toast.makeText(this, "Discover amazing destinations!", Toast.LENGTH_SHORT).show()
    }
}