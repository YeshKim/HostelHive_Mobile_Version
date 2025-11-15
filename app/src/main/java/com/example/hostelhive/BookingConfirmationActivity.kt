// src/main/java/com/example/hostelhive/BookingConfirmationActivity.kt
package com.example.hostelhive

import StkQueryRequest
import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.*
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.io.IOException

class BookingConfirmationActivity : AppCompatActivity() {

    private lateinit var hostelNameText: TextView
    private lateinit var bookingIdText: TextView
    private lateinit var checkInDateText: TextView
    private lateinit var durationText: TextView
    private lateinit var totalAmountText: TextView
    private lateinit var paymentStatusText: TextView
    private lateinit var statusIndicator: View
    private lateinit var checkStatusBtn: Button
    private lateinit var retryPaymentBtn: Button
    private lateinit var backToHomeBtn: Button
    private lateinit var progressBar: ProgressBar
    private lateinit var statusCard: LinearLayout
    private lateinit var successDetailsCard: LinearLayout

    private var bookingId: Long = 0
    private var phoneNumber: String = ""
    private var totalAmount: Double = 0.0
    private var hostelName: String = ""
    private var checkInDate: String = ""
    private var duration: String = ""
    private var checkoutRequestId: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_booking_confirmation)

        // Get data from intent
        bookingId = intent.getLongExtra("booking_id", 0)
        phoneNumber = intent.getStringExtra("phone_number") ?: ""
        totalAmount = intent.getDoubleExtra("total_amount", 0.0)
        hostelName = intent.getStringExtra("hostel_name") ?: ""
        checkInDate = intent.getStringExtra("check_in_date") ?: ""
        duration = intent.getStringExtra("duration") ?: ""
        checkoutRequestId = intent.getStringExtra("checkout_request_id") ?: ""

        if (bookingId == 0L) {
            Toast.makeText(this, "Invalid booking", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        initializeViews()
        displayBookingDetails()
        setupListeners()
    }

    private fun initializeViews() {
        hostelNameText = findViewById(R.id.hostelNameText)
        bookingIdText = findViewById(R.id.bookingIdText)
        checkInDateText = findViewById(R.id.checkInDateText)
        durationText = findViewById(R.id.durationText)
        totalAmountText = findViewById(R.id.totalAmountText)
        paymentStatusText = findViewById(R.id.paymentStatusText)
        statusIndicator = findViewById(R.id.statusIndicator)
        checkStatusBtn = findViewById(R.id.checkStatusBtn)
        retryPaymentBtn = findViewById(R.id.retryPaymentBtn)
        backToHomeBtn = findViewById(R.id.backToHomeBtn)
        progressBar = findViewById(R.id.progressBar)
        statusCard = findViewById(R.id.statusCard)
    }

    private fun displayBookingDetails() {
        hostelNameText.text = hostelName
        bookingIdText.text = "Booking #$bookingId"
        checkInDateText.text = checkInDate
        durationText.text = duration
        totalAmountText.text = "KSH ${totalAmount.toLong()}"

        // Initial status
        updatePaymentStatus("PENDING", "Payment initiated. Check your phone for M-Pesa prompt.")
    }

    private fun setupListeners() {
        checkStatusBtn.setOnClickListener {
            checkPaymentStatus()
        }

        retryPaymentBtn.setOnClickListener {
            retryPayment()
        }

        backToHomeBtn.setOnClickListener {
            navigateToHome()
        }
    }

    private fun checkPaymentStatus() {
        if (checkoutRequestId.isEmpty()) {
            showError("No payment request found. Please retry payment.")
            return
        }

        progressBar.visibility = View.VISIBLE
        checkStatusBtn.isEnabled = false

        lifecycleScope.launch {
            try {
                val token = getSharedPreferences("student_prefs", MODE_PRIVATE)
                    .getString("jwt_token", "") ?: ""

                if (token.isEmpty()) {
                    showError("Session expired. Please login again.")
                    progressBar.visibility = View.GONE
                    checkStatusBtn.isEnabled = true
                    return@launch
                }

                Log.d("PaymentStatus", "Querying STK with CheckoutRequestID: $checkoutRequestId")

                // Query M-Pesa STK status using CheckoutRequestID
                val stkQuery = StkQueryRequest(checkoutRequestId)
                val response = RetrofitClient.apiService.queryStkPayment("Bearer $token", stkQuery)

                progressBar.visibility = View.GONE
                checkStatusBtn.isEnabled = true

                Log.d("PaymentStatus", "STK Query Response: ResultCode=${response.ResultCode}, ResultDesc=${response.ResultDesc}")

                // Parse M-Pesa result codes
                when (response.ResultCode) {
                    "0" -> {
                        // Payment successful
                        updatePaymentStatus("SUCCESS", "Payment successful! Your booking is confirmed.")
                        retryPaymentBtn.visibility = View.GONE
                        checkStatusBtn.visibility = View.GONE

                        // Update booking status to ACTIVE
                        updateBookingStatus("ACTIVE")

                        Toast.makeText(
                            this@BookingConfirmationActivity,
                            "Booking confirmed successfully!",
                            Toast.LENGTH_LONG
                        ).show()
                    }
                    "1032" -> {
                        // User cancelled
                        updatePaymentStatus("FAILED", "Payment cancelled by user. Please retry.")
                        retryPaymentBtn.visibility = View.VISIBLE
                    }
                    "1037" -> {
                        // Timeout - user didn't enter PIN
                        updatePaymentStatus("FAILED", "Payment request timed out. Please retry.")
                        retryPaymentBtn.visibility = View.VISIBLE
                    }
                    "1" -> {
                        // Insufficient funds
                        updatePaymentStatus("FAILED", "Insufficient funds. Please add money and retry.")
                        retryPaymentBtn.visibility = View.VISIBLE
                    }
                    "2001" -> {
                        // Wrong PIN
                        updatePaymentStatus("FAILED", "Wrong PIN entered. Please retry.")
                        retryPaymentBtn.visibility = View.VISIBLE
                    }
                    "1001" -> {
                        // Unable to complete - might be network issue
                        updatePaymentStatus("FAILED", "Unable to complete payment. Please retry.")
                        retryPaymentBtn.visibility = View.VISIBLE
                    }
                    else -> {
                        // Still pending or unknown status
                        if (response.ResultDesc?.contains("pending", ignoreCase = true) == true ||
                            response.ResultDesc?.contains("processing", ignoreCase = true) == true) {
                            updatePaymentStatus("PENDING", "Payment is being processed. Please wait and check again...")
                            retryPaymentBtn.visibility = View.GONE
                        } else {
                            // Unknown error
                            updatePaymentStatus("FAILED", "Payment failed: ${response.ResultDesc}")
                            retryPaymentBtn.visibility = View.VISIBLE
                        }
                    }
                }

            } catch (e: HttpException) {
                progressBar.visibility = View.GONE
                checkStatusBtn.isEnabled = true

                Log.e("PaymentStatus", "HTTP ${e.code()}: ${e.message()}", e)

                when (e.code()) {
                    500 -> {
                        // Backend error - likely M-Pesa API issue
                        showError("Unable to check payment status. M-Pesa service may be unavailable. Please try again in a moment.")
                        updatePaymentStatus("PENDING", "Cannot verify status right now. Your payment may still be processing. Please wait a moment and check again.")
                    }
                    404 -> {
                        showError("Payment not found. Please wait and try again.")
                    }
                    403 -> {
                        showError("Access denied. Please contact support.")
                    }
                    else -> {
                        showError("Server error: ${e.code()}")
                    }
                }
            } catch (e: IOException) {
                progressBar.visibility = View.GONE
                checkStatusBtn.isEnabled = true
                showError("Network error. Check your connection.")
                Log.e("PaymentStatus", "Network error", e)
            } catch (e: Exception) {
                progressBar.visibility = View.GONE
                checkStatusBtn.isEnabled = true
                showError("Error: ${e.message}")
                Log.e("PaymentStatus", "Error", e)
            }
        }
    }

    private fun updateBookingStatus(status: String) {
        lifecycleScope.launch {
            try {
                val token = getSharedPreferences("student_prefs", MODE_PRIVATE)
                    .getString("jwt_token", "") ?: ""

                // Call your booking status update endpoint
                RetrofitClient.apiService.updateBookingStatus(
                    "Bearer $token",
                    bookingId,
                    mapOf("status" to status)
                )

                Log.d("BookingStatus", "Booking status updated to: $status")
            } catch (e: Exception) {
                Log.e("BookingStatus", "Failed to update booking status", e)
            }
        }
    }

    private fun retryPayment() {
        AlertDialog.Builder(this)
            .setTitle("Retry Payment")
            .setMessage("Retry M-Pesa payment for KSH ${totalAmount.toLong()}?")
            .setPositiveButton("Yes") { _, _ ->
                initiatePaymentRetry()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun initiatePaymentRetry() {
        progressBar.visibility = View.VISIBLE
        retryPaymentBtn.isEnabled = false

        lifecycleScope.launch {
            try {
                val token = getSharedPreferences("student_prefs", MODE_PRIVATE)
                    .getString("jwt_token", "") ?: ""

                val payReq = PaymentRequest(bookingId, phoneNumber, totalAmount)
                val response = RetrofitClient.apiService.initiatePayment("Bearer $token", payReq)

                progressBar.visibility = View.GONE
                retryPaymentBtn.isEnabled = true

                if (response.code() in 200..299) {
                    // Try to extract new CheckoutRequestID from response
                    try {
                        val bodyString = response.body()?.string()
                        if (!bodyString.isNullOrBlank() && bodyString.contains("CheckoutRequestID")) {
                            val jsonObj = org.json.JSONObject(bodyString)
                            checkoutRequestId = jsonObj.getString("CheckoutRequestID")
                            Log.d("PaymentRetry", "New CheckoutRequestID: $checkoutRequestId")
                        }
                    } catch (e: Exception) {
                        Log.e("PaymentRetry", "Could not extract CheckoutRequestID", e)
                    }

                    Toast.makeText(
                        this@BookingConfirmationActivity,
                        "Payment request sent! Check your phone.",
                        Toast.LENGTH_LONG
                    ).show()

                    updatePaymentStatus("PENDING", "Payment initiated. Check your phone for M-Pesa prompt.")
                    retryPaymentBtn.visibility = View.GONE
                } else {
                    showError("Payment initiation failed. Please try again.")
                }

            } catch (e: Exception) {
                progressBar.visibility = View.GONE
                retryPaymentBtn.isEnabled = true
                showError("Network error. Please try again.")
                Log.e("PaymentRetry", "Error", e)
            }
        }
    }

    private fun updatePaymentStatus(status: String, message: String) {
        paymentStatusText.text = message

        when (status.uppercase()) {
            "SUCCESS" -> {
                statusIndicator.setBackgroundResource(R.drawable.status_success)
                statusCard.setBackgroundResource(R.drawable.card_success_bg)
            }
            "FAILED" -> {
                statusIndicator.setBackgroundResource(R.drawable.status_failed)
                statusCard.setBackgroundResource(R.drawable.card_failed_bg)
            }
            "PENDING" -> {
                statusIndicator.setBackgroundResource(R.drawable.status_pending)
                statusCard.setBackgroundResource(R.drawable.card_pending_bg)
            }
        }
    }

    private fun navigateToHome() {
        val intent = Intent(this, HomeActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK
        startActivity(intent)
        finish()
    }

    private fun showError(msg: String) {
        Toast.makeText(this, msg, Toast.LENGTH_LONG).show()
    }

    override fun onBackPressed() {
        // Prevent going back to booking activity
        navigateToHome()
    }
}