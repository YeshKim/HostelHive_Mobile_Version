
package com.example.hostelhive

data class BookingRequest(
    val hostelId: Long,
    val studentId: Long,
    val roomId: Long,
    val startDate: String,
    val endDate: String,
    val status: String = "pending"
)