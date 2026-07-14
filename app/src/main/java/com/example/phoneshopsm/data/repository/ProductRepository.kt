package com.example.phoneshopsm.data.repository

import com.example.phoneshopsm.data.local.dao.ProductDao
import com.example.phoneshopsm.data.local.entity.Product
import com.example.phoneshopsm.data.local.entity.ProductWithDetails
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ProductRepository @Inject constructor(
    private val productDao: ProductDao
) {
    fun getAllProductsWithDetails(): Flow<List<ProductWithDetails>> = productDao.getAllProductsWithDetails()

    suspend fun getProductById(id: Int): Product? = productDao.getProductById(id)

    suspend fun getProductWithDetailsById(id: Int): ProductWithDetails? = productDao.getProductWithDetailsById(id)

    suspend fun getProductByBarcode(barcode: String): Product? = productDao.getProductByBarcode(barcode)

    suspend fun insertProduct(product: Product) {
        productDao.insertProduct(product)
    }

    suspend fun updateProduct(product: Product) {
        productDao.updateProduct(product)
    }

    suspend fun deleteProduct(product: Product) {
        productDao.deleteProduct(product)
    }

    fun countLowStockProducts(): Flow<Int> = productDao.countLowStockProducts()

    suspend fun adjustStock(productId: Int, amount: Int) {
        productDao.adjustStock(productId, amount)
    }
}
