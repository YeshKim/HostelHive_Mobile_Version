package com.example.hostelhive

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.*
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.Observer
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class HomeActivity : AppCompatActivity() {

    private val viewModel: HostelViewModel by viewModels()

    private lateinit var welcomeText: TextView
    private lateinit var universityText: TextView
    private lateinit var searchInput: EditText
    private lateinit var minBudgetInput: EditText
    private lateinit var maxBudgetInput: EditText
    private lateinit var searchBtn: Button
    private lateinit var hostelRecyclerView: RecyclerView
    private lateinit var progressBar: ProgressBar
    private lateinit var errorMessage: TextView
    private lateinit var myBookingsBtn: Button
    private lateinit var logoutBtn: Button

    private lateinit var hostelAdapter: HostelAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_home)

        initializeViews()
        displayUserData()
        setupRecyclerView()
        setupSearchButton()
        setupMyBookingsButton()
        setupLogoutButton()
        loadNearbyHostels()
        observeHostelState()
    }

    private fun initializeViews() {
        welcomeText = findViewById(R.id.welcomeText)
        universityText = findViewById(R.id.universityText)
        searchInput = findViewById(R.id.searchInput)
        minBudgetInput = findViewById(R.id.minBudgetInput)
        maxBudgetInput = findViewById(R.id.maxBudgetInput)
        searchBtn = findViewById(R.id.searchBtn)
        hostelRecyclerView = findViewById(R.id.hostelRecyclerView)
        progressBar = findViewById(R.id.progressBar)
        errorMessage = findViewById(R.id.errorMessage)
        myBookingsBtn = findViewById(R.id.myBookingsBtn)
        logoutBtn = findViewById(R.id.logoutBtn)
    }

    private fun displayUserData() {
        val sharedPref = getSharedPreferences("student_prefs", MODE_PRIVATE)
        val fullName = sharedPref.getString("full_name", "Student") ?: "Student"
        val university = sharedPref.getString("university", "Your University") ?: "Your University"

        welcomeText.text = "Welcome, $fullName!"
        universityText.text = "Hostels near $university"
    }

    private fun setupRecyclerView() {
        hostelAdapter = HostelAdapter(emptyList())
        hostelRecyclerView.layoutManager = LinearLayoutManager(this)
        hostelRecyclerView.adapter = hostelAdapter
    }

    private fun loadNearbyHostels() {
        val sharedPref = getSharedPreferences("student_prefs", MODE_PRIVATE)
        val university = sharedPref.getString("university", "") ?: ""

        if (university.isNotEmpty()) {
            viewModel.searchHostels(university, 0, 999999)
        }
    }

    private fun setupSearchButton() {
        searchBtn.setOnClickListener {
            val location = searchInput.text.toString().trim()
            val minBudget = minBudgetInput.text.toString().toIntOrNull() ?: 0
            val maxBudget = maxBudgetInput.text.toString().toIntOrNull() ?: 999999

            if (location.isEmpty()) {
                showError("Please enter a location")
                return@setOnClickListener
            }

            if (minBudget > maxBudget) {
                showError("Min budget cannot be greater than max budget")
                return@setOnClickListener
            }

            viewModel.searchHostels(location, minBudget, maxBudget)
        }
    }

    private fun setupMyBookingsButton() {
        myBookingsBtn.setOnClickListener {
            startActivity(Intent(this, MyBookingsActivity::class.java))
        }
    }

    private fun setupLogoutButton() {
        logoutBtn.setOnClickListener {
            // Clear user data
            val sharedPref = getSharedPreferences("student_prefs", MODE_PRIVATE)
            sharedPref.edit().clear().apply()

            // Redirect to login
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
        }
    }

    private fun observeHostelState() {
        viewModel.hostelState.observe(this, Observer { state ->
            when (state) {
                is HostelState.Loading -> {
                    progressBar.visibility = View.VISIBLE
                    hostelRecyclerView.visibility = View.GONE
                    errorMessage.visibility = View.GONE
                }
                is HostelState.Success -> {
                    progressBar.visibility = View.GONE
                    hostelRecyclerView.visibility = View.VISIBLE
                    errorMessage.visibility = View.GONE
                    hostelAdapter.updateData(state.hostels)
                }
                is HostelState.Error -> {
                    progressBar.visibility = View.GONE
                    hostelRecyclerView.visibility = View.GONE
                    showError(state.message)
                }
                else -> {}
            }
        })
    }

    private fun showError(message: String) {
        errorMessage.visibility = View.VISIBLE
        errorMessage.text = message
    }
}