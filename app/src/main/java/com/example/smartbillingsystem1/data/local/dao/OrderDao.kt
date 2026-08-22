package com.example.smartbillingsystem1.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import com.example.smartbillingsystem1.data.local.entity.OrderEntity
import com.example.smartbillingsystem1.data.local.entity.OrderItemEntity
import com.example.smartbillingsystem1.data.local.entity.OrderWithItemsEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface OrderDao {
    @Query("SELECT * FROM orders ORDER BY createdAt DESC")
    fun getAllOrders(): Flow<List<OrderEntity>>

    @Transaction
    @Query("SELECT * FROM orders ORDER BY createdAt DESC")
    fun getAllOrdersWithItems(): Flow<List<OrderWithItemsEntity>>

    @Query("SELECT * FROM orders WHERE id = :orderId")
    fun getOrderById(orderId: Long): Flow<OrderEntity?>

    @Transaction
    @Query("SELECT * FROM orders WHERE id = :orderId")
    fun getOrderWithItemsById(orderId: Long): Flow<OrderWithItemsEntity?>

    @Transaction
    @Query("SELECT * FROM orders WHERE id = :orderId")
    suspend fun getOrderWithItemsByIdDirect(orderId: Long): OrderWithItemsEntity?

    @Query("SELECT * FROM orders WHERE invoiceNumber = :invoiceNumber")
    suspend fun getOrderByInvoiceNumber(invoiceNumber: String): OrderEntity?

    @Query("SELECT * FROM orders WHERE invoiceNumber LIKE '%' || :query || '%' OR customerName LIKE '%' || :query || '%' OR customerPhone LIKE '%' || :query || '%' ORDER BY createdAt DESC")
    fun searchOrders(query: String): Flow<List<OrderEntity>>

    @Query("SELECT * FROM orders WHERE createdAt >= :startTime AND createdAt <= :endTime ORDER BY createdAt DESC")
    fun getOrdersInDateRange(startTime: Long, endTime: Long): Flow<List<OrderEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrder(order: OrderEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrderItems(items: List<OrderItemEntity>): List<Long>

    @Query("SELECT COUNT(*) FROM orders")
    suspend fun getTotalOrdersCount(): Int

    @Query("SELECT COALESCE(SUM(finalPayable), 0.0) FROM orders")
    suspend fun getTotalRevenue(): Double

    @Query("SELECT COALESCE(SUM(totalTaxAmount), 0.0) FROM orders")
    suspend fun getTotalTaxCollected(): Double
}
