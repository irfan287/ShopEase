package com.shopease.app.ui.address

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddressFormScreen(
    onBackClick: () -> Unit,
    onSaved: () -> Unit,
    viewModel: AddressFormViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val address = state.address
    val errors = state.errors

    LaunchedEffect(Unit) {
        viewModel.saved.collect { onSaved() }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (state.isEditing) "Edit address" else "Add address") },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .imePadding() // keep the focused field above the keyboard
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            AddressField(
                label = "Full name",
                value = address.fullName,
                error = errors.fullName,
                onValueChange = { v -> viewModel.updateAddress { it.copy(fullName = v) } },
                capitalization = KeyboardCapitalization.Words
            )
            AddressField(
                label = "Mobile number",
                value = address.phone,
                error = errors.phone,
                // digits only, at most 10
                onValueChange = { v ->
                    viewModel.updateAddress {
                        it.copy(
                            phone = v.filter(Char::isDigit).take(10)
                        )
                    }
                },
                keyboardType = KeyboardType.Phone
            )
            AddressField(
                label = "House no., building, street, area",
                value = address.line,
                error = errors.line,
                onValueChange = { v -> viewModel.updateAddress { it.copy(line = v) } },
                singleLine = false
            )
            AddressField(
                label = "City",
                value = address.city,
                error = errors.city,
                onValueChange = { v -> viewModel.updateAddress { it.copy(city = v) } },
                capitalization = KeyboardCapitalization.Words
            )
            AddressField(
                label = "State",
                value = address.state,
                error = errors.state,
                onValueChange = { v -> viewModel.updateAddress { it.copy(state = v) } },
                capitalization = KeyboardCapitalization.Words
            )
            AddressField(
                label = "Pincode",
                value = address.pincode,
                error = errors.pincode,
                // digits only, at most 6
                onValueChange = { v ->
                    viewModel.updateAddress {
                        it.copy(
                            pincode = v.filter(Char::isDigit).take(6)
                        )
                    }
                },
                keyboardType = KeyboardType.Number,
                imeAction = ImeAction.Done
            )

            Row(verticalAlignment = Alignment.CenterVertically) {
                Checkbox(
                    checked = address.isDefault || state.wasDefault,
                    onCheckedChange = { checked -> viewModel.updateAddress { it.copy(isDefault = checked) } },
                    enabled = !state.wasDefault
                )
                Text(
                    text = if (state.wasDefault) "This is your default address" else "Set as default address",
                    style = MaterialTheme.typography.bodyMedium
                )
            }

            Spacer(modifier = Modifier.height(8.dp))
            Button(
                onClick = viewModel::save,
                enabled = !state.isSaving,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
            ) {
                if (state.isSaving) {
                    CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                } else {
                    Text(if (state.isEditing) "Save changes" else "Save address")
                }
            }
        }
    }
}

@Composable
private fun AddressField(
    label: String,
    value: String,
    error: String?,
    onValueChange: (String) -> Unit,
    keyboardType: KeyboardType = KeyboardType.Text,
    capitalization: KeyboardCapitalization = KeyboardCapitalization.Sentences,
    imeAction: ImeAction = ImeAction.Next,
    singleLine: Boolean = true
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        isError = error != null,
        supportingText = error?.let { { Text(it) } },
        singleLine = singleLine,
        maxLines = if (singleLine) 1 else 3,
        keyboardOptions = KeyboardOptions(
            keyboardType = keyboardType,
            capitalization = capitalization,
            imeAction = imeAction
        ),
        modifier = Modifier.fillMaxWidth()
    )
}
