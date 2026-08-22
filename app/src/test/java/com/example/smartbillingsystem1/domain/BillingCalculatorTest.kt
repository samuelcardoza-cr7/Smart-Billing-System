package com.example.smartbillingsystem1.domain

import com.example.smartbillingsystem1.domain.calculator.BillingCalculator
import com.example.smartbillingsystem1.domain.model.CartItem
import com.example.smartbillingsystem1.domain.model.DiscountType
import com.example.smartbillingsystem1.domain.model.Product
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class BillingCalculatorTest {

    private val sampleProduct18 = Product(
        id = 1,
        name = "Wireless Mouse",
        price = 1000.0,
        stockQuantity = 10,
        category = "Electronics",
        gstRate = 18.0
    )

    private val sampleProduct5 = Product(
        id = 2,
        name = "Packaged Tea",
        price = 200.0,
        stockQuantity = 20,
        category = "Groceries",
        gstRate = 5.0
    )

    private val sampleProduct0 = Product(
        id = 3,
        name = "Fresh Milk",
        price = 60.0,
        stockQuantity = 50,
        category = "Dairy",
        gstRate = 0.0
    )

    @Test
    fun testEmptyCartCalculation() {
        val summary = BillingCalculator.calculateBill(emptyList())
        assertEquals(0.0, summary.grossSubtotal, 0.001)
        assertEquals(0.0, summary.finalPayable, 0.001)
        assertEquals(0, summary.totalItemsCount)
    }

    @Test
    fun testSingleItemTaxAndCgstSgstSplit() {
        val cart = listOf(CartItem(sampleProduct18, quantity = 1))
        val summary = BillingCalculator.calculateBill(cart)

        assertEquals(1000.0, summary.grossSubtotal, 0.001)
        assertEquals(0.0, summary.totalDiscount, 0.001)
        assertEquals(1000.0, summary.totalTaxableAmount, 0.001)
        assertEquals(90.0, summary.totalCgst, 0.001) // 9% CGST
        assertEquals(90.0, summary.totalSgst, 0.001) // 9% SGST
        assertEquals(180.0, summary.totalTax, 0.001) // 18% Total Tax
        assertEquals(1180.0, summary.rawGrandTotal, 0.001)
        assertEquals(1180.0, summary.finalPayable, 0.001)
        assertEquals(0.0, summary.roundOffAmount, 0.001)
    }

    @Test
    fun testMultiSlabCalculations() {
        val cart = listOf(
            CartItem(sampleProduct18, quantity = 1), // 1000 + 18% tax (180) = 1180
            CartItem(sampleProduct5, quantity = 2),  // 400 + 5% tax (20) = 420
            CartItem(sampleProduct0, quantity = 3)   // 180 + 0% tax (0) = 180
        )
        val summary = BillingCalculator.calculateBill(cart)

        assertEquals(1580.0, summary.grossSubtotal, 0.001)
        assertEquals(1580.0, summary.totalTaxableAmount, 0.001)
        assertEquals(200.0, summary.totalTax, 0.001) // 180 + 20
        assertEquals(100.0, summary.totalCgst, 0.001) // 90 + 10
        assertEquals(100.0, summary.totalSgst, 0.001) // 90 + 10
        assertEquals(1780.0, summary.finalPayable, 0.001)
        assertEquals(3, summary.slabSummaries.size)
    }

    @Test
    fun testItemFlatDiscountAndTaxCalculation() {
        // Product 1000, 100 flat discount -> Taxable 900 -> 18% tax on 900 = 162 (81 CGST + 81 SGST) -> Total 1062
        val cart = listOf(
            CartItem(
                sampleProduct18,
                quantity = 1,
                discountType = DiscountType.FLAT_AMOUNT,
                discountValue = 100.0
            )
        )
        val summary = BillingCalculator.calculateBill(cart)

        assertEquals(1000.0, summary.grossSubtotal, 0.001)
        assertEquals(100.0, summary.totalDiscount, 0.001)
        assertEquals(900.0, summary.totalTaxableAmount, 0.001)
        assertEquals(81.0, summary.totalCgst, 0.001)
        assertEquals(81.0, summary.totalSgst, 0.001)
        assertEquals(162.0, summary.totalTax, 0.001)
        assertEquals(1062.0, summary.finalPayable, 0.001)
    }

    @Test
    fun testOverallPercentageDiscountAndRounding() {
        // 1 item of 1000 @ 18% GST with 15% overall discount
        // Taxable = 850 -> 18% GST = 153 -> Grand Total = 1003.0
        val cart = listOf(CartItem(sampleProduct18, quantity = 1))
        val summary = BillingCalculator.calculateBill(
            cart,
            overallDiscountType = DiscountType.PERCENTAGE,
            overallDiscountValue = 15.0
        )

        assertEquals(1000.0, summary.grossSubtotal, 0.001)
        assertEquals(150.0, summary.totalDiscount, 0.001)
        assertEquals(850.0, summary.totalTaxableAmount, 0.001)
        assertEquals(76.5, summary.totalCgst, 0.001)
        assertEquals(76.5, summary.totalSgst, 0.001)
        assertEquals(153.0, summary.totalTax, 0.001)
        assertEquals(1003.0, summary.finalPayable, 0.001)
    }

    @Test
    fun testCashTenderChangeCalculation() {
        val change = BillingCalculator.calculateChangeDue(1250.0, 1500.0)
        assertEquals(250.0, change, 0.001)

        val exactChange = BillingCalculator.calculateChangeDue(1250.0, 1250.0)
        assertEquals(0.0, exactChange, 0.001)
    }

    @Test
    fun testInvoiceNumberFormat() {
        val inv = BillingCalculator.formatInvoiceNumber(7)
        assertTrue(inv.startsWith("INV-"))
        assertTrue(inv.endsWith("-0007"))
    }
}
