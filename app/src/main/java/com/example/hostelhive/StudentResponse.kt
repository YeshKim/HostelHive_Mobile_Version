package com.example.hostelhive

import com.google.gson.annotations.SerializedName

data class StudentResponse(
    val id: Long,
    val fullName: String,
    val email: String,
    val phoneNumber: String,
    val university: String? = null,
    @SerializedName("token")
    val token: String? = null,
    val registeredAt: String? = null,
    val password: String? = null,
    val role: String? = null,
    val enabled: Boolean? = null,
    val authorities: List<Map<String, String>>? = null,
    val username: String? = null,
    val accountNonExpired: Boolean? = null,
    val credentialsNonExpired: Boolean? = null,
    val accountNonLocked: Boolean? = null
)