// src/main/java/com/example/hostelhive/MyBookingsActivity.kt
package com.example.hostelhive

import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.io.IOException

class MyBookingsActivity : AppCompatActivity() {

    private lateinit var backBtn: ImageButton
    private lateinit var titleText: TextView
    private lateinit var bookingsRecyclerView: RecyclerView
    private lateinit var progressBar: ProgressBar
    private lateinit var emptyStateLayout: LinearLayout
    private lateinit var errorMessage: TextView

    private lateinit var bookingsAdapter: BookingsAdapter
    private var userId: Long = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_my_bookings)

        initializeViews()
        setupRecyclerView()
        loadUserBookings()
    }

    private fun initializeViews() {
        backBtn = findViewById(R.id.backBtn)
        titleText = findViewById(R.id.titleText)
        bookingsRecyclerView = findViewById(R.id.bookingsRecyclerView)
        progressBar = findViewById(R.id.progressBar)
        emptyStateLayout = findViewById(R.id.emptyStateLayout)
        errorMessage = findViewById(R.id.errorMessage)

        backBtn.setOnClickListener {
            finish()
        }

        // Get user ID from shared preferences
        val sp = getSharedPreferences("student_prefs", MODE_PRIVATE)
        userId = sp.getLong("user_id", 0L)
    }

    private fun setupRecyclerView() {
        bookingsAdapter = BookingsAdapter(emptyList())
        bookingsRecyclerView.layoutManager = LinearLayoutManager(this)
        bookingsRecyclerView.adapter = bookingsAdapter
    }

    private fun loadUserBookings() {
        if (userId == 0L) {
            showError("User not found. Please login again.")
            return
        }

        progressBar.visibility = View.VISIBLE
        bookingsRecyclerView.visibility = View.GONE
        emptyStateLayout.visibility = View.GONE
        errorMessage.visibility = View.GONE

        lifecycleScope.launch {
            try {
                val token = getSharedPreferences("student_prefs", MODE_PRIVATE)
                    .getString("jwt_token", "") ?: ""

                if (token.isEmpty()) {
                    showError("Session expired. Please login again.")
                    return@launch
                }

                // Fetch bookings by student ID
                val bookings = RetrofitClient.apiService.getBookingsByStudentId(
                    "Bearer $token",
                    userId
                )

                progressBar.visibility = View.GONE

                if (bookings.isEmpty()) {
                    showEmptyState()
                } else {
                    bookingsRecyclerView.visibility = View.VISIBLE
                    bookingsAdapter.updateBookings(bookings)
                    Log.d("MyBookings", "Loaded ${bookings.size} bookings")
                }

            } catch (e: HttpException) {
                progressBar.visibility = View.GONE
                val errorMsg = when (e.code()) {
                    401 -> "Session expired. Please login again."
                    404 -> "No bookings found."
                    else -> "Server error: ${e.code()}"
                }
                showError(errorMsg)
                Log.e("MyBookings", "HTTP error", e)
            } catch (e: IOException) {
                progressBar.visibility = View.GONE
                showError("Network error. Check your connection.")
                Log.e("MyBookings", "Network error", e)
            } catch (e: Exception) {
                progressBar.visibility = View.GONE
                showError("Error loading bookings: ${e.message}")
                Log.e("MyBookings", "Error", e)
            }
        }
    }

    private fun showEmptyState() {
        emptyStateLayout.visibility = View.VISIBLE
        bookingsRecyclerView.visibility = View.GONE
    }

    private fun showError(msg: String) {
        errorMessage.visibility = View.VISIBLE
        errorMessage.text = msg
        Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()
    }
}