package com.example.phoneshopsm.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.ui.graphics.vector.ImageVector

/**
 * Bottom navigation bar items.
 */
data class BottomNavItem(
    val screen: Screen,
    val label: String,
    val icon: ImageVector
)

val bottomNavItems = listOf(
    BottomNavItem(Screen.Dashboard, "Home", Icons.Filled.Dashboard),
    BottomNavItem(Screen.Products, "Products", Icons.Filled.GridView),
    BottomNavItem(Screen.Pos, "Sell", Icons.Filled.ShoppingCart),
    BottomNavItem(Screen.Transactions, "History", Icons.Filled.History),
    BottomNavItem(Screen.More, "More", Icons.Filled.MoreHoriz),
)
