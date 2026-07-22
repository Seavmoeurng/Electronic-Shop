package com.example.phoneshopsm.navigation

/**
 * Defines all navigation routes in the application.
 * Using a sealed class for type-safe navigation destinations.
 */
sealed class Screen(val route: String) {
    // Auth flow
    data object Splash : Screen("splash")
    data object Login : Screen("login")

    // Main bottom nav destinations
    data object Dashboard : Screen("dashboard")
    data object Products : Screen("products")
    data object Pos : Screen("pos")
    data object Transactions : Screen("transactions")
    data object More : Screen("more")

    // Category
    data object Categories : Screen("categories")
    data object AddCategory : Screen("add_category")
    data object EditCategory : Screen("edit_category/{categoryId}") {
        fun createRoute(categoryId: Int) = "edit_category/$categoryId"
    }

    // Brand
    data object Brands : Screen("brands")
    data object AddBrand : Screen("add_brand")
    data object EditBrand : Screen("edit_brand/{brandId}") {
        fun createRoute(brandId: Int) = "edit_brand/$brandId"
    }

    // Product
    data object AddProduct : Screen("add_product")
    data object EditProduct : Screen("edit_product/{productId}") {
        fun createRoute(productId: Int) = "edit_product/$productId"
    }
    data object PosProductDetail : Screen("pos_product_detail/{productId}") {
        fun createRoute(productId: Int) = "pos_product_detail/$productId"
    }

    // Customer
    data object Customers : Screen("customers")
    data object AddCustomer : Screen("add_customer")
    data object EditCustomer : Screen("edit_customer/{customerId}") {
        fun createRoute(customerId: Int) = "edit_customer/$customerId"
    }
    data object CustomerDetail : Screen("customer_detail/{customerId}") {
        fun createRoute(customerId: Int) = "customer_detail/$customerId"
    }

    // Supplier
    data object Suppliers : Screen("suppliers")
    data object AddSupplier : Screen("add_supplier")
    data object EditSupplier : Screen("edit_supplier/{supplierId}") {
        fun createRoute(supplierId: Int) = "edit_supplier/$supplierId"
    }
    data object SupplierDetail : Screen("supplier_detail/{supplierId}") {
        fun createRoute(supplierId: Int) = "supplier_detail/$supplierId"
    }

    // Purchase
    data object Purchases : Screen("purchases")
    data object AddPurchase : Screen("add_purchase")
    data object PurchaseDetail : Screen("purchase_detail/{purchaseId}") {
        fun createRoute(purchaseId: Int) = "purchase_detail/$purchaseId"
    }

    // Sale / Receipt
    data object Receipt : Screen("receipt/{saleId}") {
        fun createRoute(saleId: Int) = "receipt/$saleId"
    }
    data object TransactionDetail : Screen("transaction_detail/{saleId}") {
        fun createRoute(saleId: Int) = "transaction_detail/$saleId"
    }

    // Reports
    data object Reports : Screen("reports")

    // Settings
    data object Settings : Screen("settings")
    data object QrPaymentSettings : Screen("qr_payment_settings")
    data object TelegramSettings : Screen("telegram_settings")
    data object ChangePassword : Screen("change_password")

    // Backup & Restore
    data object BackupRestore : Screen("backup_restore")
}
