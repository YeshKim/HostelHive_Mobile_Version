package com.example.hostelhive

data class StudentRegistrationRequest(
    val fullName: String,
    val email: String,
    val phoneNumber: String,
    val password: String,
    val university: String,
    val role: String = "ROLE_STUDENT"
)