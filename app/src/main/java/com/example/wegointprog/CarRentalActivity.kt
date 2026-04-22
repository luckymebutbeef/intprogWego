package com.example.wegointprog

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.os.Bundle
import android.widget.Button
import android.widget.CheckBox
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import java.util.Calendar

class CarRentalActivity : AppCompatActivity() {

    private var auth: FirebaseAuth? = null
    private var db: FirebaseFirestore? = null

    // Views
    private lateinit var backBtn: Button
    private lateinit var cbDifferentLocation: CheckBox
    private lateinit var layoutDropoff: LinearLayout
    private lateinit var etPickupLocation: EditText
    private lateinit var etDropoffLocation: EditText
    private lateinit var tvPickupDate: TextView
    private lateinit var tvPickupTime: TextView
    private lateinit var tvDropoffDate: TextView
    private lateinit var tvDropoffTime: TextView
    private lateinit var cbAgeConfirm: CheckBox
    private lateinit var tvCountry: TextView
    private lateinit var searchBtn: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_car_rental)

        // Initialize Firebase
        auth = FirebaseAuth.getInstance()
        db = FirebaseFirestore.getInstance()

        initViews()
        setupClickListeners()
        setDefaultDates()
    }

    private fun initViews() {
        backBtn = findViewById(R.id.btn_back)
        cbDifferentLocation = findViewById(R.id.cb_different_location)
        layoutDropoff = findViewById(R.id.layout_dropoff)
        etPickupLocation = findViewById(R.id.et_pickup_location)
        etDropoffLocation = findViewById(R.id.et_dropoff_location)
        tvPickupDate = findViewById(R.id.tv_pickup_date)
        tvPickupTime = findViewById(R.id.tv_pickup_time)
        tvDropoffDate = findViewById(R.id.tv_dropoff_date)
        tvDropoffTime = findViewById(R.id.tv_dropoff_time)
        cbAgeConfirm = findViewById(R.id.cb_age_confirm)
        tvCountry = findViewById(R.id.tv_country)
        searchBtn = findViewById(R.id.btn_search_cars)
    }

    private fun setupClickListeners() {
        backBtn.setOnClickListener {
            finish()
        }

        cbDifferentLocation.setOnCheckedChangeListener { _, isChecked ->
            etDropoffLocation.isEnabled = isChecked
            if (!isChecked) {
                etDropoffLocation.setText("Same as pick-up")
            } else {
                etDropoffLocation.setText("")
                etDropoffLocation.hint = "Search for drop-off location..."
            }
        }

        etPickupLocation.setOnClickListener {
            showLocationDialog(etPickupLocation)
        }

        etDropoffLocation.setOnClickListener {
            if (cbDifferentLocation.isChecked) {
                showLocationDialog(etDropoffLocation)
            }
        }

        tvPickupDate.setOnClickListener {
            showDatePicker { date ->
                tvPickupDate.text = date
            }
        }

        tvPickupTime.setOnClickListener {
            showTimePicker { time ->
                tvPickupTime.text = time
            }
        }

        tvDropoffDate.setOnClickListener {
            showDatePicker { date ->
                tvDropoffDate.text = date
            }
        }

        tvDropoffTime.setOnClickListener {
            showTimePicker { time ->
                tvDropoffTime.text = time
            }
        }

        tvCountry.setOnClickListener {
            showCountryDialog()
        }

        searchBtn.setOnClickListener {
            performSearch()
        }
    }

    private fun showLocationDialog(editText: EditText) {
        val locations = listOf(
            "Cebu City, Cebu",
            "Mactan-Cebu International Airport",
            "SM City Cebu",
            "Ayala Center Cebu",
            "IT Park, Cebu",
            "Magellan's Cross, Cebu",
            "Basilica Minore del Santo Niño, Cebu",
            "Fort San Pedro, Cebu",
            "Temple of Leah, Cebu",
            "Taoist Temple, Cebu",
            "Sirao Flower Garden, Cebu",
            "Tops Lookout, Busay",
            "Cebu Ocean Park",
            "Mactan Shrine, Lapu-Lapu",
            "10,000 Roses Cafe, Cordova",
            "CCLEX, Cebu-Cordova",
            "Oslob Whale Shark Watching",
            "Kawasan Falls, Badian",
            "Moalboal, Cebu",
            "Bantayan Island",
            "Malapascua Island",
            "Camotes Island",
            "Osmeña Peak, Dalaguete",
            "Simala Shrine, Sibonga",
            "Sumilon Island, Oslob"
        )

        AlertDialog.Builder(this)
            .setTitle("Select Location")
            .setItems(locations.toTypedArray()) { _, which ->
                editText.setText(locations[which])
            }
            .show()
    }

    private fun showDatePicker(onDateSelected: (String) -> Unit) {
        val calendar = Calendar.getInstance()
        val year = calendar.get(Calendar.YEAR)
        val month = calendar.get(Calendar.MONTH)
        val day = calendar.get(Calendar.DAY_OF_MONTH)

        DatePickerDialog(this, { _, selectedYear, selectedMonth, selectedDay ->
            val monthNames = arrayOf("Jan", "Feb", "Mar", "Apr", "May", "Jun",
                "Jul", "Aug", "Sep", "Oct", "Nov", "Dec")
            val date = "${monthNames[selectedMonth]} $selectedDay"
            onDateSelected(date)
        }, year, month, day).show()
    }

    private fun showTimePicker(onTimeSelected: (String) -> Unit) {
        val calendar = Calendar.getInstance()
        val hour = calendar.get(Calendar.HOUR_OF_DAY)
        val minute = calendar.get(Calendar.MINUTE)

        TimePickerDialog(this, { _, selectedHour, selectedMinute ->
            val time = String.format("%02d:%02d", selectedHour, selectedMinute)
            onTimeSelected(time)
        }, hour, minute, true).show()
    }

    private fun showCountryDialog() {
        val countries = listOf(
            "Philippines",
            "USA",
            "Japan",
            "Singapore",
            "Thailand",
            "Vietnam",
            "Malaysia",
            "South Korea",
            "Australia",
            "Canada"
        )

        AlertDialog.Builder(this)
            .setTitle("Select Country")
            .setItems(countries.toTypedArray()) { _, which ->
                tvCountry.text = countries[which]
            }
            .show()
    }

    private fun setDefaultDates() {
        val calendar = Calendar.getInstance()
        val monthNames = arrayOf("Jan", "Feb", "Mar", "Apr", "May", "Jun",
            "Jul", "Aug", "Sep", "Oct", "Nov", "Dec")
        val dayOfWeek = calendar.get(Calendar.DAY_OF_WEEK)
        val dayOfMonth = calendar.get(Calendar.DAY_OF_MONTH)
        val month = calendar.get(Calendar.MONTH)

        val weekDays = arrayOf("Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat")
        val today = "${weekDays[dayOfWeek - 1]}, ${monthNames[month]} $dayOfMonth"
        tvPickupDate.text = today

        calendar.add(Calendar.DAY_OF_YEAR, 6)
        val futureDayOfWeek = calendar.get(Calendar.DAY_OF_WEEK)
        val futureDayOfMonth = calendar.get(Calendar.DAY_OF_MONTH)
        val futureMonth = calendar.get(Calendar.MONTH)
        val futureDate = "${weekDays[futureDayOfWeek - 1]}, ${monthNames[futureMonth]} $futureDayOfMonth"
        tvDropoffDate.text = futureDate

        tvPickupTime.text = "10:00"
        tvDropoffTime.text = "10:00"
    }

    private fun performSearch() {
        val pickupLocation = etPickupLocation.text.toString().trim()
        val dropoffLocation = if (cbDifferentLocation.isChecked) {
            etDropoffLocation.text.toString().trim()
        } else {
            pickupLocation
        }
        val pickupDate = tvPickupDate.text.toString()
        val pickupTime = tvPickupTime.text.toString()
        val dropoffDate = tvDropoffDate.text.toString()
        val dropoffTime = tvDropoffTime.text.toString()
        val ageConfirmed = cbAgeConfirm.isChecked
        val country = tvCountry.text.toString()

        if (pickupLocation.isEmpty()) {
            Toast.makeText(this, "Please select pick-up location", Toast.LENGTH_SHORT).show()
            return
        }

        if (cbDifferentLocation.isChecked && dropoffLocation.isEmpty()) {
            Toast.makeText(this, "Please enter drop-off location", Toast.LENGTH_SHORT).show()
            return
        }

        if (!ageConfirmed) {
            Toast.makeText(this, "Please confirm driver age is between 30-69", Toast.LENGTH_SHORT).show()
            return
        }

        val userId = auth?.currentUser?.uid
        if (userId != null) {
            val searchData = hashMapOf(
                "userId" to userId,
                "pickupLocation" to pickupLocation,
                "dropoffLocation" to dropoffLocation,
                "pickupDate" to pickupDate,
                "pickupTime" to pickupTime,
                "dropoffDate" to dropoffDate,
                "dropoffTime" to dropoffTime,
                "country" to country,
                "timestamp" to System.currentTimeMillis()
            )

            db?.collection("car_rental_searches")?.add(searchData)
                ?.addOnSuccessListener {
                    Toast.makeText(this, "Searching for cars in $pickupLocation...", Toast.LENGTH_LONG).show()
                }
                ?.addOnFailureListener {
                    Toast.makeText(this, "Search failed. Please try again.", Toast.LENGTH_SHORT).show()
                }
        } else {
            Toast.makeText(this, "Please login again", Toast.LENGTH_SHORT).show()
        }
    }
}