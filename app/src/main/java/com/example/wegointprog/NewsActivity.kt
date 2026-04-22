package com.example.wegointprog

import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class NewsActivity : AppCompatActivity() {

    private lateinit var backBtn: Button
    private lateinit var titleText: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_news)

        backBtn = findViewById(R.id.btn_back)
        titleText = findViewById(R.id.tv_title)

        titleText.text = "Travel News & Updates"

        backBtn.setOnClickListener {
            finish()
        }

        // Sample news items
        setupNewsItems()
    }

    private fun setupNewsItems() {
        Toast.makeText(this, "Latest travel news and offers!", Toast.LENGTH_SHORT).show()
    }
}