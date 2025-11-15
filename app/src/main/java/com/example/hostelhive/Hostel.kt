package com.example.hostelhive

data class Hostel(
    val id: Long,
    val name: String,
    val location: String,
    val description: String? = null,
    val amenities: List<Amenity>? = null,
    val pricePerMonth: Double,
    val managerId: Long? = null,
    val isVerified: Boolean = false,
    val createdAt: String? = null,
    val imagesBase64: List<String>? = null,
    val propertyType: String? = null,
    val totalRooms: Int? = null,
    val availableRooms: Int? = null,
    val roomType: String? = null,
    val depositAmount: Double? = null,
    val contactPhone: String? = null,
    val alternatePhone: String? = null,
    val contactEmail: String? = null,
    val distance: Double? = null
)

data class Amenity(
    val name: String
)