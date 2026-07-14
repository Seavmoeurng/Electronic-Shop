package com.example.phoneshopsm.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import com.example.phoneshopsm.data.local.entity.Sale
import com.example.phoneshopsm.data.local.entity.SaleItem
import com.example.phoneshopsm.data.local.entity.SaleWithDetails
import kotlinx.coroutines.flow.Flow

@Dao
interface SaleDao {

    @Transaction
    @Query("SELECT * FROM sales ORDER BY date DESC")
    fun getAllSales(): Flow<List<SaleWithDetails>>

    @Transaction
    @Query("SELECT * FROM sales WHERE id = :saleId LIMIT 1")
    suspend fun getSaleById(saleId: Int): SaleWithDetails?

    @Insert
    suspend fun insertSale(sale: Sale): Long

    @Insert
    suspend fun insertSaleItems(items: List<SaleItem>)

    @Query("UPDATE products SET stockQuantity = stockQuantity - :amount WHERE id = :productId")
    suspend fun decreaseProductStock(productId: Int, amount: Int)

    @Query("SELECT SUM(netAmount) FROM sales")
    fun getTotalSalesAmount(): Flow<Double?>
}
