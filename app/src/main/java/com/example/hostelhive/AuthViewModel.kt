package com.example.hostelhive

import androidx.lifecycle.ViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.io.IOException
import android.util.Log

class AuthViewModel : ViewModel() {
    private val _authState = MutableLiveData<AuthState>(AuthState.Idle)
    val authState: LiveData<AuthState> = _authState

    fun loginStudent(email: String, password: String) {
        // Validation
        if (!validateEmail(email)) {
            _authState.value = AuthState.Error("Invalid email format")
            return
        }

        if (!validatePassword(password)) {
            _authState.value = AuthState.Error("Password must be at least 6 characters")
            return
        }

        _authState.value = AuthState.Loading

        viewModelScope.launch {
            try {
                // Step 1: Login and get token
                val request = StudentLoginRequest(email, password)
                val loginResponse = RetrofitClient.apiService.loginStudent(request)

                Log.d("AuthViewModel", "Login successful, token: ${loginResponse.token.take(20)}...")

                // Step 2: Use token to fetch user details
                val userResponse = RetrofitClient.apiService.getUserDetails("Bearer ${loginResponse.token}")

                Log.d("AuthViewModel", "User details fetched: ${userResponse.email}")

                // Step 3: Combine into StudentResponse with token
                val studentResponse = StudentResponse(
                    id = userResponse.id,
                    fullName = userResponse.fullName,
                    email = userResponse.email,
                    phoneNumber = userResponse.phoneNumber,
                    university = userResponse.university,
                    token = loginResponse.token,  // ← Store the token here!
                    registeredAt = userResponse.registeredAt,
                    role = userResponse.role
                )

                _authState.value = AuthState.Success(studentResponse)
            } catch (e: HttpException) {
                val errorMessage = when (e.code()) {
                    401 -> "Invalid email or password"
                    404 -> "Account not found"
                    500 -> "Server error. Please try again later"
                    else -> "Login failed: ${e.message()}"
                }
                Log.e("AuthViewModel", "HTTP Error ${e.code()}: $errorMessage")
                _authState.value = AuthState.Error(errorMessage)
            } catch (e: IOException) {
                Log.e("AuthViewModel", "Network error: ${e.message}")
                _authState.value = AuthState.Error("Network error. Please check your connection")
            } catch (e: Exception) {
                Log.e("AuthViewModel", "Login error: ${e.message}", e)
                _authState.value = AuthState.Error("Error: ${e.message}")
            }
        }
    }

    fun registerStudent(
        fullName: String,
        email: String,
        phoneNumber: String,
        password: String,
        university: String
    ) {
        // Validation
        if (fullName.length < 2) {
            _authState.value = AuthState.Error("Full name must be at least 2 characters")
            return
        }

        if (!validateEmail(email)) {
            _authState.value = AuthState.Error("Invalid email format")
            return
        }

        if (phoneNumber.length < 10) {
            _authState.value = AuthState.Error("Phone number must be at least 10 digits")
            return
        }

        if (password.length < 8) {
            _authState.value = AuthState.Error("Password must be at least 8 characters")
            return
        }

        if (university.isEmpty() || university == "Select University") {
            _authState.value = AuthState.Error("Please select a university")
            return
        }

        _authState.value = AuthState.Loading

        viewModelScope.launch {
            try {
                val request = StudentRegistrationRequest(
                    fullName = fullName,
                    email = email,
                    phoneNumber = phoneNumber,
                    password = password,
                    university = university
                )
                val response = RetrofitClient.apiService.registerStudent(request)

                // After registration, auto-login
                loginStudent(email, password)
            } catch (e: HttpException) {
                val errorMessage = when (e.code()) {
                    409 -> "Email already exists"
                    400 -> "Invalid registration data"
                    500 -> "Server error. Please try again later"
                    else -> "Registration failed: ${e.message()}"
                }
                _authState.value = AuthState.Error(errorMessage)
            } catch (e: IOException) {
                _authState.value = AuthState.Error("Network error. Please check your connection")
            } catch (e: Exception) {
                _authState.value = AuthState.Error("Error: ${e.message}")
            }
        }
    }

    private fun validateEmail(email: String): Boolean {
        return email.isNotEmpty() && android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()
    }

    private fun validatePassword(password: String): Boolean {
        return password.length >= 6
    }
}