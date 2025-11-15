        // src/main/java/com/example/hostelhive/BookingActivity.kt
        package com.example.hostelhive

        import android.app.AlertDialog
        import android.content.Intent
        import android.os.Bundle
        import android.util.Log
        import android.view.View
        import android.widget.*
        import androidx.appcompat.app.AppCompatActivity
        import androidx.lifecycle.lifecycleScope
        import kotlinx.coroutines.launch
        import retrofit2.HttpException
        import java.io.IOException
        import java.time.LocalDate
        import java.time.format.DateTimeFormatter

        class BookingActivity : AppCompatActivity() {

            // ---------- UI Components ----------
            private lateinit var hostelNameText: TextView
            private lateinit var firstNameInput: EditText
            private lateinit var lastNameInput: EditText
            private lateinit var emailInput: EditText
            private lateinit var phoneInput: EditText
            private lateinit var idNumberInput: EditText
            private lateinit var universityInput: EditText
            private lateinit var checkInInput: EditText
            private lateinit var durationSpinner: Spinner
            private lateinit var emergencyNameInput: EditText
            private lateinit var emergencyPhoneInput: EditText
            private lateinit var specialRequestsInput: EditText
            private lateinit var termsCheckbox: CheckBox
            private lateinit var bookBtn: Button
            private lateinit var progressBar: ProgressBar
            private lateinit var errorMessage: TextView
            private lateinit var monthlyRentText: TextView
            private lateinit var securityDepositText: TextView
            private lateinit var registrationFeeText: TextView
            private lateinit var totalAmountText: TextView

            private var hostelId: Long = 0
            private var monthlyRent: Double = 0.0

            // ------------------------------------------------------------------------
            // LIFECYCLE
            // ------------------------------------------------------------------------
            override fun onCreate(savedInstanceState: Bundle?) {
                super.onCreate(savedInstanceState)
                setContentView(R.layout.activity_booking)

                hostelId = intent.getLongExtra("hostel_id", 0)
                if (hostelId == 0L) {
                    showError("Invalid hostel ID")
                    finish()
                    return
                }

                initializeViews()
                setupDatePicker()
                loadHostelDetails()
                setupListeners()
            }

            // ------------------------------------------------------------------------
            // INITIALIZATION
            // ------------------------------------------------------------------------
            private fun initializeViews() {
                hostelNameText = findViewById(R.id.hostelNameText)
                firstNameInput = findViewById(R.id.firstNameInput)
                lastNameInput = findViewById(R.id.lastNameInput)
                emailInput = findViewById(R.id.emailInput)
                phoneInput = findViewById(R.id.phoneInput)
                idNumberInput = findViewById(R.id.idNumberInput)
                universityInput = findViewById(R.id.universityInput)
                checkInInput = findViewById(R.id.checkInInput)
                durationSpinner = findViewById(R.id.durationSpinner)
                emergencyNameInput = findViewById(R.id.emergencyNameInput)
                emergencyPhoneInput = findViewById(R.id.emergencyPhoneInput)
                specialRequestsInput = findViewById(R.id.specialRequestsInput)
                termsCheckbox = findViewById(R.id.termsCheckbox)
                bookBtn = findViewById(R.id.bookBtn)
                progressBar = findViewById(R.id.progressBar)
                errorMessage = findViewById(R.id.errorMessage)
                monthlyRentText = findViewById(R.id.monthlyRentText)
                securityDepositText = findViewById(R.id.securityDepositText)
                registrationFeeText = findViewById(R.id.registrationFeeText)
                totalAmountText = findViewById(R.id.totalAmountText)

                val durations = arrayOf("1 Month", "3 Months", "6 Months", "1 Year")
                durationSpinner.adapter = ArrayAdapter(
                    this,
                    android.R.layout.simple_spinner_dropdown_item,
                    durations
                )
                durationSpinner.setSelection(1) // Default to 3 months
            }

            private fun setupDatePicker() {
                val today = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd"))
                checkInInput.setText(today)
            }

            // ------------------------------------------------------------------------
            // DATA LOADING
            // ------------------------------------------------------------------------
            private fun loadHostelDetails() {
                progressBar.visibility = View.VISIBLE
                lifecycleScope.launch {
                    try {
                        val hostel = RetrofitClient.apiService.getHostelDetails(hostelId)
                        hostelNameText.text = hostel.name
                        monthlyRent = hostel.pricePerMonth

                        val sp = getSharedPreferences("student_prefs", MODE_PRIVATE)
                        val fullName = sp.getString("full_name", "") ?: ""
                        val email = sp.getString("user_email", "") ?: ""
                        val phone = sp.getString("phone", "") ?: ""

                        if (fullName.isNotEmpty()) {
                            val parts = fullName.split(" ", limit = 2)
                            firstNameInput.setText(parts.getOrNull(0) ?: "")
                            lastNameInput.setText(parts.getOrNull(1) ?: "")
                        }
                        emailInput.setText(email)
                        phoneInput.setText(phone)
                        universityInput.setText(sp.getString("university", "") ?: "")

                        updateBookingSummary()
                        progressBar.visibility = View.GONE
                    } catch (e: Exception) {
                        showError("Failed to load hostel: ${e.message}")
                        progressBar.visibility = View.GONE
                        Log.e("BookingActivity", "loadHostelDetails error", e)
                    }
                }
            }

            // ------------------------------------------------------------------------
            // EVENT LISTENERS
            // ------------------------------------------------------------------------
            private fun setupListeners() {
                durationSpinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
                    override fun onItemSelected(p: AdapterView<*>?, v: View?, pos: Int, id: Long) {
                        updateBookingSummary()
                    }
                    override fun onNothingSelected(p: AdapterView<*>?) = Unit
                }

                bookBtn.setOnClickListener {
                    if (validateForm()) {
                        submitBooking()
                    }
                }

                termsCheckbox.setOnCheckedChangeListener { _, checked ->
                    bookBtn.isEnabled = checked && validateForm()
                }
            }

            // ------------------------------------------------------------------------
            // BOOKING SUMMARY
            // ------------------------------------------------------------------------
            private fun updateBookingSummary() {
                val months = arrayOf(1, 3, 6, 12)[durationSpinner.selectedItemPosition]
                val security = monthlyRent
                val regFee = 1.0
                val total = monthlyRent * months + security + regFee

                monthlyRentText.text = "KSH ${monthlyRent.toLong()}"
                securityDepositText.text = "KSH ${security.toLong()}"
                registrationFeeText.text = "KSH ${regFee.toLong()}"
                totalAmountText.text = "KSH ${total.toLong()}"
            }

            // ------------------------------------------------------------------------
            // FORM VALIDATION
            // ------------------------------------------------------------------------
            private fun validateForm(): Boolean {
                fun err(msg: String): Boolean {
                    showError(msg)
                    return false
                }

                if (firstNameInput.text.isEmpty()) return err("First name required")
                if (lastNameInput.text.isEmpty()) return err("Last name required")
                if (!android.util.Patterns.EMAIL_ADDRESS.matcher(emailInput.text).matches()) {
                    return err("Valid email required")
                }
                if (phoneInput.text.isEmpty()) return err("Phone required")
                if (idNumberInput.text.isEmpty()) return err("ID/Passport required")
                if (emergencyNameInput.text.isEmpty()) return err("Emergency contact name required")
                if (emergencyPhoneInput.text.isEmpty()) return err("Emergency contact phone required")
                if (!termsCheckbox.isChecked) return err("Please accept terms and conditions")

                return true
            }

            // ------------------------------------------------------------------------
            // BOOKING SUBMISSION
            // ------------------------------------------------------------------------
            private fun submitBooking() {
                progressBar.visibility = View.VISIBLE
                bookBtn.isEnabled = false

                lifecycleScope.launch {
                    try {
                        val sp = getSharedPreferences("student_prefs", MODE_PRIVATE)
                        val token = sp.getString("jwt_token", "") ?: ""
                        val userId = sp.getLong("user_id", 0L)

                        if (token.isEmpty() || userId == 0L) {
                            showError("Session expired. Please login again.")
                            progressBar.visibility = View.GONE
                            bookBtn.isEnabled = true
                            return@launch
                        }

                        val roomId = getRoomIdFromBackend(hostelId, token)
                        val start = checkInInput.text.toString()
                        val months = arrayOf(1, 3, 6, 12)[durationSpinner.selectedItemPosition]
                        val end = calculateEndDate(start, months)

                        val bookingReq = BookingRequest(hostelId, userId, roomId, start, end)
                        val bookingResp = RetrofitClient.apiService.createBookingWithAuth(
                            "Bearer $token",
                            bookingReq
                        )

                        Log.d("BookingActivity", "Booking created successfully: ${bookingResp.id}")

                        progressBar.visibility = View.GONE
                        val total = calculateTotalAmount(months)
                        showPaymentDialog(bookingResp.id, total)

                    } catch (e: HttpException) {
                        progressBar.visibility = View.GONE
                        bookBtn.isEnabled = true
                        val errorMsg = when (e.code()) {
                            401 -> "Session expired. Please login again."
                            400 -> "Invalid booking data. Please check your inputs."
                            else -> "Server error (${e.code()})"
                        }
                        showError(errorMsg)
                        Log.e("BookingActivity", "submitBooking HTTP error", e)
                    } catch (e: IOException) {
                        progressBar.visibility = View.GONE
                        bookBtn.isEnabled = true
                        showError("Network error. Check your connection.")
                        Log.e("BookingActivity", "submitBooking network error", e)
                    } catch (e: Exception) {
                        progressBar.visibility = View.GONE
                        bookBtn.isEnabled = true
                        showError(e.message ?: "Booking failed")
                        Log.e("BookingActivity", "submitBooking error", e)
                    }
                }
            }

            private fun calculateTotalAmount(months: Int): Double {
                val security = monthlyRent
                val regFee = 1.0
                return monthlyRent * months + security + regFee
            }

            // ------------------------------------------------------------------------
            // PAYMENT DIALOG
            // ------------------------------------------------------------------------
            private fun showPaymentDialog(bookingId: Long, amount: Double) {
                val view = layoutInflater.inflate(R.layout.dialog_payment_phone, null)
                val phoneEt = view.findViewById<EditText>(R.id.phoneInput)
                val amountTv = view.findViewById<TextView>(R.id.amountText)
                val payBtn = view.findViewById<Button>(R.id.payButton)
                val cancelBtn = view.findViewById<Button>(R.id.cancelButton)

                phoneEt.setText(
                    getSharedPreferences("student_prefs", MODE_PRIVATE).getString("phone", "") ?: ""
                )
                amountTv.text = "Total: KSH ${amount.toLong()}"

                val dlg = AlertDialog.Builder(this)
                    .setView(view)
                    .setCancelable(false)
                    .create()

                payBtn.setOnClickListener {
                    val raw = phoneEt.text.toString().trim()
                    if (raw.length != 10 || !raw.startsWith("0")) {
                        phoneEt.error = "Enter 10-digit Kenyan number (07…)"
                        return@setOnClickListener
                    }
                    val mpesaPhone = "254${raw.substring(1)}"
                    dlg.dismiss()
                    initiateMpesaPayment(bookingId, mpesaPhone, amount)
                }

                cancelBtn.setOnClickListener {
                    dlg.dismiss()
                    navigateToHome()
                }

                dlg.show()
            }

            // ------------------------------------------------------------------------
            // M-PESA PAYMENT INITIATION (SIMPLIFIED - USES BOOKING ID)
            // ------------------------------------------------------------------------
            private fun initiateMpesaPayment(bookingId: Long, phone: String, amount: Double) {
                Log.d("Mpesa", "Initiating payment → bookingId=$bookingId, phone=$phone, amount=$amount")

                lifecycleScope.launch {
                    try {
                        val token = getSharedPreferences("student_prefs", MODE_PRIVATE)
                            .getString("jwt_token", "") ?: ""

                        val payReq = PaymentRequest(bookingId, phone, amount)
                        val response = RetrofitClient.apiService.initiatePayment("Bearer $token", payReq)

                        // ACCEPT ANY 2xx CODE AS SUCCESS
                        if (response.code() in 200..299) {
                            Log.d("Mpesa", "STK Push Initiated successfully (HTTP ${response.code()})")

                            // Extract CheckoutRequestID from response body
                            var checkoutRequestId = ""
                            try {
                                val bodyString = response.body()?.string()
                                if (!bodyString.isNullOrBlank() && bodyString.contains("CheckoutRequestID")) {
                                    val jsonObj = org.json.JSONObject(bodyString)
                                    checkoutRequestId = jsonObj.getString("CheckoutRequestID")
                                    Log.d("Mpesa", "CheckoutRequestID: $checkoutRequestId")
                                }
                            } catch (e: Exception) {
                                Log.e("Mpesa", "Could not extract CheckoutRequestID", e)
                            }

                            Toast.makeText(
                                this@BookingActivity,
                                "Payment request sent! Check your phone for M-Pesa PIN prompt.",
                                Toast.LENGTH_LONG
                            ).show()

                            // Navigate to confirmation page with all booking details
                            navigateToConfirmation(bookingId, phone, amount, checkoutRequestId)
                            return@launch
                        }

                        // Handle non-2xx responses
                        val errorBody = response.errorBody()?.string() ?: "Unknown error"
                        Log.e("Mpesa", "HTTP ${response.code()}: $errorBody")
                        showRetryDialog(bookingId, phone, amount, "Server error: ${response.code()}")

                    } catch (e: Exception) {
                        Log.e("Mpesa", "Network error", e)
                        showRetryDialog(bookingId, phone, amount, "No internet connection. Check and try again.")
                    }
                }
            }

            // ------------------------------------------------------------------------
            // NAVIGATION
            // ------------------------------------------------------------------------
            private fun navigateToConfirmation(bookingId: Long, phone: String, amount: Double, checkoutRequestId: String = "") {
                val months = arrayOf(1, 3, 6, 12)[durationSpinner.selectedItemPosition]
                val durationText = arrayOf("1 Month", "3 Months", "6 Months", "1 Year")[durationSpinner.selectedItemPosition]

                val intent = Intent(this, BookingConfirmationActivity::class.java).apply {
                    putExtra("booking_id", bookingId)
                    putExtra("phone_number", phone)
                    putExtra("total_amount", amount)
                    putExtra("hostel_name", hostelNameText.text.toString())
                    putExtra("check_in_date", checkInInput.text.toString())
                    putExtra("duration", durationText)
                    putExtra("checkout_request_id", checkoutRequestId)
                }

                Log.d("Navigation", "Navigating to BookingConfirmation with bookingId: $bookingId, checkoutRequestId: $checkoutRequestId")
                startActivity(intent)
                finish()
            }

            private fun navigateToHome() {
                startActivity(Intent(this, HomeActivity::class.java))
                finish()
            }

            // ------------------------------------------------------------------------
            // RETRY DIALOG
            // ------------------------------------------------------------------------
            private fun showRetryDialog(bookingId: Long, phone: String, amount: Double, msg: String) {
                AlertDialog.Builder(this)
                    .setTitle("Payment Failed")
                    .setMessage("$msg\n\nWould you like to retry?")
                    .setPositiveButton("Retry") { _, _ ->
                        initiateMpesaPayment(bookingId, phone, amount)
                    }
                    .setNegativeButton("Cancel") { _, _ ->
                        navigateToHome()
                    }
                    .setCancelable(false)
                    .show()
            }

            // ------------------------------------------------------------------------
            // HELPER METHODS
            // ------------------------------------------------------------------------
            private suspend fun getRoomIdFromBackend(hostelId: Long, token: String): Long {
                // TODO: Implement room selection logic
                // For now, return a default room ID
                return 1L
            }

            private fun calculateEndDate(start: String, months: Int): String {
                val fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd")
                return LocalDate.parse(start, fmt).plusMonths(months.toLong()).format(fmt)
            }

            private fun showError(msg: String) {
                errorMessage.text = msg
                errorMessage.visibility = View.VISIBLE
                Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()
            }
        }