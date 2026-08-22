package com.example.smartbillingsystem1.data.local.entity

import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import androidx.room.Relation
import com.example.smartbillingsystem1.domain.model.Order
import com.example.smartbillingsystem1.domain.model.OrderItem
import com.example.smartbillingsystem1.domain.model.OrderWithItems
import com.example.smartbillingsystem1.domain.model.PaymentMethod

@Entity(tableName = "orders")
data class OrderEntity(
    @PrimaryKey(autoGenerate = true)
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
) {
    fun toDomain(): Order {
        return Order(
            id = id,
            invoiceNumber = invoiceNumber,
            createdAt = createdAt,
            grossSubtotal = grossSubtotal,
            itemDiscountTotal = itemDiscountTotal,
            overallDiscountAmount = overallDiscountAmount,
            totalDiscount = totalDiscount,
            taxableAmount = taxableAmount,
            cgstAmount = cgstAmount,
            sgstAmount = sgstAmount,
            totalTaxAmount = totalTaxAmount,
            rawGrandTotal = rawGrandTotal,
            roundOffAmount = roundOffAmount,
            finalPayable = finalPayable,
            paymentMethod = paymentMethod,
            amountTendered = amountTendered,
            changeDue = changeDue,
            cashAmount = cashAmount,
            upiAmount = upiAmount,
            transactionRef = transactionRef,
            customerName = customerName,
            customerPhone = customerPhone,
            totalItemsCount = totalItemsCount
        )
    }

    companion object {
        fun fromDomain(order: Order): OrderEntity {
            return OrderEntity(
                id = order.id,
                invoiceNumber = order.invoiceNumber,
                createdAt = order.createdAt,
                grossSubtotal = order.grossSubtotal,
                itemDiscountTotal = order.itemDiscountTotal,
                overallDiscountAmount = order.overallDiscountAmount,
                totalDiscount = order.totalDiscount,
                taxableAmount = order.taxableAmount,
                cgstAmount = order.cgstAmount,
                sgstAmount = order.sgstAmount,
                totalTaxAmount = order.totalTaxAmount,
                rawGrandTotal = order.rawGrandTotal,
                roundOffAmount = order.roundOffAmount,
                finalPayable = order.finalPayable,
                paymentMethod = order.paymentMethod,
                amountTendered = order.amountTendered,
                changeDue = order.changeDue,
                cashAmount = order.cashAmount,
                upiAmount = order.upiAmount,
                transactionRef = order.transactionRef,
                customerName = order.customerName,
                customerPhone = order.customerPhone,
                totalItemsCount = order.totalItemsCount
            )
        }
    }
}

@Entity(
    tableName = "order_items",
    foreignKeys = [
        ForeignKey(
            entity = OrderEntity::class,
            parentColumns = ["id"],
            childColumns = ["orderId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["orderId"])]
)
data class OrderItemEntity(
    @PrimaryKey(autoGenerate = true)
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
) {
    fun toDomain(): OrderItem {
        return OrderItem(
            id = id,
            orderId = orderId,
            productId = productId,
            productName = productName,
            unitPrice = unitPrice,
            quantity = quantity,
            category = category,
            gstRate = gstRate,
            rawSubtotal = rawSubtotal,
            discountAmount = discountAmount,
            taxableAmount = taxableAmount,
            cgstAmount = cgstAmount,
            sgstAmount = sgstAmount,
            totalTaxAmount = totalTaxAmount,
            grandTotal = grandTotal
        )
    }

    companion object {
        fun fromDomain(item: OrderItem, orderId: Long): OrderItemEntity {
            return OrderItemEntity(
                id = item.id,
                orderId = orderId,
                productId = item.productId,
                productName = item.productName,
                unitPrice = item.unitPrice,
                quantity = item.quantity,
                category = item.category,
                gstRate = item.gstRate,
                rawSubtotal = item.rawSubtotal,
                discountAmount = item.discountAmount,
                taxableAmount = item.taxableAmount,
                cgstAmount = item.cgstAmount,
                sgstAmount = item.sgstAmount,
                totalTaxAmount = item.totalTaxAmount,
                grandTotal = item.grandTotal
            )
        }
    }
}

data class OrderWithItemsEntity(
    @Embedded val order: OrderEntity,
    @Relation(
        parentColumn = "id",
        entityColumn = "orderId"
    )
    val items: List<OrderItemEntity>
) {
    fun toDomain(): OrderWithItems {
        return OrderWithItems(
            order = order.toDomain(),
            items = items.map { it.toDomain() }
        )
    }
}
