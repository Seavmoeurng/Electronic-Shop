package com.example.phoneshopsm.data.utils

import com.example.phoneshopsm.data.local.dao.*
import com.example.phoneshopsm.data.local.entity.*
import com.example.phoneshopsm.utils.SecurityUtils
import kotlinx.coroutines.flow.first
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SampleDataInitializer @Inject constructor(
    private val userDao: UserDao,
    private val categoryDao: CategoryDao,
    private val brandDao: BrandDao,
    private val productDao: ProductDao,
    private val customerDao: CustomerDao,
    private val supplierDao: SupplierDao
) {
    suspend fun initializeSampleData() {
        // 1. User
        if (userDao.getUserCount() == 0) {
            userDao.insertUser(
                User(
                    username = "admin",
                    passwordHash = SecurityUtils.hashPassword("admin123"),
                    fullName = "System Administrator",
                    role = "admin"
                )
            )
        }

        // 2. Categories
        if (categoryDao.getAllCategories().first().isEmpty()) {
            val phoneId = categoryDao.insertCategory(Category(name = "Phones", description = "Smartphones and mobile devices"))
            val laptopId = categoryDao.insertCategory(Category(name = "Laptops", description = "Portable computers"))
            val tabletId = categoryDao.insertCategory(Category(name = "Tablets", description = "Tablet devices"))

            // 3. Brands
            val appleId = brandDao.insertBrand(Brand(name = "Apple", description = "Premium technology brand"))
            val samsungId = brandDao.insertBrand(Brand(name = "Samsung", description = "Leader in display and memory"))
            val dellId = brandDao.insertBrand(Brand(name = "Dell", description = "Performance computing"))

            // 4. Products (10 items)
            val sampleProducts = listOf(
                Product(name = "iPhone 15 Pro", categoryId = phoneId.toInt(), brandId = appleId.toInt(), barcode = "AAPL001", costPrice = 900.0, sellPrice = 1099.0, stockQuantity = 10),
                Product(name = "iPhone 15", categoryId = phoneId.toInt(), brandId = appleId.toInt(), barcode = "AAPL002", costPrice = 700.0, sellPrice = 799.0, stockQuantity = 15),
                Product(name = "Galaxy S24 Ultra", categoryId = phoneId.toInt(), brandId = samsungId.toInt(), barcode = "SAMS001", costPrice = 1000.0, sellPrice = 1299.0, stockQuantity = 8),
                Product(name = "Galaxy S24", categoryId = phoneId.toInt(), brandId = samsungId.toInt(), barcode = "SAMS002", costPrice = 650.0, sellPrice = 799.0, stockQuantity = 12),
                Product(name = "MacBook Pro M3", categoryId = laptopId.toInt(), brandId = appleId.toInt(), barcode = "AAPL003", costPrice = 1300.0, sellPrice = 1599.0, stockQuantity = 5),
                Product(name = "MacBook Air M2", categoryId = laptopId.toInt(), brandId = appleId.toInt(), barcode = "AAPL004", costPrice = 850.0, sellPrice = 999.0, stockQuantity = 10),
                Product(name = "Dell XPS 13", categoryId = laptopId.toInt(), brandId = dellId.toInt(), barcode = "DELL001", costPrice = 900.0, sellPrice = 1199.0, stockQuantity = 4),
                Product(name = "Dell XPS 15", categoryId = laptopId.toInt(), brandId = dellId.toInt(), barcode = "DELL002", costPrice = 1400.0, sellPrice = 1799.0, stockQuantity = 3),
                Product(name = "iPad Pro M2", categoryId = tabletId.toInt(), brandId = appleId.toInt(), barcode = "AAPL005", costPrice = 750.0, sellPrice = 899.0, stockQuantity = 7),
                Product(name = "Galaxy Tab S9", categoryId = tabletId.toInt(), brandId = samsungId.toInt(), barcode = "SAMS003", costPrice = 600.0, sellPrice = 799.0, stockQuantity = 6)
            )
            sampleProducts.forEach { productDao.insertProduct(it) }

            // 5. Customers
            val sampleCustomers = listOf(
                Customer(name = "John Doe", phone = "012345678", email = "john@example.com", address = "Phnom Penh"),
                Customer(name = "Jane Smith", phone = "098765432", email = "jane@example.com", address = "Siem Reap")
            )
            sampleCustomers.forEach { customerDao.insertCustomer(it) }

            // 6. Suppliers
            val sampleSuppliers = listOf(
                Supplier(name = "Global Tech Distribution", phone = "011222333", email = "sales@globaltech.com", address = "Hong Kong"),
                Supplier(name = "Local Electronics Hub", phone = "023888999", email = "info@localhub.com", address = "Phnom Penh")
            )
            sampleSuppliers.forEach { supplierDao.insertSupplier(it) }
        }
    }
}
