package com.example.smartbillingsystem1.domain.model

data class CartItem(
    val product: Product,
    val quantity: Int = 1,
    val discountType: DiscountType = DiscountType.FLAT_AMOUNT,
    val discountValue: Double = 0.0
) {
    val rawSubtotal: Double
        get() = product.price * quantity

    fun withIncrementedQty(maxStock: Int = product.stockQuantity): CartItem {
        val newQty = if (quantity < maxStock) quantity + 1 else quantity
        return copy(quantity = newQty)
    }

    fun withDecrementedQty(): CartItem? {
        return if (quantity > 1) copy(quantity = quantity - 1) else null
    }

    fun withQuantity(newQty: Int, maxStock: Int = product.stockQuantity): CartItem {
        val clamped = newQty.coerceIn(1, maxStock)
        return copy(quantity = clamped)
    }
}
