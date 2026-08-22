package com.example.smartbillingsystem1.domain.calculator

import com.example.smartbillingsystem1.domain.model.BillSummary
import com.example.smartbillingsystem1.domain.model.CartItem
import com.example.smartbillingsystem1.domain.model.DiscountType
import com.example.smartbillingsystem1.domain.model.ItemCalculation
import com.example.smartbillingsystem1.domain.model.SlabSummary
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.max
import kotlin.math.round

object BillingCalculator {

    /**
     * Calculates the full bill summary including per-item calculations,
     * discounts, GST per slab, CGST/SGST splits, and rupee round-off.
     */
    fun calculateBill(
        cartItems: List<CartItem>,
        overallDiscountType: DiscountType = DiscountType.FLAT_AMOUNT,
        overallDiscountValue: Double = 0.0
    ): BillSummary {
        if (cartItems.isEmpty()) {
            return BillSummary(
                items = emptyList(),
                grossSubtotal = 0.0,
                itemDiscountTotal = 0.0,
                overallDiscountAmount = 0.0,
                totalDiscount = 0.0,
                totalTaxableAmount = 0.0,
                totalCgst = 0.0,
                totalSgst = 0.0,
                totalTax = 0.0,
                rawGrandTotal = 0.0,
                roundOffAmount = 0.0,
                finalPayable = 0.0,
                slabSummaries = emptyList(),
                totalItemsCount = 0
            )
        }

        // Step 1: Calculate raw subtotal and item-level discount for each item
        var grossSubtotal = 0.0
        var itemDiscountTotal = 0.0

        data class InitialItem(
            val cartItem: CartItem,
            val rawSubtotal: Double,
            val itemDiscount: Double,
            val intermediateBase: Double
        )

        val initialItems = cartItems.map { item ->
            val raw = item.product.price * item.quantity
            val itemDisc = when (item.discountType) {
                DiscountType.FLAT_AMOUNT -> item.discountValue.coerceIn(0.0, raw)
                DiscountType.PERCENTAGE -> ((item.discountValue.coerceIn(0.0, 100.0) / 100.0) * raw)
            }
            val interBase = max(0.0, raw - itemDisc)
            grossSubtotal += raw
            itemDiscountTotal += itemDisc
            InitialItem(item, raw, itemDisc, interBase)
        }

        val totalIntermediateBase = initialItems.sumOf { it.intermediateBase }

        // Step 2: Compute overall discount amount
        val effectiveOverallDiscount = when (overallDiscountType) {
            DiscountType.FLAT_AMOUNT -> overallDiscountValue.coerceIn(0.0, totalIntermediateBase)
            DiscountType.PERCENTAGE -> ((overallDiscountValue.coerceIn(0.0, 100.0) / 100.0) * totalIntermediateBase)
        }

        // Step 3: Distribute overall discount proportionally across items
        val itemCalculations = initialItems.map { init ->
            val distributedBillDisc = if (totalIntermediateBase > 0) {
                (init.intermediateBase / totalIntermediateBase) * effectiveOverallDiscount
            } else {
                0.0
            }

            val totalItemDiscount = init.itemDiscount + distributedBillDisc
            val taxable = max(0.0, init.rawSubtotal - totalItemDiscount)
            val gstRate = init.cartItem.product.gstRate
            val cgstRate = gstRate / 2.0
            val sgstRate = gstRate / 2.0

            val cgstAmount = (taxable * (cgstRate / 100.0))
            val sgstAmount = (taxable * (sgstRate / 100.0))
            val totalTax = cgstAmount + sgstAmount
            val grandTotal = taxable + totalTax

            ItemCalculation(
                cartItem = init.cartItem,
                rawSubtotal = init.rawSubtotal,
                itemDiscount = init.itemDiscount,
                distributedBillDiscount = distributedBillDisc,
                totalDiscount = totalItemDiscount,
                taxableAmount = taxable,
                gstRate = gstRate,
                cgstRate = cgstRate,
                sgstRate = sgstRate,
                cgstAmount = cgstAmount,
                sgstAmount = sgstAmount,
                totalTaxAmount = totalTax,
                grandTotal = grandTotal
            )
        }

        // Step 4: Aggregate per-slab summaries
        val slabSummaries = itemCalculations
            .groupBy { it.gstRate }
            .map { (rate, itemsInSlab) ->
                val slabTaxable = itemsInSlab.sumOf { it.taxableAmount }
                val slabCgst = itemsInSlab.sumOf { it.cgstAmount }
                val slabSgst = itemsInSlab.sumOf { it.sgstAmount }
                val slabTax = slabCgst + slabSgst
                SlabSummary(
                    gstRate = rate,
                    taxableAmount = slabTaxable,
                    cgstRate = rate / 2.0,
                    sgstRate = rate / 2.0,
                    cgstAmount = slabCgst,
                    sgstAmount = slabSgst,
                    totalTaxAmount = slabTax
                )
            }
            .sortedBy { it.gstRate }

        // Step 5: Overall bill totals
        val totalTaxable = itemCalculations.sumOf { it.taxableAmount }
        val totalCgst = itemCalculations.sumOf { it.cgstAmount }
        val totalSgst = itemCalculations.sumOf { it.sgstAmount }
        val totalTax = totalCgst + totalSgst
        val rawGrandTotal = totalTaxable + totalTax
        val finalPayable = round(rawGrandTotal)
        val roundOffAmount = finalPayable - rawGrandTotal
        val totalItemsCount = cartItems.sumOf { it.quantity }
        val totalDiscount = itemDiscountTotal + effectiveOverallDiscount

        return BillSummary(
            items = itemCalculations,
            grossSubtotal = grossSubtotal,
            itemDiscountTotal = itemDiscountTotal,
            overallDiscountAmount = effectiveOverallDiscount,
            totalDiscount = totalDiscount,
            totalTaxableAmount = totalTaxable,
            totalCgst = totalCgst,
            totalSgst = totalSgst,
            totalTax = totalTax,
            rawGrandTotal = rawGrandTotal,
            roundOffAmount = roundOffAmount,
            finalPayable = finalPayable,
            slabSummaries = slabSummaries,
            totalItemsCount = totalItemsCount
        )
    }

    /**
     * Formats an invoice number sequentially, e.g. INV-20260822-0042
     */
    fun formatInvoiceNumber(sequence: Long, timestamp: Long = System.currentTimeMillis()): String {
        val dateFormat = SimpleDateFormat("yyyyMMdd", Locale.getDefault())
        val datePart = dateFormat.format(Date(timestamp))
        val seqPart = String.format(Locale.getDefault(), "%04d", sequence % 10000)
        return "INV-$datePart-$seqPart"
    }

    /**
     * Calculates change due when cash is tendered.
     */
    fun calculateChangeDue(finalPayable: Double, tenderedAmount: Double): Double {
        return max(0.0, tenderedAmount - finalPayable)
    }
}
