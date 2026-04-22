package com.example.wegointprog

import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class MyTripsActivity : AppCompatActivity() {

    private lateinit var backBtn: Button
    private lateinit var titleText: TextView
    private lateinit var tripsText: TextView
    private lateinit var auth: FirebaseAuth
    private lateinit var db: FirebaseFirestore

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_my_trips)

        auth = FirebaseAuth.getInstance()
        db = FirebaseFirestore.getInstance()

        backBtn = findViewById(R.id.btn_back)
        titleText = findViewById(R.id.tv_title)
        tripsText = findViewById(R.id.tv_trips_info)

        titleText.text = "My Trips"

        backBtn.setOnClickListener {
            finish()
        }

        loadUserTrips()
    }

    private fun loadUserTrips() {
        val userId = auth.currentUser?.uid
        if (userId != null) {
            db.collection("car_rental_searches")
                .whereEqualTo("userId", userId)
                .get()
                .addOnSuccessListener { documents ->
                    if (documents.isEmpty) {
                        tripsText.text = "No trips yet.\n\nBook a car rental to see your trips here!"
                    } else {
                        tripsText.text = "You have ${documents.size()} trip(s) saved.\n\nClick on a trip to view details."
                    }
                }
                .addOnFailureListener {
                    tripsText.text = "Unable to load trips. Please try again."
                }
        } else {
            tripsText.text = "Please login to view your trips."
        }
    }
}