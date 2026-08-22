package com.example.smartbillingsystem1.ui.screens.billing

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.LocalOffer
import androidx.compose.material.icons.filled.Percent
import androidx.compose.material.icons.filled.ShoppingCartCheckout
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DividerDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.smartbillingsystem1.domain.model.CartItem
import com.example.smartbillingsystem1.domain.model.DiscountType
import com.example.smartbillingsystem1.domain.model.ItemCalculation
import com.example.smartbillingsystem1.ui.components.AppleButton
import com.example.smartbillingsystem1.ui.components.AppleCard
import com.example.smartbillingsystem1.ui.components.CurrencyText
import com.example.smartbillingsystem1.ui.components.GstBadge
import com.example.smartbillingsystem1.ui.components.QuantityStepper
import com.example.smartbillingsystem1.ui.components.rememberHaptic
import com.example.smartbillingsystem1.ui.theme.AppleBlue
import com.example.smartbillingsystem1.ui.theme.AppleGreen
import com.example.smartbillingsystem1.ui.theme.AppleOrange
import com.example.smartbillingsystem1.ui.theme.AppleRed
import com.example.smartbillingsystem1.viewmodel.BillingUiState
import com.example.smartbillingsystem1.viewmodel.BillingViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CartBottomSheet(
    billingViewModel: BillingViewModel,
    uiState: BillingUiState,
    onProceedToCheckout: () -> Unit,
    modifier: Modifier = Modifier
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val haptic = rememberHaptic()

    ModalBottomSheet(
        onDismissRequest = { billingViewModel.setCartSheetOpen(false) },
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        dragHandle = {
            Surface(
                modifier = Modifier
                    .padding(vertical = 12.dp)
                    .size(width = 38.dp, height = 5.dp),
                shape = CircleShape,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.3f)
            ) {}
        }
    ) {
        Column(
            modifier = modifier
                .fillMaxWidth()
                .fillMaxHeight(0.92f)
                .padding(horizontal = 20.dp)
        ) {
            // Sheet Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Current Cart / Bill",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 22.sp
                        ),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "${uiState.billSummary.totalItemsCount} units in bill",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                if (uiState.cartItems.isNotEmpty()) {
                    TextButton(
                        onClick = {
                            haptic.heavy()
                            billingViewModel.clearCart()
                        }
                    ) {
                        Text(
                            text = "Clear All",
                            color = AppleRed,
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Cart Items List
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(uiState.billSummary.items, key = { it.cartItem.product.id }) { itemCalc ->
                    CartItemRow(
                        itemCalc = itemCalc,
                        onIncrement = { billingViewModel.incrementCartItem(itemCalc.cartItem.product.id) },
                        onDecrement = { billingViewModel.decrementCartItem(itemCalc.cartItem.product.id) },
                        onRemove = { billingViewModel.removeFromCart(itemCalc.cartItem.product.id) },
                        onOpenDiscount = { billingViewModel.openItemDiscountDialog(itemCalc.cartItem) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Overall Bill Discount Pill
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .clickable {
                        haptic.tick()
                        billingViewModel.openOverallDiscountDialog()
                    },
                shape = RoundedCornerShape(14.dp),
                color = if (uiState.overallDiscountValue > 0) AppleGreen.copy(alpha = 0.12f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.LocalOffer,
                            contentDescription = null,
                            tint = if (uiState.overallDiscountValue > 0) AppleGreen else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (uiState.overallDiscountValue > 0) {
                                val label = if (uiState.overallDiscountType == DiscountType.PERCENTAGE) "${uiState.overallDiscountValue}% off" else "₹${uiState.overallDiscountValue} off"
                                "Bill Discount: $label"
                            } else {
                                "Apply Bill-level Discount"
                            },
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = if (uiState.overallDiscountValue > 0) AppleGreen else MaterialTheme.colorScheme.onSurface
                        )
                    }

                    Text(
                        text = if (uiState.overallDiscountValue > 0) "Edit" else "+ Add",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = AppleBlue
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Live Calculation Breakdown Card
            AppleCard(
                modifier = Modifier.fillMaxWidth(),
                cornerRadius = 18.dp,
                backgroundColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    BreakdownRow(label = "Gross Subtotal", amount = uiState.billSummary.grossSubtotal)
                    if (uiState.billSummary.totalDiscount > 0) {
                        BreakdownRow(label = "Total Discount", amount = -uiState.billSummary.totalDiscount, isDiscount = true)
                    }
                    BreakdownRow(label = "Taxable Amount", amount = uiState.billSummary.totalTaxableAmount)
                    BreakdownRow(label = "CGST (Central Tax)", amount = uiState.billSummary.totalCgst)
                    BreakdownRow(label = "SGST (State Tax)", amount = uiState.billSummary.totalSgst)
                    if (kotlin.math.abs(uiState.billSummary.roundOffAmount) > 0.001) {
                        BreakdownRow(label = "Round Off", amount = uiState.billSummary.roundOffAmount)
                    }

                    HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp), color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Grand Total",
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 18.sp
                            ),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        CurrencyText(
                            amount = uiState.billSummary.finalPayable,
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold,
                            color = AppleBlue
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Proceed to Checkout Action
            AppleButton(
                text = "Proceed to Checkout (₹${uiState.billSummary.finalPayable.toInt()})",
                onClick = {
                    billingViewModel.setCartSheetOpen(false)
                    onProceedToCheckout()
                },
                enabled = uiState.cartItems.isNotEmpty(),
                icon = Icons.Default.ShoppingCartCheckout,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
                height = 54.dp,
                containerColor = AppleBlue,
                contentColor = Color.White
            )
        }
    }

    // Item Discount Dialog
    if (uiState.itemDiscountTarget != null) {
        val item = uiState.itemDiscountTarget!!
        DiscountInputDialog(
            title = "Item Discount for ${item.product.name}",
            initialType = item.discountType,
            initialValue = item.discountValue,
            onDismiss = { billingViewModel.closeItemDiscountDialog() },
            onApply = { type, value ->
                billingViewModel.setItemDiscount(item.product.id, type, value)
            }
        )
    }

    // Overall Discount Dialog
    if (uiState.isOverallDiscountDialogOpen) {
        DiscountInputDialog(
            title = "Overall Bill Discount",
            initialType = uiState.overallDiscountType,
            initialValue = uiState.overallDiscountValue,
            onDismiss = { billingViewModel.closeOverallDiscountDialog() },
            onApply = { type, value ->
                billingViewModel.setOverallDiscount(type, value)
            }
        )
    }
}

@Composable
fun CartItemRow(
    itemCalc: ItemCalculation,
    onIncrement: () -> Unit,
    onDecrement: () -> Unit,
    onRemove: () -> Unit,
    onOpenDiscount: () -> Unit,
    modifier: Modifier = Modifier
) {
    val haptic = rememberHaptic()

    AppleCard(
        modifier = modifier.fillMaxWidth(),
        cornerRadius = 16.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = itemCalc.cartItem.product.name,
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp
                        ),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "₹${itemCalc.cartItem.product.price} each",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        GstBadge(gstRate = itemCalc.gstRate)
                    }
                }

                IconButton(
                    onClick = {
                        haptic.heavy()
                        onRemove()
                    },
                    modifier = Modifier.size(26.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.DeleteOutline,
                        contentDescription = "Remove",
                        tint = AppleRed.copy(alpha = 0.8f),
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Stepper, Discount Tag & Total Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                QuantityStepper(
                    quantity = itemCalc.cartItem.quantity,
                    maxStock = itemCalc.cartItem.product.stockQuantity,
                    onIncrement = onIncrement,
                    onDecrement = onDecrement
                )

                // Item Discount trigger pill
                Surface(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .clickable {
                            haptic.tick()
                            onOpenDiscount()
                        },
                    shape = RoundedCornerShape(8.dp),
                    color = if (itemCalc.cartItem.discountValue > 0) AppleGreen.copy(alpha = 0.12f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
                ) {
                    Text(
                        text = if (itemCalc.cartItem.discountValue > 0) {
                            if (itemCalc.cartItem.discountType == DiscountType.PERCENTAGE) "${itemCalc.cartItem.discountValue}% off" else "₹${itemCalc.cartItem.discountValue} off"
                        } else {
                            "+ Discount"
                        },
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 11.sp
                        ),
                        color = if (itemCalc.cartItem.discountValue > 0) AppleGreen else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }

                Column(horizontalAlignment = Alignment.End) {
                    CurrencyText(
                        amount = itemCalc.grandTotal,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "incl. GST",
                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 10.sp),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
fun BreakdownRow(
    label: String,
    amount: Double,
    isDiscount: Boolean = false,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        CurrencyText(
            amount = amount,
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium,
            color = if (isDiscount) AppleGreen else MaterialTheme.colorScheme.onSurface
        )
    }
}

@Composable
fun DiscountInputDialog(
    title: String,
    initialType: DiscountType,
    initialValue: Double,
    onDismiss: () -> Unit,
    onApply: (DiscountType, Double) -> Unit
) {
    var discountType by remember { mutableStateOf(initialType) }
    var valueStr by remember { mutableStateOf(if (initialValue > 0) initialValue.toString() else "") }
    val haptic = rememberHaptic()

    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .padding(16.dp),
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp)
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface
                )

                Spacer(modifier = Modifier.height(14.dp))

                // Discount Type Switcher (Flat ₹ or % Percentage)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    DiscountType.entries.forEach { type ->
                        val isSelected = type == discountType
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(12.dp))
                                .clickable {
                                    haptic.tick()
                                    discountType = type
                                },
                            shape = RoundedCornerShape(12.dp),
                            color = if (isSelected) AppleBlue else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                        ) {
                            Text(
                                text = type.displayName,
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                                ),
                                color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier
                                    .padding(vertical = 10.dp)
                                    .fillMaxWidth(),
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Discount Value Input
                OutlinedTextField(
                    value = valueStr,
                    onValueChange = { valueStr = it },
                    placeholder = { Text(if (discountType == DiscountType.FLAT_AMOUNT) "Discount in ₹ (e.g. 50)" else "Discount in % (e.g. 10)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = AppleBlue,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)
                    )
                )

                Spacer(modifier = Modifier.height(20.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    AppleButton(
                        text = "Remove",
                        onClick = { onApply(DiscountType.FLAT_AMOUNT, 0.0) },
                        modifier = Modifier.weight(1f),
                        containerColor = MaterialTheme.colorScheme.surfaceVariant,
                        contentColor = AppleRed
                    )

                    AppleButton(
                        text = "Apply",
                        onClick = {
                            val value = valueStr.toDoubleOrNull() ?: 0.0
                            onApply(discountType, value)
                        },
                        modifier = Modifier.weight(1f),
                        containerColor = AppleBlue,
                        contentColor = Color.White
                    )
                }
            }
        }
    }
}
