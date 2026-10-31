package com.shopease.app

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.shopease.app.data.repository.AiRepository
import com.shopease.app.data.repository.AuthRepository
import com.shopease.app.ui.navigation.Screen
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import retrofit2.HttpException
import javax.inject.Inject

@HiltViewModel
class MainViewModel @Inject constructor(
    authRepository: AuthRepository,
    aiRepository: AiRepository // TEMPORARY (Day 10 Gemini test) – remove on Day 11
) : ViewModel() {

    // null while we check the saved session
    private val _startDestination = MutableStateFlow<String?>(null)
    val startDestination: StateFlow<String?> = _startDestination.asStateFlow()

    init {
        viewModelScope.launch {
            val user = authRepository.currentUser.first()
            _startDestination.value = if (user != null) Screen.Home.route else Screen.Login.route
        }

        // ---------- TEMPORARY (Day 10): Gemini connection test – remove on Day 11 ----------
        viewModelScope.launch {
            aiRepository.askGemini("Suggest one smartphone under ₹20,000 in one line.")
                .onSuccess { reply -> Log.d("GeminiTest", "Reply: $reply") }
                .onFailure { error ->
                    val details = (error as? HttpException)?.response()?.errorBody()?.string()
                    Log.e("GeminiTest", "Failed: ${error.message} | $details", error)
                }
        }
    }
}
