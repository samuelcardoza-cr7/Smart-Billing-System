package com.example.smartbillingsystem1.data.repository

import com.example.smartbillingsystem1.data.local.dao.ProductDao
import com.example.smartbillingsystem1.data.local.entity.ProductEntity
import com.example.smartbillingsystem1.domain.model.Product
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class ProductRepository(
    private val productDao: ProductDao
) {
    fun getAllProducts(): Flow<List<Product>> {
        return productDao.getAllProducts().map { list -> list.map { it.toDomain() } }
    }

    fun getProductById(id: Long): Flow<Product?> {
        return productDao.getProductById(id).map { it?.toDomain() }
    }

    suspend fun getProductByIdDirect(id: Long): Product? {
        return productDao.getProductByIdDirect(id)?.toDomain()
    }

    fun searchProducts(query: String): Flow<List<Product>> {
        return productDao.searchProducts(query).map { list -> list.map { it.toDomain() } }
    }

    fun getProductsByCategory(category: String): Flow<List<Product>> {
        return productDao.getProductsByCategory(category).map { list -> list.map { it.toDomain() } }
    }

    suspend fun addProduct(product: Product): Long {
        return productDao.insertProduct(ProductEntity.fromDomain(product))
    }

    suspend fun updateProduct(product: Product) {
        productDao.updateProduct(ProductEntity.fromDomain(product))
    }

    suspend fun deleteProduct(product: Product) {
        productDao.deleteProduct(ProductEntity.fromDomain(product))
    }

    suspend fun reduceStock(productId: Long, quantity: Int) {
        productDao.reduceStock(productId, quantity, System.currentTimeMillis())
    }

    suspend fun getProductCount(): Int {
        return productDao.getProductCount()
    }
}
