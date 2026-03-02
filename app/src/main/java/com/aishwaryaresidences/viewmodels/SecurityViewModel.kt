package com.aishwaryaresidences.viewmodels

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.aishwaryaresidences.models.GatePass
import com.aishwaryaresidences.repository.SecurityRepository
import kotlinx.coroutines.launch

/**
 * ViewModel for Autonomous Security.
 * Manages the state for Gate Passes (e.g. Late Entry Requests).
 */
class SecurityViewModel : ViewModel() {

    private val repository = SecurityRepository()

    private val _gatePasses = MutableLiveData<List<GatePass>>()
    val gatePasses: LiveData<List<GatePass>> = _gatePasses

    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading

    private val _error = MutableLiveData<String?>()
    val error: LiveData<String?> = _error
    
    private val _passCreated = MutableLiveData<GatePass?>()
    val passCreated: LiveData<GatePass?> = _passCreated

    fun loadGatePasses(userId: String) {
        _isLoading.value = true
        _error.value = null
        viewModelScope.launch {
            val result = repository.getGatePasses(userId)
            if (result.isSuccess) {
                _gatePasses.value = result.getOrNull() ?: emptyList()
            } else {
                _error.value = result.exceptionOrNull()?.message ?: "Failed to load gate passes"
            }
            _isLoading.value = false
        }
    }

    fun requestLateEntry(userId: String) {
        _isLoading.value = true
        _error.value = null
        viewModelScope.launch {
            val pass = GatePass(
                userId = userId,
                passType = "Late Entry",
                passStatus = "Pending",
                qrData = "ARLIVING-LATE-${System.currentTimeMillis()}-${userId.take(5)}"
            )
            val result = repository.createGatePass(pass)
            if (result.isSuccess) {
                _passCreated.value = result.getOrNull()
                // Refresh list
                loadGatePasses(userId)
            } else {
                _error.value = result.exceptionOrNull()?.message ?: "Failed to request late entry"
            }
            _isLoading.value = false
        }
    }
    
    fun clearPassCreatedEvent() {
        _passCreated.value = null
    }
}
