package com.example.smartbillingsystem1

import android.app.Application
import com.example.smartbillingsystem1.data.local.AppDatabase
import com.example.smartbillingsystem1.data.repository.BillingRepository
import com.example.smartbillingsystem1.data.repository.ProductRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob

class SmartBillingApp : Application() {
    private val applicationScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    val database: AppDatabase by lazy {
        AppDatabase.getDatabase(this, applicationScope)
    }

    val productRepository: ProductRepository by lazy {
        ProductRepository(database.productDao())
    }

    val billingRepository: BillingRepository by lazy {
        BillingRepository(database)
    }
}
