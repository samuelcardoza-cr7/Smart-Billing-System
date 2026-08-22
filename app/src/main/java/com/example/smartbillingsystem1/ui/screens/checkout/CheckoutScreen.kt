package com.example.smartbillingsystem1.ui.screens.checkout

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.CurrencyRupee
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.QrCode
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Splitscreen
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.smartbillingsystem1.domain.model.PaymentMethod
import com.example.smartbillingsystem1.domain.model.SlabSummary
import com.example.smartbillingsystem1.ui.components.AppleButton
import com.example.smartbillingsystem1.ui.components.AppleCard
import com.example.smartbillingsystem1.ui.components.CurrencyText
import com.example.smartbillingsystem1.ui.components.GstBadge
import com.example.smartbillingsystem1.ui.components.rememberHaptic
import com.example.smartbillingsystem1.ui.screens.billing.BreakdownRow
import com.example.smartbillingsystem1.ui.theme.AppleBlue
import com.example.smartbillingsystem1.ui.theme.AppleGreen
import com.example.smartbillingsystem1.ui.theme.AppleOrange
import com.example.smartbillingsystem1.ui.theme.AppleRed
import com.example.smartbillingsystem1.viewmodel.BillingViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CheckoutScreen(
    billingViewModel: BillingViewModel,
    onNavigateBack: () -> Unit,
    onCheckoutSuccess: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by billingViewModel.uiState.collectAsState()
    val scrollState = rememberScrollState()
    val haptic = rememberHaptic()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(uiState.errorMessage) {
        uiState.errorMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            billingViewModel.clearError()
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Checkout & Tax Breakdown",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                    )
                },
                navigationIcon = {
                    IconButton(onClick = {
                        haptic.tick()
                        onNavigateBack()
                    }) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp)
                .verticalScroll(scrollState)
        ) {
            Spacer(modifier = Modifier.height(6.dp))

            // Invoice Details & GST Slabs Card
            AppleCard(
                modifier = Modifier.fillMaxWidth(),
                cornerRadius = 20.dp
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "INVOICE NUMBER",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 10.sp
                                ),
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = uiState.nextInvoiceNumber,
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = AppleBlue
                                )
                            )
                        }

                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = AppleGreen.copy(alpha = 0.12f)
                        ) {
                            Text(
                                text = "Intra-State GST",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = AppleGreen
                                ),
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f))
                    Spacer(modifier = Modifier.height(14.dp))

                    // GST Slab Breakdown Table
                    Text(
                        text = "GST Slab Breakdown (CGST 50% + SGST 50%)",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    // Table Header
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f), RoundedCornerShape(8.dp))
                            .padding(horizontal = 8.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Slab", style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold), modifier = Modifier.weight(1.2f))
                        Text("Taxable", style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold), modifier = Modifier.weight(1.5f), textAlign = TextAlign.End)
                        Text("CGST", style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold), modifier = Modifier.weight(1.3f), textAlign = TextAlign.End)
                        Text("SGST", style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold), modifier = Modifier.weight(1.3f), textAlign = TextAlign.End)
                        Text("Tax", style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold), modifier = Modifier.weight(1.3f), textAlign = TextAlign.End)
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    // Slab Rows
                    uiState.billSummary.slabSummaries.forEach { slab ->
                        SlabTableRow(slab = slab)
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f))
                    Spacer(modifier = Modifier.height(12.dp))

                    // Grand Totals Summary
                    BreakdownRow(label = "Gross Subtotal", amount = uiState.billSummary.grossSubtotal)
                    if (uiState.billSummary.totalDiscount > 0) {
                        BreakdownRow(label = "Total Discount", amount = -uiState.billSummary.totalDiscount, isDiscount = true)
                    }
                    BreakdownRow(label = "Total Taxable Value", amount = uiState.billSummary.totalTaxableAmount)
                    BreakdownRow(label = "Total CGST", amount = uiState.billSummary.totalCgst)
                    BreakdownRow(label = "Total SGST", amount = uiState.billSummary.totalSgst)
                    if (kotlin.math.abs(uiState.billSummary.roundOffAmount) > 0.001) {
                        BreakdownRow(label = "Round Off", amount = uiState.billSummary.roundOffAmount)
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f))
                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Payable Amount",
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 20.sp
                            ),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        CurrencyText(
                            amount = uiState.billSummary.finalPayable,
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold,
                            color = AppleBlue
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Customer Info Card (Optional)
            AppleCard(
                modifier = Modifier.fillMaxWidth(),
                cornerRadius = 18.dp
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Customer Info (Optional)",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedTextField(
                            value = uiState.customerName,
                            onValueChange = { billingViewModel.setCustomerDetails(it, uiState.customerPhone) },
                            placeholder = { Text("Name") },
                            leadingIcon = { Icon(Icons.Default.Person, contentDescription = null, modifier = Modifier.size(18.dp)) },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = uiState.customerPhone,
                            onValueChange = { billingViewModel.setCustomerDetails(uiState.customerName, it) },
                            placeholder = { Text("Phone") },
                            leadingIcon = { Icon(Icons.Default.Phone, contentDescription = null, modifier = Modifier.size(18.dp)) },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Payment Method Selector
            Text(
                text = "Select Payment Method",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                PaymentMethodPill(
                    method = PaymentMethod.CASH,
                    icon = Icons.Default.CurrencyRupee,
                    isSelected = uiState.paymentMethod == PaymentMethod.CASH,
                    onSelect = { billingViewModel.setPaymentMethod(PaymentMethod.CASH) },
                    modifier = Modifier.weight(1f)
                )
                PaymentMethodPill(
                    method = PaymentMethod.UPI,
                    icon = Icons.Default.QrCode,
                    isSelected = uiState.paymentMethod == PaymentMethod.UPI,
                    onSelect = { billingViewModel.setPaymentMethod(PaymentMethod.UPI) },
                    modifier = Modifier.weight(1f)
                )
                PaymentMethodPill(
                    method = PaymentMethod.CARD,
                    icon = Icons.Default.CreditCard,
                    isSelected = uiState.paymentMethod == PaymentMethod.CARD,
                    onSelect = { billingViewModel.setPaymentMethod(PaymentMethod.CARD) },
                    modifier = Modifier.weight(1f)
                )
                PaymentMethodPill(
                    method = PaymentMethod.SPLIT,
                    icon = Icons.Default.Splitscreen,
                    isSelected = uiState.paymentMethod == PaymentMethod.SPLIT,
                    onSelect = { billingViewModel.setPaymentMethod(PaymentMethod.SPLIT) },
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Dynamic Payment Inputs
            when (uiState.paymentMethod) {
                PaymentMethod.CASH -> {
                    AppleCard(
                        modifier = Modifier.fillMaxWidth(),
                        cornerRadius = 18.dp
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = "Cash Tendered",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(modifier = Modifier.height(6.dp))

                            OutlinedTextField(
                                value = uiState.amountTenderedInput,
                                onValueChange = { billingViewModel.setAmountTenderedInput(it) },
                                placeholder = { Text("Enter cash given by customer (â‚¹)") },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.fillMaxWidth(),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = AppleBlue,
                                    unfocusedBorderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)
                                )
                            )

                            Spacer(modifier = Modifier.height(8.dp))

                            // Quick cash buttons
                            val payable = uiState.billSummary.finalPayable
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                listOf(
                                    "Exact (â‚¹${payable.toInt()})" to payable,
                                    "+â‚¹50" to (payable + 50.0),
                                    "+â‚¹100" to (payable + 100.0),
                                    "+â‚¹500" to (payable + 500.0)
                                ).forEach { (lbl, amt) ->
                                    Surface(
                                        modifier = Modifier
                                            .weight(1f)
                                            .clip(RoundedCornerShape(10.dp))
                                            .clickable {
                                                haptic.tick()
                                                billingViewModel.setQuickTenderAmount(amt)
                                            },
                                        shape = RoundedCornerShape(10.dp),
                                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                                    ) {
                                        Text(
                                            text = lbl,
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                            color = MaterialTheme.colorScheme.onSurface,
                                            modifier = Modifier.padding(vertical = 8.dp),
                                            textAlign = TextAlign.Center
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(14.dp))

                            // Change Due Banner
                            val tendered = uiState.amountTenderedInput.toDoubleOrNull() ?: payable
                            val change = tendered - payable
                            val isSufficient = change >= 0

                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(14.dp),
                                color = if (isSufficient) AppleGreen.copy(alpha = 0.12f) else AppleRed.copy(alpha = 0.12f)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(14.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text(
                                            text = if (isSufficient) "Change Due to Customer" else "Shortfall / Pending Amount",
                                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                                            color = if (isSufficient) AppleGreen else AppleRed
                                        )
                                        CurrencyText(
                                            amount = kotlin.math.abs(change),
                                            fontSize = 20.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (isSufficient) AppleGreen else AppleRed
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                PaymentMethod.UPI -> {
                    AppleCard(
                        modifier = Modifier.fillMaxWidth(),
                        cornerRadius = 18.dp
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = "UPI Reference / UTR (Optional)",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            OutlinedTextField(
                                value = uiState.transactionRef,
                                onValueChange = { billingViewModel.setTransactionRef(it) },
                                placeholder = { Text("e.g. UPI Ref / 12-digit UTR") },
                                singleLine = true,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }

                PaymentMethod.CARD -> {
                    AppleCard(
                        modifier = Modifier.fillMaxWidth(),
                        cornerRadius = 18.dp
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = "Card Auth / Last 4 Digits (Optional)",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            OutlinedTextField(
                                value = uiState.transactionRef,
                                onValueChange = { billingViewModel.setTransactionRef(it) },
                                placeholder = { Text("e.g. Last 4 digits / Auth Code") },
                                singleLine = true,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }

                PaymentMethod.SPLIT -> {
                    AppleCard(
                        modifier = Modifier.fillMaxWidth(),
                        cornerRadius = 18.dp
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = "Split Payment Breakdown",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(modifier = Modifier.height(10.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("Cash Amount (â‚¹)", style = MaterialTheme.typography.labelSmall)
                                    Spacer(modifier = Modifier.height(4.dp))
                                    OutlinedTextField(
                                        value = uiState.splitCashInput,
                                        onValueChange = { billingViewModel.setSplitCashInput(it) },
                                        placeholder = { Text("0.00") },
                                        singleLine = true,
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }

                                Column(modifier = Modifier.weight(1f)) {
                                    Text("UPI Amount (â‚¹)", style = MaterialTheme.typography.labelSmall)
                                    Spacer(modifier = Modifier.height(4.dp))
                                    OutlinedTextField(
                                        value = uiState.splitUpiInput,
                                        onValueChange = { billingViewModel.setSplitUpiInput(it) },
                                        placeholder = { Text("0.00") },
                                        singleLine = true,
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }
                            }

                            val cash = uiState.splitCashInput.toDoubleOrNull() ?: 0.0
                            val upi = uiState.splitUpiInput.toDoubleOrNull() ?: 0.0
                            val splitTotal = cash + upi
                            val remaining = uiState.billSummary.finalPayable - splitTotal

                            Spacer(modifier = Modifier.height(10.dp))
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = if (kotlin.math.abs(remaining) < 1.0) AppleGreen.copy(alpha = 0.12f) else AppleOrange.copy(alpha = 0.12f),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(10.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = if (kotlin.math.abs(remaining) < 1.0) "Split Total Matches Exactly" else "Remaining to Split",
                                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                                        color = if (kotlin.math.abs(remaining) < 1.0) AppleGreen else AppleOrange
                                    )
                                    CurrencyText(
                                        amount = remaining,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (kotlin.math.abs(remaining) < 1.0) AppleGreen else AppleOrange
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Final Complete Sale Action Button
            AppleButton(
                text = if (uiState.isProcessingPayment) "Processing..." else "Complete Sale & Print Receipt",
                onClick = {
                    haptic.success()
                    billingViewModel.completeCheckout { orderId ->
                        onCheckoutSuccess(orderId)
                    }
                },
                enabled = !uiState.isProcessingPayment && uiState.cartItems.isNotEmpty(),
                icon = if (!uiState.isProcessingPayment) Icons.Default.ReceiptLong else null,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 32.dp),
                height = 54.dp,
                containerColor = AppleGreen,
                contentColor = Color.White
            )
        }
    }
}

@Composable
fun SlabTableRow(slab: SlabSummary) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp, vertical = 5.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        GstBadge(gstRate = slab.gstRate, modifier = Modifier.weight(1.2f))
        Text(String.format(java.util.Locale.getDefault(), "â‚¹%.2f", slab.taxableAmount), style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1.5f), textAlign = TextAlign.End)
        Text(String.format(java.util.Locale.getDefault(), "â‚¹%.2f", slab.cgstAmount), style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1.3f), textAlign = TextAlign.End)
        Text(String.format(java.util.Locale.getDefault(), "â‚¹%.2f", slab.sgstAmount), style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1.3f), textAlign = TextAlign.End)
        Text(String.format(java.util.Locale.getDefault(), "â‚¹%.2f", slab.totalTaxAmount), style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold), modifier = Modifier.weight(1.3f), textAlign = TextAlign.End)
    }
}

@Composable
fun PaymentMethodPill(
    method: PaymentMethod,
    icon: ImageVector,
    isSelected: Boolean,
    onSelect: () -> Unit,
    modifier: Modifier = Modifier
) {
    val haptic = rememberHaptic()
    val bg = if (isSelected) AppleBlue else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
    val contentColor = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface

    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .clickable {
                haptic.tick()
                onSelect()
            },
        shape = RoundedCornerShape(14.dp),
        color = bg
    ) {
        Column(
            modifier = Modifier.padding(vertical = 10.dp, horizontal = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = method.displayName,
                tint = contentColor,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = method.displayName,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                    fontSize = 11.sp
                ),
                color = contentColor,
                textAlign = TextAlign.Center
            )
        }
    }
}
