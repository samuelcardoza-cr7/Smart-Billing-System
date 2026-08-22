package com.example.smartbillingsystem1.ui.screens.receipt

import android.content.Intent
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Print
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.smartbillingsystem1.domain.model.OrderItem
import com.example.smartbillingsystem1.domain.model.OrderWithItems
import com.example.smartbillingsystem1.domain.model.PaymentMethod
import com.example.smartbillingsystem1.ui.components.AppleButton
import com.example.smartbillingsystem1.ui.components.AppleCard
import com.example.smartbillingsystem1.ui.components.CurrencyText
import com.example.smartbillingsystem1.ui.components.GstBadge
import com.example.smartbillingsystem1.ui.components.rememberHaptic
import com.example.smartbillingsystem1.ui.screens.billing.BreakdownRow
import com.example.smartbillingsystem1.ui.theme.AppleBlue
import com.example.smartbillingsystem1.ui.theme.AppleGreen
import com.example.smartbillingsystem1.viewmodel.BillingViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReceiptScreen(
    orderId: Long,
    billingViewModel: BillingViewModel,
    onNewSale: () -> Unit,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by billingViewModel.uiState.collectAsState()
    val scrollState = rememberScrollState()
    val haptic = rememberHaptic()
    val context = LocalContext.current

    LaunchedEffect(orderId) {
        billingViewModel.loadReceipt(orderId)
    }

    val orderWithItems = uiState.completedOrderWithItems

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Sale Receipt",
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
                actions = {
                    IconButton(
                        onClick = {
                            if (orderWithItems != null) {
                                haptic.click()
                                shareReceiptText(context, orderWithItems)
                            }
                        }
                    ) {
                        Icon(
                            imageVector = Icons.Default.Share,
                            contentDescription = "Share",
                            tint = AppleBlue
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        }
    ) { innerPadding ->
        if (orderWithItems == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = AppleBlue)
            }
        } else {
            val order = orderWithItems.order
            val items = orderWithItems.items
            val dateFormatted = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault()).format(Date(order.createdAt))

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(horizontal = 16.dp)
                    .verticalScroll(scrollState)
            ) {
                Spacer(modifier = Modifier.height(4.dp))

                // Success Badge Banner
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = AppleGreen.copy(alpha = 0.12f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = null,
                            tint = AppleGreen,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = "Payment Completed Successfully",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = AppleGreen
                            )
                            Text(
                                text = "Stock automatically deducted & bill recorded",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Tax Invoice Paper Card (Receipt View)
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp)
                    ) {
                        // Store Title & Header
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "SMART BILLING POS",
                                style = MaterialTheme.typography.titleLarge.copy(
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 1.sp
                                ),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "TAX INVOICE / CASH MEMO",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = "GSTIN: 27AAAAA0000A1Z5 â€¢ Mumbai, India",
                                style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                            )
                        }

                        Spacer(modifier = Modifier.height(14.dp))
                        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f))
                        Spacer(modifier = Modifier.height(12.dp))

                        // Invoice metadata
                        ReceiptMetaRow(label = "Invoice No.", value = order.invoiceNumber, isBold = true)
                        ReceiptMetaRow(label = "Date & Time", value = dateFormatted)
                        ReceiptMetaRow(label = "Payment Mode", value = order.paymentMethod.displayName)
                        if (order.customerName.isNotEmpty()) {
                            ReceiptMetaRow(label = "Customer Name", value = order.customerName)
                        }
                        if (order.customerPhone.isNotEmpty()) {
                            ReceiptMetaRow(label = "Phone", value = order.customerPhone)
                        }

                        Spacer(modifier = Modifier.height(12.dp))
                        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f))
                        Spacer(modifier = Modifier.height(10.dp))

                        // Itemized List Header
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f), RoundedCornerShape(8.dp))
                                .padding(horizontal = 8.dp, vertical = 6.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Item", style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold), modifier = Modifier.weight(2f))
                            Text("Qty", style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold), modifier = Modifier.weight(0.7f), textAlign = TextAlign.Center)
                            Text("Rate", style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold), modifier = Modifier.weight(1.1f), textAlign = TextAlign.End)
                            Text("GST", style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold), modifier = Modifier.weight(1f), textAlign = TextAlign.End)
                            Text("Total", style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold), modifier = Modifier.weight(1.3f), textAlign = TextAlign.End)
                        }

                        Spacer(modifier = Modifier.height(6.dp))

                        // Items
                        items.forEach { item ->
                            ReceiptItemRow(item = item)
                        }

                        Spacer(modifier = Modifier.height(12.dp))
                        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f))
                        Spacer(modifier = Modifier.height(10.dp))

                        // Per-Slab GST Summary Table
                        Text(
                            text = "GST Tax Details (CGST + SGST Split)",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(6.dp))

                        val slabs = items.groupBy { it.gstRate }
                        slabs.forEach { (rate, itemsInSlab) ->
                            val taxVal = itemsInSlab.sumOf { it.taxableAmount }
                            val cgstVal = itemsInSlab.sumOf { it.cgstAmount }
                            val sgstVal = itemsInSlab.sumOf { it.sgstAmount }
                            val totTax = itemsInSlab.sumOf { it.totalTaxAmount }

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 2.dp),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "${rate.toInt()}% Slab (Taxable: â‚¹${String.format(Locale.getDefault(), "%.1f", taxVal)})",
                                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = "CGST: â‚¹${String.format(Locale.getDefault(), "%.1f", cgstVal)} | SGST: â‚¹${String.format(Locale.getDefault(), "%.1f", sgstVal)}",
                                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp, fontWeight = FontWeight.Medium),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))
                        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f))
                        Spacer(modifier = Modifier.height(10.dp))

                        // Totals
                        BreakdownRow(label = "Gross Subtotal", amount = order.grossSubtotal)
                        if (order.totalDiscount > 0) {
                            BreakdownRow(label = "Total Discount", amount = -order.totalDiscount, isDiscount = true)
                        }
                        BreakdownRow(label = "Taxable Value", amount = order.taxableAmount)
                        BreakdownRow(label = "CGST Amount", amount = order.cgstAmount)
                        BreakdownRow(label = "SGST Amount", amount = order.sgstAmount)
                        BreakdownRow(label = "Total GST", amount = order.totalTaxAmount)
                        if (kotlin.math.abs(order.roundOffAmount) > 0.001) {
                            BreakdownRow(label = "Round Off", amount = order.roundOffAmount)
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
                                text = "GRAND TOTAL",
                                style = MaterialTheme.typography.titleLarge.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 18.sp
                                ),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            CurrencyText(
                                amount = order.finalPayable,
                                fontSize = 22.sp,
                                fontWeight = FontWeight.Bold,
                                color = AppleBlue
                            )
                        }

                        // Payment Details
                        Spacer(modifier = Modifier.height(10.dp))
                        if (order.paymentMethod == PaymentMethod.CASH && order.amountTendered > 0) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("Cash Tendered", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                CurrencyText(amount = order.amountTendered, fontSize = 13.sp)
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("Change Returned", style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold), color = AppleGreen)
                                CurrencyText(amount = order.changeDue, fontSize = 13.sp, color = AppleGreen)
                            }
                        } else if (order.paymentMethod == PaymentMethod.SPLIT) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("Split Paid: Cash â‚¹${order.cashAmount} + UPI â‚¹${order.upiAmount}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        // Footer Note
                        Text(
                            text = "Thank you for shopping with us!\nComputer generated tax invoice.",
                            style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                // Actions
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 32.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    AppleButton(
                        text = "Share Receipt",
                        onClick = {
                            haptic.click()
                            shareReceiptText(context, orderWithItems)
                        },
                        icon = Icons.Default.Share,
                        modifier = Modifier.weight(1f),
                        containerColor = MaterialTheme.colorScheme.surfaceVariant,
                        contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    AppleButton(
                        text = "New Sale",
                        onClick = {
                            haptic.success()
                            onNewSale()
                        },
                        icon = Icons.Default.Home,
                        modifier = Modifier.weight(1f),
                        containerColor = AppleBlue,
                        contentColor = Color.White
                    )
                }
            }
        }
    }
}

