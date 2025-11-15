package com.example.hostelhive
data class PaymentRequest(
    val bookingId: Long,
    val phoneNumber: String,
    val amount: Double
)