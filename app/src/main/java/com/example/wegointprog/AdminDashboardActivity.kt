package com.example.wegointprog

import android.graphics.Color
import android.os.Bundle
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class AdminDashboardActivity : AppCompatActivity() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var logoutBtn: Button
    private lateinit var adminNameText: TextView
    private lateinit var totalText: TextView
    private lateinit var pendingText: TextView
    private lateinit var approvedText: TextView

    // Sample booking data
    private val bookings = mutableListOf(
        Booking("B001", "John Doe", "New York", "London", "2024-05-20", "Pending"),
        Booking("B002", "Jane Smith", "Paris", "Tokyo", "2024-05-21", "Pending"),
        Booking("B003", "Mike Johnson", "Dubai", "Singapore", "2024-05-22", "Approved"),
        Booking("B004", "Sarah Wilson", "Sydney", "Los Angeles", "2024-05-23", "Pending"),
        Booking("B005", "David Brown", "Berlin", "Rome", "2024-05-24", "Pending")
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_admin_dashboard)

        recyclerView = findViewById(R.id.recyclerViewBookings)
        logoutBtn = findViewById(R.id.btnLogout)
        adminNameText = findViewById(R.id.adminNameText)
        totalText = findViewById(R.id.totalText)
        pendingText = findViewById(R.id.pendingText)
        approvedText = findViewById(R.id.approvedText)

        adminNameText.text = "Welcome, Admin"

        setupRecyclerView()
        updateStats()

        logoutBtn.setOnClickListener {
            finish()
        }
    }

    private fun setupRecyclerView() {
        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.adapter = BookingAdapter(bookings) { booking ->
            showApprovalDialog(booking)
        }
    }

    private fun updateStats() {
        val total = bookings.size
        val pending = bookings.count { it.status == "Pending" }
        val approved = bookings.count { it.status == "Approved" }

        totalText.text = "Total: $total"
        pendingText.text = "Pending: $pending"
        approvedText.text = "Approved: $approved"
    }

    private fun showApprovalDialog(booking: Booking) {
        AlertDialog.Builder(this)
            .setTitle("Approve Booking")
            .setMessage("Approve booking for ${booking.passengerName}?\nFrom: ${booking.from}\nTo: ${booking.to}\nDate: ${booking.date}")
            .setPositiveButton("Approve") { _, _ ->
                booking.status = "Approved"
                val position = bookings.indexOf(booking)
                recyclerView.adapter?.notifyItemChanged(position)
                updateStats()
                Toast.makeText(this, "Booking ${booking.id} approved!", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton("Reject") { _, _ ->
                booking.status = "Rejected"
                val position = bookings.indexOf(booking)
                recyclerView.adapter?.notifyItemChanged(position)
                updateStats()
                Toast.makeText(this, "Booking ${booking.id} rejected", Toast.LENGTH_SHORT).show()
            }
            .setNeutralButton("Cancel", null)
            .show()
    }

    data class Booking(
        val id: String,
        val passengerName: String,
        val from: String,
        val to: String,
        val date: String,
        var status: String
    )

    inner class BookingAdapter(
        private val bookings: List<Booking>,
        private val onItemClick: (Booking) -> Unit
    ) : RecyclerView.Adapter<BookingAdapter.BookingViewHolder>() {

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): BookingViewHolder {
            val view = layoutInflater.inflate(R.layout.item_booking, parent, false)
            return BookingViewHolder(view)
        }

        override fun onBindViewHolder(holder: BookingViewHolder, position: Int) {
            holder.bind(bookings[position])
        }

        override fun getItemCount() = bookings.size

        inner class BookingViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
            private val bookingIdText: TextView = itemView.findViewById(R.id.bookingIdText)
            private val passengerNameText: TextView = itemView.findViewById(R.id.passengerNameText)
            private val routeText: TextView = itemView.findViewById(R.id.routeText)
            private val dateText: TextView = itemView.findViewById(R.id.dateText)
            private val statusText: TextView = itemView.findViewById(R.id.statusText)
            private val approveBtn: Button = itemView.findViewById(R.id.approveBtn)

            fun bind(booking: Booking) {
                bookingIdText.text = "Booking ID: ${booking.id}"
                passengerNameText.text = "Passenger: ${booking.passengerName}"
                routeText.text = "${booking.from} → ${booking.to}"
                dateText.text = "Date: ${booking.date}"
                statusText.text = "Status: ${booking.status}"

                when (booking.status) {
                    "Approved" -> statusText.setTextColor(Color.parseColor("#4CAF50"))
                    "Rejected" -> statusText.setTextColor(Color.parseColor("#F44336"))
                    else -> statusText.setTextColor(Color.parseColor("#FF9800"))
                }

                if (booking.status == "Pending") {
                    approveBtn.visibility = View.VISIBLE
                    approveBtn.setOnClickListener {
                        onItemClick(booking)
                    }
                } else {
                    approveBtn.visibility = View.GONE
                }
            }
        }
    }
}