@Composable
fun ReceiptMetaRow(label: String, value: String, isBold: Boolean = false) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodySmall.copy(
                fontWeight = if (isBold) FontWeight.Bold else FontWeight.Medium
            ),
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

@Composable
fun ReceiptItemRow(item: OrderItem) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = item.productName,
            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
            modifier = Modifier.weight(2f),
            maxLines = 1
        )
        Text(
            text = "${item.quantity}",
            style = MaterialTheme.typography.bodySmall,
            modifier = Modifier.weight(0.7f),
            textAlign = TextAlign.Center
        )
        Text(
            text = "â‚¹${item.unitPrice.toInt()}",
            style = MaterialTheme.typography.bodySmall,
            modifier = Modifier.weight(1.1f),
            textAlign = TextAlign.End
        )
        Text(
            text = "${item.gstRate.toInt()}%",
            style = MaterialTheme.typography.bodySmall,
            modifier = Modifier.weight(1f),
            textAlign = TextAlign.End
        )
        Text(
            text = "â‚¹${String.format(Locale.getDefault(), "%.1f", item.grandTotal)}",
            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
            modifier = Modifier.weight(1.3f),
            textAlign = TextAlign.End
        )
    }
}

private fun shareReceiptText(context: android.content.Context, orderWithItems: OrderWithItems) {
    val order = orderWithItems.order
    val items = orderWithItems.items
    val date = SimpleDateFormat("dd/MM/yyyy hh:mm a", Locale.getDefault()).format(Date(order.createdAt))

    val sb = StringBuilder()
    sb.appendLine("==================================")
    sb.appendLine("        SMART BILLING POS         ")
    sb.appendLine("         TAX INVOICE              ")
    sb.appendLine("==================================")
    sb.appendLine("Invoice No : ${order.invoiceNumber}")
    sb.appendLine("Date       : $date")
    sb.appendLine("Payment    : ${order.paymentMethod.displayName}")
    if (order.customerName.isNotEmpty()) {
        sb.appendLine("Customer   : ${order.customerName}")
    }
    sb.appendLine("----------------------------------")
    sb.appendLine(String.format("%-14s %3s %6s %7s", "Item", "Qty", "Rate", "Total"))
    sb.appendLine("----------------------------------")
    for (i in items) {
        val name = if (i.productName.length > 14) i.productName.take(13) + "." else i.productName
        sb.appendLine(String.format("%-14s %3d %6.1f %7.1f", name, i.quantity, i.unitPrice, i.grandTotal))
    }
    sb.appendLine("----------------------------------")
    sb.appendLine(String.format("%-22s: â‚¹%8.2f", "Gross Subtotal", order.grossSubtotal))
    if (order.totalDiscount > 0) {
        sb.appendLine(String.format("%-22s: â‚¹%8.2f", "Discount", order.totalDiscount))
    }
    sb.appendLine(String.format("%-22s: â‚¹%8.2f", "Taxable Value", order.taxableAmount))
    sb.appendLine(String.format("%-22s: â‚¹%8.2f", "CGST", order.cgstAmount))
    sb.appendLine(String.format("%-22s: â‚¹%8.2f", "SGST", order.sgstAmount))
    sb.appendLine(String.format("%-22s: â‚¹%8.2f", "Total GST", order.totalTaxAmount))
    if (kotlin.math.abs(order.roundOffAmount) > 0.001) {
        sb.appendLine(String.format("%-22s: â‚¹%8.2f", "Round Off", order.roundOffAmount))
    }
    sb.appendLine("==================================")
    sb.appendLine(String.format("%-22s: â‚¹%8.2f", "GRAND TOTAL", order.finalPayable))
    sb.appendLine("==================================")
    sb.appendLine("Thank you for your business!")

    val sendIntent = Intent().apply {
        action = Intent.ACTION_SEND
        putExtra(Intent.EXTRA_TEXT, sb.toString())
        type = "text/plain"
    }
    context.startActivity(Intent.createChooser(sendIntent, "Share Receipt via"))
}
