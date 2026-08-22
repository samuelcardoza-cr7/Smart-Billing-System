package com.example.smartbillingsystem1

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.navigation.compose.rememberNavController
import com.example.smartbillingsystem1.ui.navigation.AppNavigation
import com.example.smartbillingsystem1.ui.theme.SmartBillingTheme
import com.example.smartbillingsystem1.viewmodel.BillingViewModel
import com.example.smartbillingsystem1.viewmodel.ProductViewModel
import com.example.smartbillingsystem1.viewmodel.SalesHistoryViewModel
import com.example.smartbillingsystem1.viewmodel.ViewModelFactory

class MainActivity : ComponentActivity() {

    private val app by lazy { application as SmartBillingApp }
    private val factory by lazy { ViewModelFactory(app) }

    private val productViewModel: ProductViewModel by viewModels { factory }
    private val billingViewModel: BillingViewModel by viewModels { factory }
    private val salesHistoryViewModel: SalesHistoryViewModel by viewModels { factory }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SmartBillingTheme {
                val navController = rememberNavController()
                AppNavigation(
                    navController = navController,
                    productViewModel = productViewModel,
                    billingViewModel = billingViewModel,
                    salesHistoryViewModel = salesHistoryViewModel
                )
            }
        }
    }
}