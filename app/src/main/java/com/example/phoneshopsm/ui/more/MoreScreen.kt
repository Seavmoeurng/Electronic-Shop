package com.example.phoneshopsm.ui.more

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController

import com.example.phoneshopsm.data.local.datastore.SessionManager
import kotlinx.coroutines.launch

/**
 * More screen — provides access to secondary modules.
 * Navigation to each module will be fully wired in later phases.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MoreScreen(
    navController: NavController,
    onLogout: () -> Unit,
    sessionManager: SessionManager? = null,
    viewModel: MoreViewModel = androidx.hilt.navigation.compose.hiltViewModel()
) {
    var showLogoutDialog by remember { mutableStateOf(false) }
    val themeMode by sessionManager?.themeModeFlow?.collectAsState(initial = "System") ?: remember { mutableStateOf("System") }
    val scope = rememberCoroutineScope()

    val menuItems = listOf(
        MoreMenuItem("Categories", Icons.Filled.Category, "categories"),
        MoreMenuItem("Brands", Icons.Filled.Bookmark, "brands"),
        MoreMenuItem("Customers", Icons.Filled.People, "customers"),
        MoreMenuItem("Suppliers", Icons.Filled.LocalShipping, "suppliers"),
        MoreMenuItem("Add Product", Icons.Filled.AddBox, com.example.phoneshopsm.navigation.Screen.AddProduct.route),
        MoreMenuItem("Purchases", Icons.Filled.ShoppingBag, "purchases"),
        MoreMenuItem("Reports", Icons.Filled.BarChart, "reports"),
        MoreMenuItem("Backup & Restore", Icons.Filled.Backup, "backup_restore"),
        MoreMenuItem("KHQR Settings", Icons.Filled.Settings, com.example.phoneshopsm.navigation.Screen.QrPaymentSettings.route),
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("More") },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(menuItems) { item ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { navController.navigate(item.route) }
                ) {
                    Row(
                        modifier = Modifier
                            .padding(16.dp)
                            .fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Icon(
                            imageVector = item.icon,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = item.title,
                            style = MaterialTheme.typography.bodyLarge
                        )
                        Spacer(Modifier.weight(1f))
                        Icon(
                            imageVector = Icons.Filled.ChevronRight,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.outline
                        )
                    }
                }
            }

            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            scope.launch {
                                val nextMode = when(themeMode) {
                                    "Light" -> "Dark"
                                    "Dark" -> "System"
                                    else -> "Light"
                                }
                                sessionManager?.saveThemeMode(nextMode)
                            }
                        }
                ) {
                    Row(
                        modifier = Modifier
                            .padding(16.dp)
                            .fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        val icon = when(themeMode) {
                            "Light" -> Icons.Filled.LightMode
                            "Dark" -> Icons.Filled.DarkMode
                            else -> Icons.Filled.SettingsSuggest
                        }
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "Theme: $themeMode",
                            style = MaterialTheme.typography.bodyLarge
                        )
                        Spacer(Modifier.weight(1f))
                    }
                }
            }

            // Logout item
            item {
                Spacer(Modifier.height(8.dp))
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { showLogoutDialog = true },
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.errorContainer
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .padding(16.dp)
                            .fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ExitToApp,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onErrorContainer
                        )
                        Text(
                            text = "Logout",
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onErrorContainer
                        )
                    }
                }
            }
        }
    }

    // Logout confirmation dialog
    if (showLogoutDialog) {
        AlertDialog(
            onDismissRequest = { showLogoutDialog = false },
            title = { Text("Logout") },
            text = { Text("Are you sure you want to logout?") },
            confirmButton = {
                TextButton(onClick = {
                    showLogoutDialog = false
                    viewModel.logout(onLogoutComplete = onLogout)
                }) {
                    Text("Logout", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showLogoutDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}

private data class MoreMenuItem(
    val title: String,
    val icon: ImageVector,
    val route: String
)
