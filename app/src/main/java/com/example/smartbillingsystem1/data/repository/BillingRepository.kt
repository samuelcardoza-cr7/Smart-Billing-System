package com.example.smartbillingsystem1.data.repository

import androidx.room.withTransaction
import com.example.smartbillingsystem1.data.local.AppDatabase
import com.example.smartbillingsystem1.data.local.entity.OrderEntity
import com.example.smartbillingsystem1.data.local.entity.OrderItemEntity
import com.example.smartbillingsystem1.domain.calculator.BillingCalculator
import com.example.smartbillingsystem1.domain.model.BillSummary
import com.example.smartbillingsystem1.domain.model.Order
import com.example.smartbillingsystem1.domain.model.OrderItem
import com.example.smartbillingsystem1.domain.model.OrderWithItems
import com.example.smartbillingsystem1.domain.model.PaymentMethod
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class BillingRepository(
    private val database: AppDatabase
) {
    private val orderDao = database.orderDao()
    private val productDao = database.productDao()

    fun getAllOrders(): Flow<List<Order>> {
        return orderDao.getAllOrders().map { list -> list.map { it.toDomain() } }
    }

    fun getAllOrdersWithItems(): Flow<List<OrderWithItems>> {
        return orderDao.getAllOrdersWithItems().map { list -> list.map { it.toDomain() } }
    }

    fun getOrderWithItemsById(orderId: Long): Flow<OrderWithItems?> {
        return orderDao.getOrderWithItemsById(orderId).map { it?.toDomain() }
    }

    suspend fun getOrderWithItemsByIdDirect(orderId: Long): OrderWithItems? {
        return orderDao.getOrderWithItemsByIdDirect(orderId)?.toDomain()
    }

    fun searchOrders(query: String): Flow<List<Order>> {
        return orderDao.searchOrders(query).map { list -> list.map { it.toDomain() } }
    }

    suspend fun getNextInvoiceNumber(): String {
        val totalCount = orderDao.getTotalOrdersCount()
        return BillingCalculator.formatInvoiceNumber(totalCount + 1L)
    }

    suspend fun getTotalRevenue(): Double = orderDao.getTotalRevenue()
    suspend fun getTotalTaxCollected(): Double = orderDao.getTotalTaxCollected()
    suspend fun getTotalOrdersCount(): Int = orderDao.getTotalOrdersCount()

    /**
     * Executes the checkout transaction atomically:
     * 1. Inserts the Order record.
     * 2. Inserts all OrderItem records linked to the new Order ID.
     * 3. Decreases the stock quantity for each product purchased.
     */
    suspend fun completeSale(
        billSummary: BillSummary,
        paymentMethod: PaymentMethod,
        amountTendered: Double,
        changeDue: Double,
        cashAmount: Double,
        upiAmount: Double,
        transactionRef: String,
        customerName: String,
        customerPhone: String
    ): Long {
        return database.withTransaction {
            val totalCount = orderDao.getTotalOrdersCount()
            val invoiceNumber = BillingCalculator.formatInvoiceNumber(totalCount + 1L)

            val orderEntity = OrderEntity(
                invoiceNumber = invoiceNumber,
                createdAt = System.currentTimeMillis(),
                grossSubtotal = billSummary.grossSubtotal,
                itemDiscountTotal = billSummary.itemDiscountTotal,
                overallDiscountAmount = billSummary.overallDiscountAmount,
                totalDiscount = billSummary.totalDiscount,
                taxableAmount = billSummary.totalTaxableAmount,
                cgstAmount = billSummary.totalCgst,
                sgstAmount = billSummary.totalSgst,
                totalTaxAmount = billSummary.totalTax,
                rawGrandTotal = billSummary.rawGrandTotal,
                roundOffAmount = billSummary.roundOffAmount,
                finalPayable = billSummary.finalPayable,
                paymentMethod = paymentMethod,
                amountTendered = amountTendered,
                changeDue = changeDue,
                cashAmount = cashAmount,
                upiAmount = upiAmount,
                transactionRef = transactionRef,
                customerName = customerName,
                customerPhone = customerPhone,
                totalItemsCount = billSummary.totalItemsCount
            )

            val orderId = orderDao.insertOrder(orderEntity)

            val orderItemEntities = billSummary.items.map { calc ->
                OrderItemEntity(
                    orderId = orderId,
                    productId = calc.cartItem.product.id,
                    productName = calc.cartItem.product.name,
                    unitPrice = calc.cartItem.product.price,
                    quantity = calc.cartItem.quantity,
                    category = calc.cartItem.product.category,
                    gstRate = calc.gstRate,
                    rawSubtotal = calc.rawSubtotal,
                    discountAmount = calc.totalDiscount,
                    taxableAmount = calc.taxableAmount,
                    cgstAmount = calc.cgstAmount,
                    sgstAmount = calc.sgstAmount,
                    totalTaxAmount = calc.totalTaxAmount,
                    grandTotal = calc.grandTotal
                )
            }

            orderDao.insertOrderItems(orderItemEntities)

            // Deduct stock for all items
            for (calc in billSummary.items) {
                productDao.reduceStock(calc.cartItem.product.id, calc.cartItem.quantity, System.currentTimeMillis())
            }

            orderId
        }
    }
}
