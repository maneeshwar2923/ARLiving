package com.aishwaryaresidences.viewmodels

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.aishwaryaresidences.models.Menu
import com.aishwaryaresidences.repository.MenuRepository
import kotlinx.coroutines.launch

/**
 * ViewModel for Weekly Menu screen.
 *
 * MAD Unit 5: MVVM with LiveData for menu data.
 * MAD Unit 3: Data displayed in HorizontalScrollView with CardView.
 */
class MenuViewModel : ViewModel() {

    private val repository = MenuRepository()

    private val _weeklyMenu = MutableLiveData<List<Menu>>()
    val weeklyMenu: LiveData<List<Menu>> = _weeklyMenu

    private val _isLoading = MutableLiveData(false)
    val isLoading: LiveData<Boolean> = _isLoading

    private val _error = MutableLiveData<String?>()
    val error: LiveData<String?> = _error

    // Poll State
    private val _pollStatus = MutableLiveData<com.aishwaryaresidences.models.MealPoll?>()
    val pollStatus: LiveData<com.aishwaryaresidences.models.MealPoll?> = _pollStatus

    private val _pollSubmitSuccess = MutableLiveData<Boolean>()
    val pollSubmitSuccess: LiveData<Boolean> = _pollSubmitSuccess

    fun loadWeeklyMenu() {
        _isLoading.value = true
        viewModelScope.launch {
            val result = repository.getWeeklyMenu()
            result.onSuccess { menus ->
                if (menus.isNotEmpty()) {
                    _weeklyMenu.value = menus
                } else {
                    // Fallback: show sample menus when Supabase table is empty
                    _weeklyMenu.value = getSampleMenus()
                }
            }
            result.onFailure {
                _error.value = it.message
                // Still show sample data so UI isn't blank
                _weeklyMenu.value = getSampleMenus()
            }
            _isLoading.value = false
        }
    }

    /**
     * Sample weekly menu for Indian PG — realistic south-Indian + north-Indian mix.
     * Used as fallback when no admin has populated the Supabase menus table yet.
     */
    private fun getSampleMenus(): List<Menu> = listOf(
        Menu(id = "1", dayOfWeek = "Monday",
            breakfast = "Idli, Sambar, Coconut Chutney, Coffee/Tea",
            lunch = "Rice, Dal Fry, Aloo Gobi, Rasam, Curd, Papad",
            snacks = "Bread Pakora, Masala Chai",
            dinner = "Chapati, Paneer Butter Masala, Jeera Rice, Salad"),
        Menu(id = "2", dayOfWeek = "Tuesday",
            breakfast = "Poha, Toast, Juice",
            lunch = "Rice, Sambar, Beans Poriyal, Buttermilk, Pickle",
            snacks = "Vada Pav, Tea",
            dinner = "Chapati, Chole Bhature, Pulao, Raita"),
        Menu(id = "3", dayOfWeek = "Wednesday",
            breakfast = "Dosa, Tomato Chutney, Potato Masala, Filter Coffee",
            lunch = "Rice, Rajma Curry, Cabbage Sabzi, Rasam, Curd",
            snacks = "Samosa, Mint Chutney, Chai",
            dinner = "Chapati, Dal Makhani, Veg Fried Rice, Salad"),
        Menu(id = "4", dayOfWeek = "Thursday",
            breakfast = "Upma, Coconut Chutney, Banana, Tea",
            lunch = "Rice, Kadai Paneer, Kootu, Papad, Curd",
            snacks = "Biscuits, Milk / Bournvita",
            dinner = "Pulka, Mixed Veg Curry, Jeera Rice, Curd Rice"),
        Menu(id = "5", dayOfWeek = "Friday",
            breakfast = "Puri, Aloo Bhaji, Pickle, Coffee/Tea",
            lunch = "Veg Biryani, Raita, Mirchi Ka Salan",
            snacks = "Onion Pakoda, Tomato Sauce, Tea",
            dinner = "Chapati, Palak Paneer, Dal Rice, Salad"),
        Menu(id = "6", dayOfWeek = "Saturday",
            breakfast = "Rava Dosa, Sambar, Chutney, Filter Coffee",
            lunch = "Rice, Drumstick Sambar, Potato Fry, Appalam, Curd",
            snacks = "Maggi Noodles, Juice",
            dinner = "Chapati, Mushroom Masala, Pulao, Raita"),
        Menu(id = "7", dayOfWeek = "Sunday",
            breakfast = "Aloo Paratha, Curd, Pickle",
            lunch = "Special Meals: Rice, Paneer Tikka, Sambar, Rasam, Poriyal, Payasam, Papad, Curd",
            snacks = "Cake / Pastry, Cold Coffee",
            dinner = "Chapati, Dal Tadka, Veg Noodles, Gulab Jamun")
    )

    fun checkTodayPoll(userId: String) {
        viewModelScope.launch {
            val dateStr = java.time.LocalDate.now().toString()
            val result = repository.getTodayMealPoll(userId, dateStr, "Dinner") // Defaulting to Dinner for presentation
            if (result.isSuccess) {
                _pollStatus.value = result.getOrNull()
            }
        }
    }

    fun submitMealPoll(userId: String, willDine: Boolean) {
        _isLoading.value = true
        viewModelScope.launch {
            val dateStr = java.time.LocalDate.now().toString()
            val poll = com.aishwaryaresidences.models.MealPoll(
                userId = userId,
                pollDate = dateStr,
                mealType = "Dinner", // Hardcoded for presentation demo
                willDine = willDine
            )
            
            val result = repository.submitMealPoll(poll)
            if (result.isSuccess) {
                _pollSubmitSuccess.value = true
                _pollStatus.value = poll
            } else {
                _error.value = "Failed to submit poll."
                _pollSubmitSuccess.value = false
            }
            _isLoading.value = false
        }
    }
}
