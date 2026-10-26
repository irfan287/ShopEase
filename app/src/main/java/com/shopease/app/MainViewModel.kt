package com.shopease.app

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.shopease.app.data.repository.AuthRepository
import com.shopease.app.ui.navigation.Screen
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class MainViewModel @Inject constructor(
    authRepository: AuthRepository
) : ViewModel() {

    // null while we check the saved session
    private val _startDestination = MutableStateFlow<String?>(null)
    val startDestination: StateFlow<String?> = _startDestination.asStateFlow()

    init {
        viewModelScope.launch {
            val user = authRepository.currentUser.first()
            _startDestination.value = if (user != null) Screen.Home.route else Screen.Login.route
        }
    }
}