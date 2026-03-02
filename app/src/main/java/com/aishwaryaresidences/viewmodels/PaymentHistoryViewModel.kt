package com.aishwaryaresidences.viewmodels

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.aishwaryaresidences.models.Payment
import com.aishwaryaresidences.repository.PaymentRepository
import kotlinx.coroutines.launch

/**
 * ViewModel for Payment History screen.
 *
 * MAD Unit 5: MVVM with RecyclerView list data.
 * MAD Unit 4: Supports PopupMenu sorting by date/status.
 */
class PaymentHistoryViewModel : ViewModel() {

    private val repository = PaymentRepository()

    private val _payments = MutableLiveData<List<Payment>>()
    val payments: LiveData<List<Payment>> = _payments

    private val _isLoading = MutableLiveData(false)
    val isLoading: LiveData<Boolean> = _isLoading

    private val _error = MutableLiveData<String?>()
    val error: LiveData<String?> = _error

    fun loadPayments(userId: String) {
        _isLoading.value = true
        viewModelScope.launch {
            val result = repository.getPayments(userId)
            result.onSuccess { _payments.value = it }
            result.onFailure { _error.value = it.message }
            _isLoading.value = false
        }
    }

    /** Sort payments by date (newest first) - Popup Menu action */
    fun sortByDate() {
        _payments.value = _payments.value?.sortedByDescending { it.createdAt }
    }

    /** Sort payments by status - Popup Menu action */
    fun sortByStatus() {
        _payments.value = _payments.value?.sortedBy { it.status }
    }
}
