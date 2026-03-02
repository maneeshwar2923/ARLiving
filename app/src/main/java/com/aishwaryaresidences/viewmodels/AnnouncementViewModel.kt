package com.aishwaryaresidences.viewmodels

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.aishwaryaresidences.models.Announcement
import com.aishwaryaresidences.repository.AnnouncementRepository
import kotlinx.coroutines.launch

/**
 * ViewModel for Announcements screen.
 * MAD Unit 5: MVVM with LiveData-backed RecyclerView list.
 */
class AnnouncementViewModel : ViewModel() {

    private val repository = AnnouncementRepository()

    private val _announcements = MutableLiveData<List<Announcement>>()
    val announcements: LiveData<List<Announcement>> = _announcements

    private val _isLoading = MutableLiveData(false)
    val isLoading: LiveData<Boolean> = _isLoading

    private val _error = MutableLiveData<String?>()
    val error: LiveData<String?> = _error

    fun loadAnnouncements() {
        _isLoading.value = true
        viewModelScope.launch {
            val result = repository.getAnnouncements()
            result.onSuccess { _announcements.value = it }
            result.onFailure { _error.value = it.message }
            _isLoading.value = false
        }
    }
}
