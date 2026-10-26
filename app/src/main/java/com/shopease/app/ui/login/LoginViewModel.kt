package com.shopease.app.ui.login

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.shopease.app.data.repository.AuthRepository
import com.shopease.app.data.repository.InvalidCredentialsException
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class LoginViewModel @Inject constructor(
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(LoginUiState())
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

    // One-time event: tells the screen to navigate after a successful login
    private val _loginSuccess = MutableSharedFlow<Unit>()
    val loginSuccess: SharedFlow<Unit> = _loginSuccess.asSharedFlow()

    fun onUsernameChange(value: String) {
        _uiState.update { it.copy(username = value, errorMessage = null) }
    }

    fun onPasswordChange(value: String) {
        _uiState.update { it.copy(password = value, errorMessage = null) }
    }

    fun useDemoAccount() {
        _uiState.update {
            it.copy(username = DEMO_USERNAME, password = DEMO_PASSWORD, errorMessage = null)
        }
    }

    fun login() {
        val state = _uiState.value
        if (state.isLoading) return

        val validationError = LoginValidator.validate(state.username, state.password)
        if (validationError != null) {
            _uiState.update { it.copy(errorMessage = validationError) }
            return
        }

        _uiState.update { it.copy(isLoading = true, errorMessage = null) }
        viewModelScope.launch {
            authRepository.login(state.username, state.password)
                .onSuccess {
                    _uiState.update { it.copy(isLoading = false) }
                    _loginSuccess.emit(Unit)
                }
                .onFailure { error ->
                    val message = if (error is InvalidCredentialsException) {
                        "Invalid username or password."
                    } else {
                        "Could not connect. Please check your internet connection."
                    }
                    _uiState.update { it.copy(isLoading = false, errorMessage = message) }
                }
        }
    }

    companion object {
        private const val DEMO_USERNAME = "emilys"
        private const val DEMO_PASSWORD = "emilyspass"
    }
}
