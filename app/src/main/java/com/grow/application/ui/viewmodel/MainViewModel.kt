package com.grow.application.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.navigation.NavHostController
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import com.grow.application.ui.navigation.Routes

class MainViewModel : ViewModel() {
    private val _selectedTab = MutableStateFlow(0)
    val selectedTab: StateFlow<Int> = _selectedTab

    fun selectTab(tab: Int, navController: NavHostController) {
        _selectedTab.value = tab
        when (tab) {
            0 -> navController.navigate(Routes.PLANT_LIST) {
                popUpTo(Routes.PLANT_LIST) { inclusive = true }
            }
        }
    }
}
