package com.example.phoneshopsm.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.remember
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.navigation.NavType
import androidx.navigation.navArgument
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.phoneshopsm.data.local.datastore.SessionManager
import com.example.phoneshopsm.ui.auth.LoginScreen
import com.example.phoneshopsm.ui.auth.SplashScreen
import com.example.phoneshopsm.ui.category.CategoryScreen
import com.example.phoneshopsm.ui.brand.BrandScreen
import com.example.phoneshopsm.ui.product.AddEditProductScreen
import com.example.phoneshopsm.ui.customer.CustomerListScreen
import com.example.phoneshopsm.ui.customer.AddEditCustomerScreen
import com.example.phoneshopsm.ui.supplier.SupplierListScreen
import com.example.phoneshopsm.ui.supplier.AddEditSupplierScreen
import com.example.phoneshopsm.ui.purchase.PurchaseListScreen
import com.example.phoneshopsm.ui.purchase.AddPurchaseScreen
import com.example.phoneshopsm.ui.purchase.PurchaseDetailScreen
import com.example.phoneshopsm.ui.transaction.TransactionDetailScreen
import com.example.phoneshopsm.ui.settings.QrPaymentSettingsScreen
import com.example.phoneshopsm.ui.backup.BackupRestoreScreen
import com.example.phoneshopsm.ui.dashboard.DashboardScreen
import com.example.phoneshopsm.ui.more.MoreScreen
import com.example.phoneshopsm.ui.pos.PosScreen
import com.example.phoneshopsm.ui.product.ProductListScreen
import com.example.phoneshopsm.ui.report.ReportScreen
import com.example.phoneshopsm.ui.transaction.TransactionListScreen

/**
 * Root navigation graph for the application.
 * Handles Splash → Login → Main navigation flow.
 */
@Composable
fun AppNavGraph(sessionManager: SessionManager? = null) {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = Screen.Splash.route
    ) {
        // Splash screen
        composable(Screen.Splash.route) {
            SplashScreen(
                onNavigateToLogin = {
                    navController.navigate(Screen.Login.route) {
                        popUpTo(Screen.Splash.route) { inclusive = true }
                    }
                },
                onNavigateToMain = {
                    navController.navigate(Screen.Dashboard.route) {
                        popUpTo(Screen.Splash.route) { inclusive = true }
                    }
                }
            )
        }

        // Login screen
        composable(Screen.Login.route) {
            LoginScreen(
                onLoginSuccess = { isGuest ->
                    val destination = if (isGuest) Screen.Pos.route else Screen.Dashboard.route
                    navController.navigate(destination) {
                        popUpTo(Screen.Login.route) { inclusive = true }
                    }
                },
                onNavigateToRegister = {
                    navController.navigate("register")
                }
            )
        }

        // Register screen
        composable("register") {
            com.example.phoneshopsm.ui.auth.RegisterScreen(
                onRegisterSuccess = {
                    navController.navigate(Screen.Dashboard.route) {
                        popUpTo("register") { inclusive = true }
                        popUpTo(Screen.Login.route) { inclusive = true }
                    }
                },
                onNavigateToLogin = {
                    navController.popBackStack()
                }
            )
        }

        // Main app with bottom navigation
        composable(Screen.Dashboard.route) { MainScaffold(navController, Screen.Dashboard, sessionManager) }
        composable(Screen.Products.route) { MainScaffold(navController, Screen.Products, sessionManager) }
        composable(Screen.Pos.route) { MainScaffold(navController, Screen.Pos, sessionManager) }
        composable(Screen.Transactions.route) { MainScaffold(navController, Screen.Transactions, sessionManager) }
        composable(Screen.More.route) { MainScaffold(navController, Screen.More, sessionManager) }

        // Categories & Brands
        composable(Screen.Categories.route) {
            CategoryScreen(navController = navController)
        }
        composable(Screen.Brands.route) {
            BrandScreen(navController = navController)
        }

        // Product management
        composable(Screen.AddProduct.route) {
            AddEditProductScreen(navController = navController, productId = null)
        }
        composable(
            route = Screen.EditProduct.route,
            arguments = listOf(navArgument("productId") { type = NavType.IntType })
        ) { backStackEntry ->
            val productId = backStackEntry.arguments?.getInt("productId")
            AddEditProductScreen(navController = navController, productId = productId)
        }
        
        composable(
            route = "product_detail/{productId}",
            arguments = listOf(navArgument("productId") { type = NavType.IntType })
        ) { backStackEntry ->
            val productId = backStackEntry.arguments?.getInt("productId") ?: 0
            com.example.phoneshopsm.ui.product.ProductDetailScreen(navController = navController, productId = productId)
        }

        // Customer management
        composable(Screen.Customers.route) {
            CustomerListScreen(navController = navController)
        }
        composable(Screen.AddCustomer.route) {
            AddEditCustomerScreen(navController = navController, customerId = null)
        }
        composable(
            route = Screen.EditCustomer.route,
            arguments = listOf(navArgument("customerId") { type = NavType.IntType })
        ) { backStackEntry ->
            val customerId = backStackEntry.arguments?.getInt("customerId")
            AddEditCustomerScreen(navController = navController, customerId = customerId)
        }

        // Supplier management
        composable(Screen.Suppliers.route) {
            SupplierListScreen(navController = navController)
        }
        composable(Screen.AddSupplier.route) {
            AddEditSupplierScreen(navController = navController, supplierId = null)
        }
        composable(
            route = Screen.EditSupplier.route,
            arguments = listOf(navArgument("supplierId") { type = NavType.IntType })
        ) { backStackEntry ->
            val supplierId = backStackEntry.arguments?.getInt("supplierId")
            AddEditSupplierScreen(navController = navController, supplierId = supplierId)
        }

        // Purchase management
        composable(Screen.Purchases.route) {
            PurchaseListScreen(navController = navController)
        }
        composable(Screen.AddPurchase.route) {
            AddPurchaseScreen(navController = navController)
        }
        composable(
            route = Screen.PurchaseDetail.route,
            arguments = listOf(navArgument("purchaseId") { type = NavType.IntType })
        ) { backStackEntry ->
            val purchaseId = backStackEntry.arguments?.getInt("purchaseId")
            if (purchaseId != null) {
                PurchaseDetailScreen(navController = navController, purchaseId = purchaseId)
            }
        }

        // Sales and POS
        composable(
            route = Screen.Receipt.route,
            arguments = listOf(navArgument("saleId") { type = NavType.IntType })
        ) { backStackEntry ->
            val saleId = backStackEntry.arguments?.getInt("saleId")
            if (saleId != null) {
                TransactionDetailScreen(
                    navController = navController, 
                    saleId = saleId,
                    isReceipt = true
                )
            }
        }
        composable(
            route = Screen.TransactionDetail.route,
            arguments = listOf(navArgument("saleId") { type = NavType.IntType })
        ) { backStackEntry ->
            val saleId = backStackEntry.arguments?.getInt("saleId")
            if (saleId != null) {
                TransactionDetailScreen(
                    navController = navController, 
                    saleId = saleId,
                    isReceipt = false
                )
            }
        }

        // Reports
        composable(Screen.Reports.route) {
            ReportScreen(navController = navController)
        }

        // Settings
        composable(Screen.QrPaymentSettings.route) {
            QrPaymentSettingsScreen(navController = navController)
        }

        // Backup & Restore
        composable("backup_restore") {
            BackupRestoreScreen(navController = navController)
        }
    }
}

