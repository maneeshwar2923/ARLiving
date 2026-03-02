package com.aishwaryaresidences.viewmodels

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.aishwaryaresidences.models.Complaint
import com.aishwaryaresidences.repository.ComplaintRepository
import kotlinx.coroutines.launch

/**
 * ViewModel for Complaint screen.
 *
 * MAD Unit 5: MVVM with full CRUD operations.
 * MAD Unit 4: Context Menu delete support.
 */
class ComplaintViewModel : ViewModel() {

    private val repository = ComplaintRepository()

    private val _complaints = MutableLiveData<List<Complaint>>()
    val complaints: LiveData<List<Complaint>> = _complaints

    private val _createResult = MutableLiveData<Result<Complaint>>()
    val createResult: LiveData<Result<Complaint>> = _createResult

    private val _isLoading = MutableLiveData(false)
    val isLoading: LiveData<Boolean> = _isLoading

    private val _error = MutableLiveData<String?>()
    val error: LiveData<String?> = _error

    fun loadComplaints(userId: String) {
        _isLoading.value = true
        viewModelScope.launch {
            val result = repository.getComplaints(userId)
            result.onSuccess { _complaints.value = it }
            result.onFailure { _error.value = it.message }
            _isLoading.value = false
        }
    }

    fun createComplaint(complaint: Complaint) {
        _isLoading.value = true
        viewModelScope.launch {
            val result = repository.createComplaint(complaint)
            _createResult.value = result
            _isLoading.value = false
        }
    }

    /** Delete complaint - triggered from Context Menu (Unit 4) */
    fun deleteComplaint(complaintId: String, userId: String) {
        viewModelScope.launch {
            repository.deleteComplaint(complaintId)
            loadComplaints(userId) // Refresh list
        }
    }
}
