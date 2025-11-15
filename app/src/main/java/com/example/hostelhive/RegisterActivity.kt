package com.example.hostelhive

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.*
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.Observer

class RegisterActivity : AppCompatActivity() {
    private val viewModel: AuthViewModel by viewModels()

    private lateinit var fullNameInput: EditText
    private lateinit var emailInput: EditText
    private lateinit var phoneInput: EditText
    private lateinit var passwordInput: EditText
    private lateinit var confirmPasswordInput: EditText
    private lateinit var universitySpinner: Spinner
    private lateinit var passwordToggle: ImageButton
    private lateinit var confirmPasswordToggle: ImageButton
    private lateinit var registerBtn: Button
    private lateinit var progressBar: ProgressBar
    private lateinit var errorMessage: TextView
    private lateinit var termsCheckbox: CheckBox
    private lateinit var backBtn: ImageButton
    private lateinit var loginLink: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_register)

        initializeViews()
        setupUniversitySpinner()
        setupPasswordToggles()
        setupRegisterButton()
        setupBackButton()
        setupLoginLink()
        observeAuthState()
    }

    private fun initializeViews() {
        fullNameInput = findViewById(R.id.fullNameInput)
        emailInput = findViewById(R.id.emailInput)
        phoneInput = findViewById(R.id.phoneInput)
        passwordInput = findViewById(R.id.passwordInput)
        confirmPasswordInput = findViewById(R.id.confirmPasswordInput)
        universitySpinner = findViewById(R.id.universitySpinner)
        passwordToggle = findViewById(R.id.passwordToggle)
        confirmPasswordToggle = findViewById(R.id.confirmPasswordToggle)
        registerBtn = findViewById(R.id.registerBtn)
        progressBar = findViewById(R.id.progressBar)
        errorMessage = findViewById(R.id.errorMessage)
        termsCheckbox = findViewById(R.id.termsCheckbox)
        backBtn = findViewById(R.id.backBtn)
        loginLink = findViewById(R.id.loginLink)
    }

    private fun setupUniversitySpinner() {
        val universities = arrayOf(
            "Select University",
            "University of Nairobi",
            "Kenyatta University",
            "Strathmore University",
            "USIU",
            "Jomo Kenyatta University",
            "Kenya Methodist University",
            "Catholic University",
            "Other"
        )
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, universities)
        universitySpinner.adapter = adapter
    }

    private fun setupPasswordToggles() {
        setupSinglePasswordToggle(passwordInput, passwordToggle)
        setupSinglePasswordToggle(confirmPasswordInput, confirmPasswordToggle)
    }

    private fun setupSinglePasswordToggle(input: EditText, toggle: ImageButton) {
        toggle.setOnClickListener {
            if (input.inputType == 0x81) {
                input.inputType = 0x1
                toggle.setImageResource(android.R.drawable.ic_menu_view)
            } else {
                input.inputType = 0x81
                toggle.setImageResource(android.R.drawable.ic_secure)
            }
            input.setSelection(input.text.length)
        }
    }

    private fun setupRegisterButton() {
        registerBtn.setOnClickListener {
            if (validateForm()) {
                val fullName = fullNameInput.text.toString().trim()
                val email = emailInput.text.toString().trim()
                val phone = phoneInput.text.toString().trim()
                val password = passwordInput.text.toString()
                val university = universitySpinner.selectedItem.toString()

                viewModel.registerStudent(fullName, email, phone, password, university)
            }
        }
    }

    private fun setupBackButton() {
        backBtn.setOnClickListener {
            finish()
        }
    }

    private fun setupLoginLink() {
        loginLink.setOnClickListener {
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
        }
    }

    private fun validateForm(): Boolean {
        // Full Name validation
        if (fullNameInput.text.isEmpty() || fullNameInput.text.length < 2) {
            showError("Full name must be at least 2 characters")
            return false
        }

        // Email validation
        if (emailInput.text.isEmpty() || !android.util.Patterns.EMAIL_ADDRESS.matcher(emailInput.text).matches()) {
            showError("Valid email is required")
            return false
        }

        // Phone validation
        if (phoneInput.text.isEmpty() || phoneInput.text.length < 10) {
            showError("Valid phone number is required")
            return false
        }

        // Password validation
        if (passwordInput.text.isEmpty() || passwordInput.text.length < 8) {
            showError("Password must be at least 8 characters")
            return false
        }

        // Password match validation
        if (passwordInput.text.toString() != confirmPasswordInput.text.toString()) {
            showError("Passwords do not match")
            return false
        }

        // Terms validation
        if (!termsCheckbox.isChecked) {
            showError("You must accept the terms of service")
            return false
        }

        // University validation
        if (universitySpinner.selectedItemPosition == 0) {
            showError("Please select a university")
            return false
        }

        return true
    }

    private fun observeAuthState() {
        viewModel.authState.observe(this, Observer { state ->
            when (state) {
                is AuthState.Loading -> {
                    progressBar.visibility = View.VISIBLE
                    registerBtn.isEnabled = false
                    errorMessage.visibility = View.GONE
                }
                is AuthState.Success -> {
                    progressBar.visibility = View.GONE
                    registerBtn.isEnabled = true
                    saveUserData(state.data)
                    navigateToHome()
                }
                is AuthState.Error -> {
                    progressBar.visibility = View.GONE
                    registerBtn.isEnabled = true
                    showError(state.message)
                }
                else -> {}
            }
        })
    }

    private fun saveUserData(student: StudentResponse) {
        val sharedPref = getSharedPreferences("student_prefs", MODE_PRIVATE)
        sharedPref.edit().apply {
            putString("jwt_token", student.token)
            putString("user_email", student.email)
            putString("full_name", student.fullName)
            putString("phone", student.phoneNumber)
            putLong("user_id", student.id)
            apply()
        }
    }

    private fun showError(message: String) {
        errorMessage.text = message
        errorMessage.visibility = View.VISIBLE
    }

    private fun navigateToHome() {
        Toast.makeText(this, "Account created successfully!", Toast.LENGTH_SHORT).show()
        startActivity(Intent(this, HomeActivity::class.java))
        finish()
    }
}