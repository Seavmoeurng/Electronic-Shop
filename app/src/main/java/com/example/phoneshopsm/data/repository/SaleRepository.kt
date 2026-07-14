package com.example.phoneshopsm.data.repository

import androidx.room.withTransaction
import com.example.phoneshopsm.data.local.AppDatabase
import com.example.phoneshopsm.data.local.dao.SaleDao
import com.example.phoneshopsm.data.local.entity.Sale
import com.example.phoneshopsm.data.local.entity.SaleItem
import com.example.phoneshopsm.data.local.entity.SaleWithDetails
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SaleRepository @Inject constructor(
    private val db: AppDatabase,
    private val saleDao: SaleDao
) {
    fun getAllSales(): Flow<List<SaleWithDetails>> = saleDao.getAllSales()

    suspend fun getSaleById(id: Int): SaleWithDetails? = saleDao.getSaleById(id)

    suspend fun createSale(sale: Sale, items: List<SaleItem>): Int {
        var generatedSaleId = 0
        db.withTransaction {
            generatedSaleId = saleDao.insertSale(sale).toInt()
            
            val itemsWithSaleId = items.map { it.copy(saleId = generatedSaleId) }
            saleDao.insertSaleItems(itemsWithSaleId)

            // Decrease product stock quantities
            for (item in itemsWithSaleId) {
                saleDao.decreaseProductStock(item.productId, item.quantity)
            }
        }
        return generatedSaleId
    }

    fun getTotalSalesAmount(): Flow<Double?> = saleDao.getTotalSalesAmount()
}
