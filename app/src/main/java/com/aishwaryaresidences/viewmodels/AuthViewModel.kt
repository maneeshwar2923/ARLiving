package com.aishwaryaresidences.viewmodels

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.aishwaryaresidences.repository.AuthRepository
import com.google.gson.JsonObject
import kotlinx.coroutines.launch

/**
 * ViewModel for authentication (Login & Registration).
 *
 * MAD Unit 5: MVVM architecture - ViewModel with LiveData.
 * Handles sign up and sign in operations, exposing results via LiveData.
 */
class AuthViewModel : ViewModel() {

    private val repository = AuthRepository()

    private val _authResult = MutableLiveData<Result<JsonObject>>()
    val authResult: LiveData<Result<JsonObject>> = _authResult

    private val _isLoading = MutableLiveData(false)
    val isLoading: LiveData<Boolean> = _isLoading

    /** Attempt sign in with email and password */
    fun signIn(email: String, password: String) {
        _isLoading.value = true
        viewModelScope.launch {
            val result = repository.signIn(email, password)
            _authResult.value = result
            _isLoading.value = false
        }
    }

    /** Attempt sign up with email and password */
    fun signUp(email: String, password: String) {
        _isLoading.value = true
        viewModelScope.launch {
            val result = repository.signUp(email, password)
            _authResult.value = result
            _isLoading.value = false
        }
    }
}
