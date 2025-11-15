package com.example.hostelhive

sealed class HostelState {
    object Idle : HostelState()
    object Loading : HostelState()
    data class Success(val hostels: List<Hostel>) : HostelState()
    data class Error(val message: String) : HostelState()
}