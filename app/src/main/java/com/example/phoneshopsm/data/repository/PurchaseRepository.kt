package com.example.phoneshopsm.data.repository

import androidx.room.withTransaction
import com.example.phoneshopsm.data.local.AppDatabase
import com.example.phoneshopsm.data.local.dao.PurchaseDao
import com.example.phoneshopsm.data.local.entity.Purchase
import com.example.phoneshopsm.data.local.entity.PurchaseItem
import com.example.phoneshopsm.data.local.entity.PurchaseWithDetails
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class PurchaseRepository @Inject constructor(
    private val db: AppDatabase,
    private val purchaseDao: PurchaseDao
) {
    fun getAllPurchases(): Flow<List<PurchaseWithDetails>> = purchaseDao.getAllPurchases()

    suspend fun getPurchaseById(id: Int): PurchaseWithDetails? = purchaseDao.getPurchaseById(id)

    suspend fun createPurchase(purchase: Purchase, items: List<PurchaseItem>) {
        db.withTransaction {
            val purchaseId = purchaseDao.insertPurchase(purchase).toInt()
            
            val itemsWithPurchaseId = items.map { it.copy(purchaseId = purchaseId) }
            purchaseDao.insertPurchaseItems(itemsWithPurchaseId)

            // Update product stock quantities
            for (item in itemsWithPurchaseId) {
                purchaseDao.updateProductStock(item.productId, item.quantity)
            }
        }
    }

    fun getTotalPurchasesAmount(): Flow<Double?> = purchaseDao.getTotalPurchasesAmount()
}
