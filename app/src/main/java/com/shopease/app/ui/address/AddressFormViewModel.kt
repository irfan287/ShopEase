package com.shopease.app.ui.address

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.shopease.app.data.model.Address
import com.shopease.app.data.repository.AddressRepository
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

data class AddressFormState(
    val address: Address = Address(
        fullName = "",
        phone = "",
        line = "",
        city = "",
        state = "",
        pincode = ""
    ),
    val errors: AddressErrors = AddressErrors(),
    val isEditing: Boolean = false,
    val wasDefault: Boolean = false,   // a default address can't be un-defaulted here
    val isSaving: Boolean = false
)

@HiltViewModel
class AddressFormViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val addressRepository: AddressRepository
) : ViewModel() {

    // 0 = add a new address, otherwise the id of the address to edit
    private val addressId: Int = savedStateHandle["addressId"] ?: 0

    private val _state = MutableStateFlow(AddressFormState(isEditing = addressId != 0))
    val state: StateFlow<AddressFormState> = _state.asStateFlow()

    // One-time event: saved, go back to the list
    private val _saved = MutableSharedFlow<Unit>()
    val saved: SharedFlow<Unit> = _saved.asSharedFlow()

    init {
        if (addressId != 0) {
            viewModelScope.launch {
                addressRepository.getAddress(addressId)?.let { address ->
                    _state.update { it.copy(address = address, wasDefault = address.isDefault) }
                }
            }
        }
    }

    // One function for every field: the screen passes how to change the address
    fun updateAddress(change: (Address) -> Address) {
        _state.update { it.copy(address = change(it.address), errors = AddressErrors()) }
    }

    fun save() {
        val current = _state.value
        if (current.isSaving) return
        val errors = AddressValidator.validate(current.address)
        if (!errors.isValid) {
            _state.update { it.copy(errors = errors) }
            return
        }
        _state.update { it.copy(isSaving = true) }
        viewModelScope.launch {
            addressRepository.save(current.address)
            _saved.emit(Unit)
        }
    }
}
