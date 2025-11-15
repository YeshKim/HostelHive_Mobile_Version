package com.example.hostelhive

import android.content.Intent
import android.graphics.Bitmap
import android.os.Bundle
import android.view.View
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.Observer
import androidx.viewpager.widget.ViewPager
import com.google.android.material.tabs.TabLayout

class HostelDetailActivity : AppCompatActivity() {

    private val viewModel: HostelDetailViewModel by lazy { HostelDetailViewModel() }

    private lateinit var hostelNameText: TextView
    private lateinit var hostelLocationText: TextView
    private lateinit var priceText: TextView
    private lateinit var descriptionText: TextView
    private lateinit var amenitiesText: TextView
    private lateinit var contactPhoneText: TextView
    private lateinit var contactEmailText: TextView
    private lateinit var mainImageView: ImageView
    private lateinit var bookBtn: Button
    private lateinit var progressBar: ProgressBar
    private lateinit var errorMessage: TextView

    private var hostelId: Long = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_hostel_detail)

        // Get hostel ID from intent
        hostelId = intent.getLongExtra("hostel_id", 0)

        if (hostelId == 0L) {
            showError("Invalid hostel ID")
            finish()
            return
        }

        initializeViews()
        loadHostelDetails()
        observeHostelState()
    }

    private fun initializeViews() {
        hostelNameText = findViewById(R.id.hostelNameText)
        hostelLocationText = findViewById(R.id.hostelLocationText)
        priceText = findViewById(R.id.priceText)
        descriptionText = findViewById(R.id.descriptionText)
        amenitiesText = findViewById(R.id.amenitiesText)
        contactPhoneText = findViewById(R.id.contactPhoneText)
        contactEmailText = findViewById(R.id.contactEmailText)
        mainImageView = findViewById(R.id.mainImageView)
        bookBtn = findViewById(R.id.bookBtn)
        progressBar = findViewById(R.id.progressBar)
        errorMessage = findViewById(R.id.errorMessage)

        bookBtn.setOnClickListener {
            val intent = Intent(this, BookingActivity::class.java)
            intent.putExtra("hostel_id", hostelId)
            startActivity(intent)
        }
    }

    private fun loadHostelDetails() {
        progressBar.visibility = View.VISIBLE
        viewModel.fetchHostelDetails(hostelId)
    }

    private fun observeHostelState() {
        viewModel.hostelDetailState.observe(this, Observer { state ->
            when (state) {
                is HostelDetailState.Loading -> {
                    progressBar.visibility = View.VISIBLE
                    errorMessage.visibility = View.GONE
                }
                is HostelDetailState.Success -> {
                    progressBar.visibility = View.GONE
                    displayHostelDetails(state.hostel)
                }
                is HostelDetailState.Error -> {
                    progressBar.visibility = View.GONE
                    showError(state.message)
                }
                else -> {}
            }
        })
    }

    private fun displayHostelDetails(hostel: Hostel) {
        hostelNameText.text = hostel.name
        hostelLocationText.text = hostel.location
        priceText.text = "KSH ${hostel.pricePerMonth.toInt()}/month"
        descriptionText.text = hostel.description ?: "No description available"

        // Display first image
        if (!hostel.imagesBase64.isNullOrEmpty()) {
            val bitmap = Base64Utils.getFirstImageBitmap(hostel.imagesBase64)
            if (bitmap != null) {
                mainImageView.setImageBitmap(bitmap)
                mainImageView.visibility = View.VISIBLE
            }
        }

        // Display amenities
        val amenitiesList = hostel.amenities?.map { it.name }?.joinToString(", ")
            ?: "No amenities listed"
        amenitiesText.text = amenitiesList

        // Display contact info
        contactPhoneText.text = hostel.contactPhone ?: "Not available"
        contactEmailText.text = hostel.contactEmail ?: "Not available"
    }

    private fun showError(message: String) {
        errorMessage.visibility = View.VISIBLE
        errorMessage.text = message
    }
}