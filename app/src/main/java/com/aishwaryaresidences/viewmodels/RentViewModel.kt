package com.aishwaryaresidences.viewmodels

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.aishwaryaresidences.models.Payment
import com.aishwaryaresidences.repository.PaymentRepository
import kotlinx.coroutines.launch

/**
 * ViewModel for Rent screen - submit payment entries.
 *
 * MAD Unit 5: MVVM with LiveData & Repository.
 */
class RentViewModel : ViewModel() {

    private val repository = PaymentRepository()

    private val _paymentResult = MutableLiveData<Result<Payment>>()
    val paymentResult: LiveData<Result<Payment>> = _paymentResult

    private val _isLoading = MutableLiveData(false)
    val isLoading: LiveData<Boolean> = _isLoading

    fun submitPayment(payment: Payment) {
        _isLoading.value = true
        viewModelScope.launch {
            val result = repository.createPayment(payment)
            _paymentResult.value = result
            _isLoading.value = false
        }
    }
}
