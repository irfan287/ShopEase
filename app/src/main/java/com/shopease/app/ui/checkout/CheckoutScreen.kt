package com.shopease.app.ui.checkout

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.shopease.app.data.model.Address
import com.shopease.app.data.model.CheckoutSummary
import com.shopease.app.data.model.CouponCalculator
import com.shopease.app.data.model.PaymentMethod
import com.shopease.app.ui.util.formatInr

private val SavingsGreen = Color(0xFF2E7D32)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CheckoutScreen(
    onBackClick: () -> Unit,
    onAddAddressClick: () -> Unit,
    onOrderPlaced: () -> Unit,
    viewModel: CheckoutViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    // Android 13+: ask once for permission to show order updates (checkout works even if denied)
    val checkoutContext = LocalContext.current
    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { /* allowed or denied - nothing else to do */ }

    LaunchedEffect(Unit) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(
                checkoutContext,
                Manifest.permission.POST_NOTIFICATIONS
            )
            != PackageManager.PERMISSION_GRANTED
        ) {
            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    LaunchedEffect(Unit) {
        viewModel.orderPlaced.collect { onOrderPlaced() }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Checkout") },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        },
        bottomBar = {
            Surface(tonalElevation = 3.dp, shadowElevation = 8.dp) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(16.dp)
                ) {
                    state.error?.let {
                        Text(
                            text = it,
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.padding(bottom = 8.dp)
                        )
                    }
                    Button(
                        onClick = viewModel::placeOrder,
                        enabled = !state.isPlacing && state.items.isNotEmpty(),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                    ) {
                        if (state.isPlacing) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                strokeWidth = 2.dp
                            )
                        } else {
                            Text("Place order · ${formatInr(state.summary.grandTotal)}")
                        }
                    }
                }
            }
        }
    ) { innerPadding ->
        if (state.isLoading) {
            Box(
                Modifier
                    .fillMaxSize()
                    .padding(innerPadding), contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
            return@Scaffold
        }
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // 1. Delivery address
            Section(title = "1. Delivery address") {
                if (state.addresses.isEmpty()) {
                    Text(
                        "You have no saved address yet.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    state.addresses.forEach { address ->
                        AddressOption(
                            address = address,
                            selected = address.id == state.deliveryAddress?.id,
                            onSelect = { viewModel.selectDeliveryAddress(address.id) }
                        )
                    }
                }
                TextButton(onClick = onAddAddressClick) {
                    Icon(
                        Icons.Filled.Add,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(4.dp))
                    Text("Add a new address")
                }
            }

            // 2. Billing address
            Section(title = "2. Billing address") {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(
                        checked = state.billingSameAsDelivery,
                        onCheckedChange = viewModel::setBillingSameAsDelivery
                    )
                    Text("Same as delivery address", style = MaterialTheme.typography.bodyMedium)
                }
                if (!state.billingSameAsDelivery) {
                    state.addresses.forEach { address ->
                        AddressOption(
                            address = address,
                            selected = address.id == state.billingAddress?.id,
                            onSelect = { viewModel.selectBillingAddress(address.id) }
                        )
                    }
                }
            }

            // 3. Coupon
            Section(title = "3. Coupon") {
                val applied = state.appliedCoupon
                if (applied != null) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${applied.code} applied",
                                fontWeight = FontWeight.SemiBold,
                                color = SavingsGreen
                            )
                            Text(applied.message, style = MaterialTheme.typography.bodySmall)
                        }
                        TextButton(onClick = viewModel::removeCoupon) { Text("Remove") }
                    }
                } else {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        OutlinedTextField(
                            value = state.couponInput,
                            onValueChange = viewModel::onCouponInputChange,
                            label = { Text("Coupon code") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(Modifier.width(8.dp))
                        Button(onClick = viewModel::applyCoupon) { Text("Apply") }
                    }
                    state.couponMessage?.let {
                        Text(
                            text = it,
                            style = MaterialTheme.typography.bodySmall,
                            color = if (state.couponIsError) MaterialTheme.colorScheme.error else SavingsGreen
                        )
                    }
                    Text("Available coupons", style = MaterialTheme.typography.labelLarge)
                    CouponCalculator.availableCoupons.forEach { coupon ->
                        AssistChip(
                            onClick = { viewModel.onCouponInputChange(coupon.code) },
                            label = { Text("${coupon.code} – ${coupon.description}") }
                        )
                    }
                }
            }

            // 4. Payment
            Section(title = "4. Payment method") {
                PaymentMethod.entries.forEach { method ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .selectable(
                                selected = state.paymentMethod == method,
                                onClick = { viewModel.selectPaymentMethod(method) },
                                role = Role.RadioButton
                            ),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(selected = state.paymentMethod == method, onClick = null)
                        Spacer(Modifier.width(8.dp))
                        Text(method.label, style = MaterialTheme.typography.bodyLarge)
                    }
                }
                Text(
                    "Payments are simulated in this app. No money is charged.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            // 5. Order summary
            Section(title = "5. Order summary") {
                SummaryRows(state.summary)
            }
        }
    }
}

@Composable
private fun Section(title: String, content: @Composable ColumnScope.() -> Unit) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )
            content()
        }
    }
}

@Composable
private fun AddressOption(address: Address, selected: Boolean, onSelect: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .selectable(selected = selected, onClick = onSelect, role = Role.RadioButton),
        verticalAlignment = Alignment.Top
    ) {
        RadioButton(selected = selected, onClick = null, modifier = Modifier.padding(top = 2.dp))
        Spacer(Modifier.width(8.dp))
        Column {
            Text(
                text = if (address.isDefault) "${address.fullName} (Default)" else address.fullName,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                "${address.line}, ${address.city}, ${address.state} - ${address.pincode}",
                style = MaterialTheme.typography.bodySmall
            )
            Text("Phone: ${address.phone}", style = MaterialTheme.typography.bodySmall)
        }
    }
}

@Composable
private fun SummaryRows(summary: CheckoutSummary) {
    SummaryRow(
        "Price (${summary.itemCount} ${if (summary.itemCount == 1) "item" else "items"})",
        formatInr(summary.subtotal)
    )
    if (summary.discount > 0) {
        SummaryRow("Coupon discount", "− ${formatInr(summary.discount)}", color = SavingsGreen)
    }
    SummaryRow("GST (18%)", formatInr(summary.gst))
    SummaryRow("Shipping", if (summary.shipping == 0.0) "FREE" else formatInr(summary.shipping))
    HorizontalDivider()
    SummaryRow("Total", formatInr(summary.grandTotal), bold = true)
}

@Composable
private fun SummaryRow(
    label: String,
    value: String,
    bold: Boolean = false,
    color: Color = Color.Unspecified
) {
    Row(modifier = Modifier.fillMaxWidth()) {
        Text(
            label,
            modifier = Modifier.weight(1f),
            fontWeight = if (bold) FontWeight.Bold else FontWeight.Normal,
            color = color
        )
        Text(value, fontWeight = if (bold) FontWeight.Bold else FontWeight.Normal, color = color)
    }
}