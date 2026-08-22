package com.example.smartbillingsystem1.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.smartbillingsystem1.domain.model.Product

@Entity(tableName = "products")
data class ProductEntity(
    @PrimaryKey(autoGenerate = true)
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
    fun toDomain(): Product {
        return Product(
            id = id,
            name = name,
            price = price,
            stockQuantity = stockQuantity,
            category = category,
            gstRate = gstRate,
            barcode = barcode,
            createdAt = createdAt,
            updatedAt = updatedAt
        )
    }

    companion object {
        fun fromDomain(product: Product): ProductEntity {
            return ProductEntity(
                id = product.id,
                name = product.name,
                price = product.price,
                stockQuantity = product.stockQuantity,
                category = product.category,
                gstRate = product.gstRate,
                barcode = product.barcode,
                createdAt = product.createdAt,
                updatedAt = product.updatedAt
            )
        }
    }
}
