package com.example.smartbillingsystem1.ui.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.navArgument
import com.example.smartbillingsystem1.ui.screens.billing.BillingScreen
import com.example.smartbillingsystem1.ui.screens.checkout.CheckoutScreen
import com.example.smartbillingsystem1.ui.screens.history.SalesHistoryScreen
import com.example.smartbillingsystem1.ui.screens.products.ProductListScreen
import com.example.smartbillingsystem1.ui.screens.receipt.ReceiptScreen
import com.example.smartbillingsystem1.viewmodel.BillingViewModel
import com.example.smartbillingsystem1.viewmodel.ProductViewModel
import com.example.smartbillingsystem1.viewmodel.SalesHistoryViewModel

@Composable
fun AppNavigation(
    navController: NavHostController,
    productViewModel: ProductViewModel,
    billingViewModel: BillingViewModel,
    salesHistoryViewModel: SalesHistoryViewModel,
    modifier: Modifier = Modifier
) {
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route
    val billingState by billingViewModel.uiState.collectAsState()

    val showBottomBar = currentRoute in Screen.bottomNavItems.map { it.route }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        bottomBar = {
            if (showBottomBar) {
                AppleBottomNavBar(
                    currentRoute = currentRoute,
                    onNavigate = { route ->
                        navController.navigate(route) {
                            popUpTo(Screen.Billing.route) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                    },
                    cartItemCount = billingState.billSummary.totalItemsCount
                )
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Screen.Billing.route,
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            composable(Screen.Billing.route) {
                BillingScreen(
                    billingViewModel = billingViewModel,
                    productViewModel = productViewModel,
                    onProceedToCheckout = {
                        navController.navigate(Screen.Checkout.route)
                    }
                )
            }

            composable(Screen.Products.route) {
                ProductListScreen(
                    productViewModel = productViewModel,
                    billingViewModel = billingViewModel
                )
            }

            composable(Screen.History.route) {
                SalesHistoryScreen(
                    salesHistoryViewModel = salesHistoryViewModel,
                    onViewReceipt = { orderId ->
                        navController.navigate(Screen.Receipt.createRoute(orderId))
                    }
                )
            }

            composable(Screen.Checkout.route) {
                CheckoutScreen(
                    billingViewModel = billingViewModel,
                    onNavigateBack = {
                        navController.popBackStack()
                    },
                    onCheckoutSuccess = { orderId ->
                        salesHistoryViewModel.refreshMetrics()
                        navController.navigate(Screen.Receipt.createRoute(orderId)) {
                            popUpTo(Screen.Billing.route)
                        }
                    }
                )
            }

            composable(
                route = Screen.Receipt.route,
                arguments = listOf(
                    navArgument("orderId") { type = NavType.LongType }
                )
            ) { backStackEntry ->
                val orderId = backStackEntry.arguments?.getLong("orderId") ?: 0L
                ReceiptScreen(
                    orderId = orderId,
                    billingViewModel = billingViewModel,
                    onNewSale = {
                        billingViewModel.clearCart()
                        navController.navigate(Screen.Billing.route) {
                            popUpTo(Screen.Billing.route) { inclusive = true }
                        }
                    },
                    onNavigateBack = {
                        navController.navigate(Screen.Billing.route) {
                            popUpTo(Screen.Billing.route) { inclusive = true }
                        }
                    }
                )
            }
        }
    }
}
