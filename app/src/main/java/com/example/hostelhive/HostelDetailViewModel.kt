package com.example.hostelhive

import androidx.lifecycle.ViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.io.IOException

sealed class HostelDetailState {
    object Idle : HostelDetailState()
    object Loading : HostelDetailState()
    data class Success(val hostel: Hostel) : HostelDetailState()
    data class Error(val message: String) : HostelDetailState()
}

class HostelDetailViewModel : ViewModel() {
    private val _hostelDetailState = MutableLiveData<HostelDetailState>(HostelDetailState.Idle)
    val hostelDetailState: LiveData<HostelDetailState> = _hostelDetailState

    fun fetchHostelDetails(hostelId: Long) {
        _hostelDetailState.value = HostelDetailState.Loading

        viewModelScope.launch {
            try {
                val response = RetrofitClient.apiService.getHostelDetails(hostelId)
                _hostelDetailState.value = HostelDetailState.Success(response)
            } catch (e: HttpException) {
                val errorMessage = when (e.code()) {
                    404 -> "Hostel not found"
                    500 -> "Server error. Please try again later"
                    else -> "Error: ${e.message()}"
                }
                _hostelDetailState.value = HostelDetailState.Error(errorMessage)
            } catch (e: IOException) {
                _hostelDetailState.value = HostelDetailState.Error("Network error. Please check your connection")
            } catch (e: Exception) {
                _hostelDetailState.value = HostelDetailState.Error("Error: ${e.message}")
            }
        }
    }
}