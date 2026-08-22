package com.example.smartbillingsystem1.domain.model

data class Order(
    val id: Long = 0,
    val invoiceNumber: String,
    val createdAt: Long = System.currentTimeMillis(),
    val grossSubtotal: Double,
    val itemDiscountTotal: Double,
    val overallDiscountAmount: Double,
    val totalDiscount: Double,
    val taxableAmount: Double,
    val cgstAmount: Double,
    val sgstAmount: Double,
    val totalTaxAmount: Double,
    val rawGrandTotal: Double,
    val roundOffAmount: Double,
    val finalPayable: Double,
    val paymentMethod: PaymentMethod,
    val amountTendered: Double = 0.0,
    val changeDue: Double = 0.0,
    val cashAmount: Double = 0.0,
    val upiAmount: Double = 0.0,
    val transactionRef: String = "",
    val customerName: String = "",
    val customerPhone: String = "",
    val totalItemsCount: Int = 0
)

data class OrderItem(
    val id: Long = 0,
    val orderId: Long = 0,
    val productId: Long,
    val productName: String,
    val unitPrice: Double,
    val quantity: Int,
    val category: String,
    val gstRate: Double,
    val rawSubtotal: Double,
    val discountAmount: Double,
    val taxableAmount: Double,
    val cgstAmount: Double,
    val sgstAmount: Double,
    val totalTaxAmount: Double,
    val grandTotal: Double
)

data class OrderWithItems(
    val order: Order,
    val items: List<OrderItem>
)
