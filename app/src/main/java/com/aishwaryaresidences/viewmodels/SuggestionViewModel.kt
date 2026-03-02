package com.aishwaryaresidences.viewmodels

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.aishwaryaresidences.models.Suggestion
import com.aishwaryaresidences.repository.SuggestionRepository
import kotlinx.coroutines.launch

/**
 * ViewModel for Suggestion screen.
 * MAD Unit 5: MVVM with CRUD operations and RecyclerView list.
 */
class SuggestionViewModel : ViewModel() {

    private val repository = SuggestionRepository()

    private val _suggestions = MutableLiveData<List<Suggestion>>()
    val suggestions: LiveData<List<Suggestion>> = _suggestions

    private val _createResult = MutableLiveData<Result<Suggestion>>()
    val createResult: LiveData<Result<Suggestion>> = _createResult

    private val _isLoading = MutableLiveData(false)
    val isLoading: LiveData<Boolean> = _isLoading

    fun loadSuggestions(userId: String) {
        _isLoading.value = true
        viewModelScope.launch {
            val result = repository.getSuggestions(userId)
            result.onSuccess { _suggestions.value = it }
            _isLoading.value = false
        }
    }

    fun createSuggestion(suggestion: Suggestion) {
        _isLoading.value = true
        viewModelScope.launch {
            val result = repository.createSuggestion(suggestion)
            _createResult.value = result
            _isLoading.value = false
        }
    }
}
