// Updated BookingResponse.kt
package com.example.hostelhive

import com.google.gson.annotations.SerializedName

data class BookingResponse(
    val id: Long,
    val hostelId: Long,
    val studentId: Long,
    val roomId: Long,

    @SerializedName("startDate")
    val checkInDate: String,  // Maps "startDate" from JSON → checkInDate in code

    @SerializedName("endDate")
    val checkOutDate: String, // Maps "endDate" from JSON → checkOutDate in code

    val status: String?,
    val createdAt: String?
)