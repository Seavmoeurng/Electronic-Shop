package com.example.phoneshopsm.ui.dashboard

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.example.phoneshopsm.navigation.Screen
import com.example.phoneshopsm.ui.transaction.TransactionItemCard
import java.text.NumberFormat
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    navController: NavController,
    viewModel: DashboardViewModel = hiltViewModel()
) {
    val totalSales by viewModel.totalSalesAmount.collectAsState()
    val totalPurchases by viewModel.totalPurchasesAmount.collectAsState()
    val totalCustomers by viewModel.totalCustomersCount.collectAsState()
    val lowStockCount by viewModel.lowStockCount.collectAsState()
    val recentSales by viewModel.recentSales.collectAsState()
    
    val formatter = NumberFormat.getCurrencyInstance(Locale.US)

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Dashboard") },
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
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Text("Overview", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            }
            
            item {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    StatCard(
                        title = "Total Sales",
                        value = formatter.format(totalSales),
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.weight(1f)
                    )
                    StatCard(
                        title = "Total Purchases",
                        value = formatter.format(totalPurchases),
                        color = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
            
            item {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    StatCard(
                        title = "Total Customers",
                        value = totalCustomers.toString(),
                        color = MaterialTheme.colorScheme.tertiary,
                        modifier = Modifier.weight(1f)
                    )
                    Card(
                        modifier = Modifier.weight(1f),
                        colors = CardDefaults.cardColors(containerColor = if (lowStockCount > 0) MaterialTheme.colorScheme.errorContainer else MaterialTheme.colorScheme.surfaceVariant)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                if (lowStockCount > 0) {
                                    Icon(Icons.Filled.Warning, contentDescription = "Warning", tint = MaterialTheme.colorScheme.error)
                                    Spacer(modifier = Modifier.width(4.dp))
                                }
                                Text("Low Stock", style = MaterialTheme.typography.titleSmall)
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = lowStockCount.toString(),
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.Bold,
                                color = if (lowStockCount > 0) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }

            item {
                Text("Sales vs Purchases (Chart)", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(8.dp))
                BarChart(
                    sales = totalSales,
                    purchases = totalPurchases,
                    salesColor = MaterialTheme.colorScheme.primary,
                    purchasesColor = MaterialTheme.colorScheme.secondary
                )
            }
            
            item {
                Spacer(modifier = Modifier.height(8.dp))
                Text("Recent Transactions", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            }
            
            if (recentSales.isEmpty()) {
                item {
                    Text("No recent sales.", color = MaterialTheme.colorScheme.outline)
                }
            } else {
                items(recentSales) { sale ->
                    TransactionItemCard(
                        item = sale,
                        onClick = {
                            navController.navigate(Screen.TransactionDetail.createRoute(sale.sale.id))
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun StatCard(title: String, value: String, color: Color, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(title, style = MaterialTheme.typography.titleSmall)
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = color
            )
        }
    }
}

@Composable
fun BarChart(sales: Double, purchases: Double, salesColor: Color, purchasesColor: Color) {
    val maxVal = maxOf(sales, purchases, 1.0).toFloat()
    
    Card(modifier = Modifier.fillMaxWidth().height(200.dp)) {
        Box(modifier = Modifier.fillMaxSize().padding(16.dp)) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val canvasWidth = size.width
                val canvasHeight = size.height
                val barWidth = canvasWidth * 0.2f
                val spacing = canvasWidth * 0.2f
                
                val salesHeight = (sales.toFloat() / maxVal) * canvasHeight
                val purchasesHeight = (purchases.toFloat() / maxVal) * canvasHeight
                
                // Draw Sales bar
                drawRect(
                    color = salesColor,
                    topLeft = Offset(spacing, canvasHeight - salesHeight),
                    size = Size(barWidth, salesHeight)
                )
                
                // Draw Purchases bar
                drawRect(
                    color = purchasesColor,
                    topLeft = Offset(spacing * 2 + barWidth, canvasHeight - purchasesHeight),
                    size = Size(barWidth, purchasesHeight)
                )
            }
            
            // Labels
            Row(
                modifier = Modifier.fillMaxSize().align(Alignment.BottomCenter),
                horizontalArrangement = Arrangement.SpaceAround,
                verticalAlignment = Alignment.Bottom
            ) {
                Text("Sales", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
                Text("Purchases", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
            }
        }
    }
}
