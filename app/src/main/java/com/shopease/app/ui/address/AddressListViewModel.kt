package com.shopease.app.ui.address

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.shopease.app.data.model.Address
import com.shopease.app.data.repository.AddressRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AddressListViewModel @Inject constructor(
    private val addressRepository: AddressRepository
) : ViewModel() {

    // null while loading, then the user's addresses (default first)
    val addresses: StateFlow<List<Address>?> = addressRepository.addresses
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    // One-time messages for a snackbar
    private val _messages = MutableSharedFlow<String>()
    val messages: SharedFlow<String> = _messages.asSharedFlow()

    fun delete(address: Address) {
        viewModelScope.launch {
            addressRepository.delete(address.id)
            _messages.emit("Address deleted")
        }
    }

    fun setDefault(address: Address) {
        viewModelScope.launch {
            addressRepository.setDefault(address.id)
            _messages.emit("Default address updated")
        }
    }
}
