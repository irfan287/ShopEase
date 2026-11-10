package com.shopease.app.ui.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.shopease.app.data.model.User
import com.shopease.app.data.repository.AuthRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

// State of the "edit name" form on Account details
data class EditNameState(
    val isEditing: Boolean = false,
    val name: String = "",
    val error: String? = null,
    val isSaving: Boolean = false
)

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val authRepository: AuthRepository
) : ViewModel() {

    // The logged-in user, read from the DataStore session
    val user: StateFlow<User?> = authRepository.currentUser
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = null
        )

    // One-time event: tells the screen to go back to Login
    private val _loggedOut = MutableSharedFlow<Unit>()
    val loggedOut: SharedFlow<Unit> = _loggedOut.asSharedFlow()

    private var isLoggingOut = false

    fun logout() {
        if (isLoggingOut) return
        isLoggingOut = true
        viewModelScope.launch {
            authRepository.logout() // clears the session and the cart
            _loggedOut.emit(Unit)
        }
    }

    private val _editState = MutableStateFlow(EditNameState())
    val editState: StateFlow<EditNameState> = _editState.asStateFlow()

    // One-time messages for a snackbar, e.g. "Name updated"
    private val _messages = MutableSharedFlow<String>()
    val messages: SharedFlow<String> = _messages.asSharedFlow()

    fun startEditing() {
        _editState.value = EditNameState(isEditing = true, name = user.value?.fullName.orEmpty())
    }

    fun onNameChange(name: String) {
        _editState.update { it.copy(name = name, error = null) }
    }

    fun cancelEditing() {
        _editState.value = EditNameState()
    }

    fun saveName() {
        val state = _editState.value
        if (state.isSaving) return
        val error = ProfileNameValidator.validate(state.name)
        if (error != null) {
            _editState.update { it.copy(error = error) }
            return
        }
        _editState.update { it.copy(isSaving = true) }
        viewModelScope.launch {
            authRepository.updateFullName(state.name)
                .onSuccess {
                    _editState.value = EditNameState()
                    _messages.emit("Name updated")
                }
                .onFailure {
                    _editState.update {
                        it.copy(
                            isSaving = false,
                            error = "Could not update your name. Please try again."
                        )
                    }
                }
        }
    }
}
