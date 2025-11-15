package com.example.hostelhive

import androidx.lifecycle.ViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.io.IOException

class HostelViewModel : ViewModel() {
    private val _hostelState = MutableLiveData<HostelState>(HostelState.Idle)
    val hostelState: LiveData<HostelState> = _hostelState

    fun searchHostels(location: String, minPrice: Int, maxPrice: Int) {
        _hostelState.value = HostelState.Loading

        viewModelScope.launch {
            try {
                val response = RetrofitClient.apiService.searchHostels(location, minPrice, maxPrice)
                _hostelState.value = HostelState.Success(response)
            } catch (e: HttpException) {
                val errorMessage = when (e.code()) {
                    404 -> "No hostels found"
                    500 -> "Server error. Please try again later"
                    else -> "Error: ${e.message()}"
                }
                _hostelState.value = HostelState.Error(errorMessage)
            } catch (e: IOException) {
                _hostelState.value = HostelState.Error("Network error. Please check your connection")
            } catch (e: Exception) {
                _hostelState.value = HostelState.Error("Error: ${e.message}")
            }
        }
    }
}
