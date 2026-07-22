package com.example.phoneshopsm.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.example.phoneshopsm.data.local.dao.BrandDao
import com.example.phoneshopsm.data.local.dao.CategoryDao
import com.example.phoneshopsm.data.local.dao.CustomerDao
import com.example.phoneshopsm.data.local.dao.ProductDao
import com.example.phoneshopsm.data.local.dao.PurchaseDao
import com.example.phoneshopsm.data.local.dao.SaleDao
import com.example.phoneshopsm.data.local.dao.ShiftDao
import com.example.phoneshopsm.data.local.dao.SupplierDao
import com.example.phoneshopsm.data.local.dao.UserDao
import com.example.phoneshopsm.data.local.entity.Brand
import com.example.phoneshopsm.data.local.entity.Category
import com.example.phoneshopsm.data.local.entity.Customer
import com.example.phoneshopsm.data.local.entity.Product
import com.example.phoneshopsm.data.local.entity.Purchase
import com.example.phoneshopsm.data.local.entity.PurchaseItem
import com.example.phoneshopsm.data.local.entity.Sale
import com.example.phoneshopsm.data.local.entity.SaleItem
import com.example.phoneshopsm.data.local.entity.Shift
import com.example.phoneshopsm.data.local.entity.Supplier
import com.example.phoneshopsm.data.local.entity.User

/**
 * Main Room database for the Phone and Laptop Shop Management System.
 */
@Database(
    entities = [
        User::class,
        Category::class,
        Brand::class,
        Product::class,
        Customer::class,
        Supplier::class,
        Purchase::class,
        PurchaseItem::class,
        Sale::class,
        SaleItem::class,
        Shift::class
    ],
    version = 8,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun userDao(): UserDao
    abstract fun categoryDao(): CategoryDao
    abstract fun brandDao(): BrandDao
    abstract fun productDao(): ProductDao
    abstract fun customerDao(): CustomerDao
    abstract fun supplierDao(): SupplierDao
    abstract fun purchaseDao(): PurchaseDao
    abstract fun saleDao(): SaleDao
    abstract fun backupDao(): com.example.phoneshopsm.data.local.dao.BackupDao
    abstract fun shiftDao(): ShiftDao
}
