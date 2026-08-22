package com.example.smartbillingsystem1.domain.model

data class ItemCalculation(
    val cartItem: CartItem,
    val rawSubtotal: Double,
    val itemDiscount: Double,
    val distributedBillDiscount: Double,
    val totalDiscount: Double,
    val taxableAmount: Double,
    val gstRate: Double,
    val cgstRate: Double,
    val sgstRate: Double,
    val cgstAmount: Double,
    val sgstAmount: Double,
    val totalTaxAmount: Double,
    val grandTotal: Double
)

data class SlabSummary(
    val gstRate: Double,
    val taxableAmount: Double,
    val cgstRate: Double,
    val sgstRate: Double,
    val cgstAmount: Double,
    val sgstAmount: Double,
    val totalTaxAmount: Double
)

data class BillSummary(
    val items: List<ItemCalculation>,
    val grossSubtotal: Double,
    val itemDiscountTotal: Double,
    val overallDiscountAmount: Double,
    val totalDiscount: Double,
    val totalTaxableAmount: Double,
    val totalCgst: Double,
    val totalSgst: Double,
    val totalTax: Double,
    val rawGrandTotal: Double,
    val roundOffAmount: Double,
    val finalPayable: Double,
    val slabSummaries: List<SlabSummary>,
    val totalItemsCount: Int
)
