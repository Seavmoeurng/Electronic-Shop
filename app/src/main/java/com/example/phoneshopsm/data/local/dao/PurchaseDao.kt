package com.example.phoneshopsm.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import com.example.phoneshopsm.data.local.entity.Purchase
import com.example.phoneshopsm.data.local.entity.PurchaseItem
import com.example.phoneshopsm.data.local.entity.PurchaseWithDetails
import kotlinx.coroutines.flow.Flow

@Dao
interface PurchaseDao {

    @Transaction
    @Query("SELECT * FROM purchases ORDER BY date DESC")
    fun getAllPurchases(): Flow<List<PurchaseWithDetails>>

    @Transaction
    @Query("SELECT * FROM purchases WHERE id = :purchaseId LIMIT 1")
    suspend fun getPurchaseById(purchaseId: Int): PurchaseWithDetails?

    @Insert
    suspend fun insertPurchase(purchase: Purchase): Long

    @Insert
    suspend fun insertPurchaseItems(items: List<PurchaseItem>)

    @Query("UPDATE products SET stockQuantity = stockQuantity + :amount WHERE id = :productId")
    suspend fun updateProductStock(productId: Int, amount: Int)

    @Query("SELECT SUM(totalAmount) FROM purchases")
    fun getTotalPurchasesAmount(): Flow<Double?>
}
