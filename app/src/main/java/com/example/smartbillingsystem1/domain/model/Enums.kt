package com.example.smartbillingsystem1.domain.model

enum class GstRate(val percentage: Double, val displayName: String) {
    ZERO(0.0, "0% GST"),
    FIVE(5.0, "5% GST"),
    TWELVE(12.0, "12% GST"),
    EIGHTEEN(18.0, "18% GST"),
    TWENTY_EIGHT(28.0, "28% GST");

    companion object {
        fun fromPercentage(percentage: Double): GstRate {
            return entries.find { kotlin.math.abs(it.percentage - percentage) < 0.01 } ?: EIGHTEEN
        }

        val allRates: List<Double> = entries.map { it.percentage }
    }
}

enum class DiscountType(val displayName: String) {
    FLAT_AMOUNT("₹ Flat"),
    PERCENTAGE("% Percentage")
}

enum class PaymentMethod(val displayName: String) {
    CASH("Cash"),
    CARD("Card"),
    UPI("UPI"),
    SPLIT("Split Payment")
}

enum class ProductCategory(val displayName: String) {
    ALL("All"),
    GROCERIES("Groceries"),
    DAIRY("Dairy & Bakery"),
    BEVERAGES("Beverages"),
    SNACKS("Snacks"),
    PERSONAL_CARE("Personal Care"),
    ELECTRONICS("Electronics"),
    APPAREL("Apparel"),
    GENERAL("General")
}
