package com.example.phoneshopsm.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.example.phoneshopsm.data.local.entity.Product
import com.example.phoneshopsm.data.local.entity.ProductWithDetails
import kotlinx.coroutines.flow.Flow

@Dao
interface ProductDao {
    @Transaction
    @Query("SELECT * FROM products ORDER BY name ASC")
    fun getAllProductsWithDetails(): Flow<List<ProductWithDetails>>

    @Transaction
    @Query("SELECT * FROM products WHERE categoryId = :categoryId ORDER BY name ASC")
    fun getProductsByCategory(categoryId: Int): Flow<List<ProductWithDetails>>

    @Transaction
    @Query("SELECT * FROM products WHERE brandId = :brandId ORDER BY name ASC")
    fun getProductsByBrand(brandId: Int): Flow<List<ProductWithDetails>>

    @Query("SELECT * FROM products WHERE id = :productId LIMIT 1")
    suspend fun getProductById(productId: Int): Product?

    @Transaction
    @Query("SELECT * FROM products WHERE id = :productId LIMIT 1")
    suspend fun getProductWithDetailsById(productId: Int): ProductWithDetails?

    @Query("SELECT * FROM products WHERE barcode = :barcode LIMIT 1")
    suspend fun getProductByBarcode(barcode: String): Product?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProduct(product: Product): Long

    @Update
    suspend fun updateProduct(product: Product)

    @Delete
    suspend fun deleteProduct(product: Product)

    @Query("UPDATE products SET stockQuantity = stockQuantity + :amount WHERE id = :productId")
    suspend fun adjustStock(productId: Int, amount: Int)

    @Query("SELECT COUNT(*) FROM products WHERE stockQuantity <= :threshold")
    fun countLowStockProducts(threshold: Int = 5): Flow<Int>
}
