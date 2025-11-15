package com.example.hostelhive

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.*
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.Observer
import android.util.Log

class LoginActivity : AppCompatActivity() {
    private val viewModel: AuthViewModel by viewModels()

    private lateinit var emailInput: EditText
    private lateinit var passwordInput: EditText
    private lateinit var passwordToggle: ImageButton
    private lateinit var loginBtn: Button
    private lateinit var progressBar: ProgressBar
    private lateinit var errorMessage: TextView
    private lateinit var registerLink: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)

        initializeViews()
        setupPasswordToggle()
        setupLoginButton()
        setupRegisterLink()
        observeAuthState()
    }

    private fun initializeViews() {
        emailInput = findViewById(R.id.emailInput)
        passwordInput = findViewById(R.id.passwordInput)
        passwordToggle = findViewById(R.id.passwordToggle)
        loginBtn = findViewById(R.id.loginBtn)
        progressBar = findViewById(R.id.progressBar)
        errorMessage = findViewById(R.id.errorMessage)
        registerLink = findViewById(R.id.registerLink)
    }

    private fun setupPasswordToggle() {
        passwordToggle.setOnClickListener {
            if (passwordInput.inputType == 0x81) {
                passwordInput.inputType = 0x1
                passwordToggle.setImageResource(android.R.drawable.ic_menu_view)
            } else {
                passwordInput.inputType = 0x81
                passwordToggle.setImageResource(android.R.drawable.ic_secure)
            }
            passwordInput.setSelection(passwordInput.text.length)
        }
    }

    private fun setupLoginButton() {
        loginBtn.setOnClickListener {
            val email = emailInput.text.toString().trim()
            val password = passwordInput.text.toString()

            if (email.isEmpty() || password.isEmpty()) {
                showError("Please fill in all fields")
                return@setOnClickListener
            }

            viewModel.loginStudent(email, password)
        }
    }

    private fun setupRegisterLink() {
        registerLink.setOnClickListener {
            startActivity(Intent(this, RegisterActivity::class.java))
        }
    }

    private fun observeAuthState() {
        viewModel.authState.observe(this, Observer { state ->
            when (state) {
                is AuthState.Loading -> {
                    progressBar.visibility = View.VISIBLE
                    loginBtn.isEnabled = false
                    errorMessage.visibility = View.GONE
                }
                is AuthState.Success -> {
                    progressBar.visibility = View.VISIBLE
                    loginBtn.isEnabled = true

                    // Log the response data
                    Log.d("LoginActivity", "Login Success - Student: ${state.data}")
                    Log.d("LoginActivity", "Token from response: '${state.data.token}'")

                    saveUserData(state.data)
                    navigateToHome()
                }
                is AuthState.Error -> {
                    progressBar.visibility = View.GONE
                    loginBtn.isEnabled = true
                    showError(state.message)
                }
                else -> {}
            }
        })
    }

    private fun saveUserData(student: StudentResponse) {
        val sharedPref = getSharedPreferences("student_prefs", MODE_PRIVATE)

        Log.d("LoginActivity", "Saving token: ${student.token}")
        Log.d("LoginActivity", "Saving email: ${student.email}")
        Log.d("LoginActivity", "Saving fullName: ${student.fullName}")

        sharedPref.edit().apply {
            putString("jwt_token", student.token)
            putString("user_email", student.email)
            putString("full_name", student.fullName)
            putString("phone", student.phoneNumber)
            putString("university", student.university ?: "")
            putLong("user_id", student.id)
            apply()
        }

        // Verify saved data
        val savedToken = sharedPref.getString("jwt_token", "")
        Log.d("LoginActivity", "Verified saved token: '$savedToken'")
    }

    private fun showError(message: String) {
        errorMessage.text = message
        errorMessage.visibility = View.VISIBLE
    }

    private fun navigateToHome() {
        Toast.makeText(this, "Login successful!", Toast.LENGTH_SHORT).show()
        startActivity(Intent(this, HomeActivity::class.java))
        finish()
    }
}