/**
 * Main scaffold with bottom navigation bar.
 * Only shown for the 5 main bottom-nav destinations.
 */
@Composable
private fun MainScaffold(
    rootNavController: androidx.navigation.NavController,
    currentScreen: Screen,
    sessionManager: SessionManager? = null
) {
    val bottomNavController = rememberNavController()

    val userRole by sessionManager?.currentUserRoleFlow?.collectAsState(initial = "guest") ?: remember { mutableStateOf("guest") }

    val filteredNavItems = bottomNavItems.filter { item ->
        when (userRole) {
            "guest" -> item.screen == Screen.Pos || item.screen == Screen.Products || item.screen == Screen.More
            else -> true
        }
    }

    Scaffold(
        bottomBar = {
            NavigationBar {
                val navBackStackEntry by bottomNavController.currentBackStackEntryAsState()
                val currentDestination = navBackStackEntry?.destination

                filteredNavItems.forEach { item ->
                    NavigationBarItem(
                        icon = { Icon(item.icon, contentDescription = item.label) },
                        label = { Text(item.label) },
                        selected = currentDestination?.hierarchy?.any {
                            it.route == item.screen.route
                        } == true,
                        onClick = {
                            bottomNavController.navigate(item.screen.route) {
                                popUpTo(bottomNavController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        }
                    )
                }
            }
        }
    ) { paddingValues ->
        NavHost(
            navController = bottomNavController,
            startDestination = currentScreen.route,
            modifier = Modifier.padding(paddingValues)
        ) {
            composable(Screen.Dashboard.route) {
                DashboardScreen(navController = rootNavController)
            }
            composable(Screen.Products.route) {
                ProductListScreen(navController = rootNavController)
            }
            composable(Screen.Pos.route) {
                PosScreen(navController = rootNavController, sessionManager = sessionManager)
            }
            composable(Screen.Transactions.route) {
                TransactionListScreen(navController = rootNavController)
            }
            composable(Screen.More.route) {
                MoreScreen(
                    navController = rootNavController,
                    sessionManager = sessionManager,
                    onLogout = {
                        rootNavController.navigate(Screen.Login.route) {
                            popUpTo(0) { inclusive = true }
                        }
                    }
                )
            }
        }
    }
}
