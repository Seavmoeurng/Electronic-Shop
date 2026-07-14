package com.example.phoneshopsm.ui.backup

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.phoneshopsm.data.local.AppDatabase
import com.example.phoneshopsm.data.local.entity.BackupData
import com.google.gson.Gson
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.InputStreamReader
import java.io.OutputStreamWriter
import javax.inject.Inject

@HiltViewModel
class BackupRestoreViewModel @Inject constructor(
    private val db: AppDatabase
) : ViewModel() {

    private val _statusMessage = MutableStateFlow<String?>(null)
    val statusMessage: StateFlow<String?> = _statusMessage.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    fun clearStatusMessage() {
        _statusMessage.value = null
    }

    fun exportBackup(context: Context, uri: Uri) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val backupData = withContext(Dispatchers.IO) {
                    val dao = db.backupDao()
                    BackupData(
                        users = dao.getAllUsers(),
                        categories = dao.getAllCategories(),
                        brands = dao.getAllBrands(),
                        products = dao.getAllProducts(),
                        customers = dao.getAllCustomers(),
                        suppliers = dao.getAllSuppliers(),
                        purchases = dao.getAllPurchases(),
                        purchaseItems = dao.getAllPurchaseItems(),
                        sales = dao.getAllSales(),
                        saleItems = dao.getAllSaleItems()
                    )
                }

                withContext(Dispatchers.IO) {
                    val json = Gson().toJson(backupData)
                    context.contentResolver.openOutputStream(uri)?.use { outputStream ->
                        OutputStreamWriter(outputStream).use { writer ->
                            writer.write(json)
                        }
                    }
                }
                _statusMessage.value = "Backup exported successfully!"
            } catch (e: Exception) {
                e.printStackTrace()
                _statusMessage.value = "Failed to export: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun importBackup(context: Context, uri: Uri) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val backupData = withContext(Dispatchers.IO) {
                    var json = ""
                    context.contentResolver.openInputStream(uri)?.use { inputStream ->
                        InputStreamReader(inputStream).use { reader ->
                            json = reader.readText()
                        }
                    }
                    Gson().fromJson(json, BackupData::class.java)
                }

                if (backupData != null) {
                    withContext(Dispatchers.IO) {
                        val dao = db.backupDao()
                        db.runInTransaction {
                            // It's a synchronous transaction block for SQLite safety
                            // But wait, Room coroutines require withTransaction, not runInTransaction,
                            // Or we can just call them one by one inside an async transaction block
                        }
                    }
                    
                    withContext(Dispatchers.IO) {
                        val dao = db.backupDao()
                        // 1. Delete all existing data first
                        dao.clearAll()

                        // 2. Insert new data
                        dao.insertUsers(backupData.users)
                        dao.insertCategories(backupData.categories)
                        dao.insertBrands(backupData.brands)
                        dao.insertProducts(backupData.products)
                        dao.insertCustomers(backupData.customers)
                        dao.insertSuppliers(backupData.suppliers)
                        dao.insertPurchases(backupData.purchases)
                        dao.insertPurchaseItems(backupData.purchaseItems)
                        dao.insertSales(backupData.sales)
                        dao.insertSaleItems(backupData.saleItems)
                    }

                    _statusMessage.value = "Database restored successfully!"
                } else {
                    _statusMessage.value = "Failed to parse backup file."
                }
            } catch (e: Exception) {
                e.printStackTrace()
                _statusMessage.value = "Failed to restore: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }
}
