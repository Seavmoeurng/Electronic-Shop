package com.example.phoneshopsm.utils

import com.example.phoneshopsm.data.local.AppDatabase
import com.example.phoneshopsm.data.local.entity.Brand
import com.example.phoneshopsm.data.local.entity.Category
import com.example.phoneshopsm.data.local.entity.Product
import com.example.phoneshopsm.data.local.entity.Supplier
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.random.Random

@Singleton
class DatabaseSeeder @Inject constructor(
    private val db: AppDatabase
) {

    suspend fun seedDatabaseIfEmpty() = withContext(Dispatchers.IO) {
        val productCount = db.productDao().getAllProductsWithDetails().first().size
        if (productCount < 100) {
            seed()
        }
    }

    private suspend fun seed() {
        val categoryDao = db.categoryDao()
        val brandDao = db.brandDao()
        val supplierDao = db.supplierDao()
        val productDao = db.productDao()

        // 1. Categories
        val categories = listOf(
            Category(name = "Smartphones", description = "All mobile phones"),
            Category(name = "Laptops", description = "MacBooks, Windows laptops"),
            Category(name = "Tablets", description = "iPads, Android tablets"),
            Category(name = "Accessories", description = "Cables, chargers, cases")
        )
        categories.forEach { categoryDao.insertCategory(it) }

        // 2. Brands
        val brands = listOf(
            Brand(name = "Apple"), Brand(name = "Samsung"), Brand(name = "Xiaomi"), 
            Brand(name = "Oppo"), Brand(name = "Vivo"), Brand(name = "Asus"), 
            Brand(name = "Dell"), Brand(name = "HP"), Brand(name = "Lenovo"), Brand(name = "Sony")
        )
        brands.forEach { brandDao.insertBrand(it) }

        // 3. Suppliers
        val suppliers = listOf(
            Supplier(name = "TechSource KH", companyName = "TechSource Cambodia", phone = "012000111"),
            Supplier(name = "Global Electronics", companyName = "Global Electronics Ltd", phone = "098000222"),
            Supplier(name = "K-Imports", companyName = "Khmer Imports", phone = "010000333")
        )
        suppliers.forEach { supplierDao.insertSupplier(it) }

        // Fetch IDs to link products
        val catList = categoryDao.getAllCategories().first()
        val brandList = brandDao.getAllBrands().first()
        val supplierList = supplierDao.getAllSuppliers().first()

        if (catList.isEmpty() || brandList.isEmpty() || supplierList.isEmpty()) return

        val catMap = catList.associateBy { it.name }
        val brandMap = brandList.associateBy { it.name }

        // 4. Products generator
        val productsToInsert = mutableListOf<Product>()
        
        // Generate 100 products
        val productNames = generateProductNames()

        for (i in 0 until 100) {
            val nameInfo = productNames[i % productNames.size]
            val catId = catMap[nameInfo.category]?.id ?: catList.random().id
            val brandId = brandMap[nameInfo.brand]?.id ?: brandList.random().id
            
            // Generate some random suffix to make them unique if we loop around
            val suffix = if (i >= productNames.size) " Gen ${i / productNames.size + 1}" else ""
            val finalName = "${nameInfo.name}$suffix"
            
            val basePrice = nameInfo.basePrice + Random.nextDouble(-50.0, 50.0)
            val costPrice = maxOf(10.0, basePrice * 0.8) // 20% margin
            
            // Generate specs based on category
            val isPhone = nameInfo.category == "Smartphones"
            val isLaptop = nameInfo.category == "Laptops"
            val isApple = nameInfo.brand == "Apple"
            
            val cpu = if (isPhone) (if (isApple) "A17 Pro" else "Snapdragon 8 Gen 3") else (if (isLaptop) "Intel Core i7" else null)
            val ram = if (isPhone || isLaptop) (if (isLaptop) "16GB" else "8GB") else null
            val gpu = if (isLaptop) "NVIDIA RTX 4060" else null
            val battery = if (isPhone) "5000 mAh" else (if (isLaptop) "70 Wh" else null)
            val os = if (isPhone) (if (isApple) "iOS 17" else "Android 14") else (if (isLaptop) (if (isApple) "macOS Sonoma" else "Windows 11") else null)
            val screenSize = if (isPhone) "6.7 inches" else (if (isLaptop) "15.6 inches" else null)

            productsToInsert.add(
                Product(
                    name = finalName,
                    barcode = "BARCODE-${10000 + i}",
                    categoryId = catId,
                    brandId = brandId,
                    description = "High quality ${nameInfo.category} from ${nameInfo.brand}",
                    costPrice = costPrice,
                    sellPrice = basePrice,
                    stockQuantity = Random.nextInt(5, 50),
                    imageUri = null,
                    cpu = cpu,
                    ram = ram,
                    gpu = gpu,
                    battery = battery,
                    os = os,
                    screenSize = screenSize
                )
            )
        }

        productsToInsert.forEach { productDao.insertProduct(it) }
    }

    private data class ProductInfo(val name: String, val category: String, val brand: String, val basePrice: Double)

    private fun generateProductNames(): List<ProductInfo> = listOf(
        ProductInfo("iPhone 15 Pro Max", "Smartphones", "Apple", 1199.0),
        ProductInfo("iPhone 15 Pro", "Smartphones", "Apple", 999.0),
        ProductInfo("iPhone 15", "Smartphones", "Apple", 799.0),
        ProductInfo("iPhone 14 Pro Max", "Smartphones", "Apple", 1099.0),
        ProductInfo("iPhone 14", "Smartphones", "Apple", 699.0),
        ProductInfo("Galaxy S24 Ultra", "Smartphones", "Samsung", 1299.0),
        ProductInfo("Galaxy S24+", "Smartphones", "Samsung", 999.0),
        ProductInfo("Galaxy S24", "Smartphones", "Samsung", 799.0),
        ProductInfo("Galaxy A55", "Smartphones", "Samsung", 450.0),
        ProductInfo("Galaxy Z Fold 5", "Smartphones", "Samsung", 1799.0),
        ProductInfo("Xiaomi 14 Ultra", "Smartphones", "Xiaomi", 1100.0),
        ProductInfo("Xiaomi 14", "Smartphones", "Xiaomi", 800.0),
        ProductInfo("Redmi Note 13 Pro", "Smartphones", "Xiaomi", 350.0),
        ProductInfo("Oppo Find X7 Ultra", "Smartphones", "Oppo", 1000.0),
        ProductInfo("Oppo Reno 11", "Smartphones", "Oppo", 450.0),
        ProductInfo("Vivo X100 Pro", "Smartphones", "Vivo", 950.0),
        ProductInfo("Vivo V30", "Smartphones", "Vivo", 400.0),
        ProductInfo("MacBook Pro 16 M3 Max", "Laptops", "Apple", 3499.0),
        ProductInfo("MacBook Pro 14 M3 Pro", "Laptops", "Apple", 1999.0),
        ProductInfo("MacBook Air M3", "Laptops", "Apple", 1099.0),
        ProductInfo("XPS 15", "Laptops", "Dell", 1500.0),
        ProductInfo("XPS 13", "Laptops", "Dell", 1200.0),
        ProductInfo("Inspiron 15", "Laptops", "Dell", 600.0),
        ProductInfo("Spectre x360", "Laptops", "HP", 1400.0),
        ProductInfo("Envy 14", "Laptops", "HP", 1000.0),
        ProductInfo("Pavilion 15", "Laptops", "HP", 550.0),
        ProductInfo("ThinkPad X1 Carbon", "Laptops", "Lenovo", 1600.0),
        ProductInfo("Yoga 9i", "Laptops", "Lenovo", 1300.0),
        ProductInfo("Legion Pro 7i", "Laptops", "Lenovo", 2000.0),
        ProductInfo("ROG Zephyrus G14", "Laptops", "Asus", 1500.0),
        ProductInfo("ZenBook 14", "Laptops", "Asus", 1100.0),
        ProductInfo("iPad Pro 12.9 M2", "Tablets", "Apple", 1099.0),
        ProductInfo("iPad Air 5", "Tablets", "Apple", 599.0),
        ProductInfo("iPad 10th Gen", "Tablets", "Apple", 449.0),
        ProductInfo("Galaxy Tab S9 Ultra", "Tablets", "Samsung", 1199.0),
        ProductInfo("Galaxy Tab S9", "Tablets", "Samsung", 799.0),
        ProductInfo("Xiaomi Pad 6", "Tablets", "Xiaomi", 350.0),
        ProductInfo("AirPods Pro 2", "Accessories", "Apple", 249.0),
        ProductInfo("AirPods Max", "Accessories", "Apple", 549.0),
        ProductInfo("Galaxy Buds 2 Pro", "Accessories", "Samsung", 199.0),
        ProductInfo("WF-1000XM5", "Accessories", "Sony", 298.0),
        ProductInfo("WH-1000XM5", "Accessories", "Sony", 398.0),
        ProductInfo("20W USB-C Adapter", "Accessories", "Apple", 19.0),
        ProductInfo("MagSafe Charger", "Accessories", "Apple", 39.0),
        ProductInfo("45W Fast Charger", "Accessories", "Samsung", 45.0),
        ProductInfo("USB-C to C Cable 2m", "Accessories", "Samsung", 15.0),
        ProductInfo("Dell Universal Dock D6000", "Accessories", "Dell", 190.0)
    )
}
