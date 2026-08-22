package com.example.smartbillingsystem1.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.PointOfSale
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.ui.graphics.vector.ImageVector

sealed class Screen(
    val route: String,
    val title: String,
    val icon: ImageVector
) {
    data object Products : Screen("products", "Catalog", Icons.Default.Inventory2)
    data object Billing : Screen("billing", "POS Cart", Icons.Default.PointOfSale)
    data object History : Screen("history", "Sales History", Icons.Default.History)

    // Non-bottom-bar detail routes
    data object Checkout : Screen("checkout", "Checkout", Icons.Default.ReceiptLong)
    data object Receipt : Screen("receipt/{orderId}", "Receipt", Icons.Default.ReceiptLong) {
        fun createRoute(orderId: Long): String = "receipt/$orderId"
    }

    companion object {
        val bottomNavItems = listOf(Billing, Products, History)
    }
}
