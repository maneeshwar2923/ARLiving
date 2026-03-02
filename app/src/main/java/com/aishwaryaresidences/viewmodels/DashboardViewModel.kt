package com.aishwaryaresidences.viewmodels

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel

/**
 * ViewModel for Dashboard screen.
 *
 * MAD Unit 5: MVVM ViewModel providing dashboard summary data.
 * Holds user greeting, quick stats, and navigation triggers.
 */
class DashboardViewModel : ViewModel() {

    private val _userName = MutableLiveData<String>()
    val userName: LiveData<String> = _userName

    private val _pendingRent = MutableLiveData<Double>()
    val pendingRent: LiveData<Double> = _pendingRent

    private val _openComplaints = MutableLiveData<Int>()
    val openComplaints: LiveData<Int> = _openComplaints

    private val _newAnnouncements = MutableLiveData<Int>()
    val newAnnouncements: LiveData<Int> = _newAnnouncements

    fun setUserName(name: String) {
        _userName.value = name
    }

    fun setDashboardStats(rent: Double, complaints: Int, announcements: Int) {
        _pendingRent.value = rent
        _openComplaints.value = complaints
        _newAnnouncements.value = announcements
    }
}
