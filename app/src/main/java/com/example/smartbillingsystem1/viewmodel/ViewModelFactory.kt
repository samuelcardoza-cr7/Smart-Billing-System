package com.example.smartbillingsystem1.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.smartbillingsystem1.SmartBillingApp

class ViewModelFactory(
    private val app: SmartBillingApp
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return when {
            modelClass.isAssignableFrom(ProductViewModel::class.java) -> {
                ProductViewModel(app.productRepository) as T
            }
            modelClass.isAssignableFrom(BillingViewModel::class.java) -> {
                BillingViewModel(app.billingRepository, app.productRepository) as T
            }
            modelClass.isAssignableFrom(SalesHistoryViewModel::class.java) -> {
                SalesHistoryViewModel(app.billingRepository) as T
            }
            else -> throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
        }
    }
}
