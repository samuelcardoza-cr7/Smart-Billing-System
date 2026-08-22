package com.example.smartbillingsystem1.domain.model

data class Product(
    val id: Long = 0,
    val name: String,
    val price: Double,
    val stockQuantity: Int,
    val category: String,
    val gstRate: Double,
    val barcode: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
) {
    val isLowStock: Boolean
        get() = stockQuantity in 1..5

    val isOutOfStock: Boolean
        get() = stockQuantity <= 0

    val gstRateEnum: GstRate
        get() = GstRate.fromPercentage(gstRate)
}
