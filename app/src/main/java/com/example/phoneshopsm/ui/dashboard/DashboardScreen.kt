package com.example.phoneshopsm.ui.dashboard

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.ArrowDropUp
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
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
    val recentSales by viewModel.recentSales.collectAsState()
    
    val formatter = NumberFormat.getCurrencyInstance(Locale.US)

    // Using a light, very slight blue-gray background to match modern web dashboard
    val bgColor = Color(0xFFF0F2F5)

    Scaffold(
        containerColor = bgColor,
        topBar = {
            // Small Top Bar as requested
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.White)
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Dashboard",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF1E293B)
                )
            }
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            
            // 2x2 Grid for Metric Cards
            item {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    // Total Sales Card
                    MetricCard(
                        modifier = Modifier.weight(1f),
                        title = "Total Sales",
                        value = formatter.format(totalSales),
                        footerText = "Day Sales ${formatter.format(totalSales / 7)}" // Dummy data
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("Week ratio 13%", fontSize = 12.sp, color = Color.Gray)
                            Icon(Icons.Filled.ArrowDropUp, contentDescription = null, tint = Color.Red, modifier = Modifier.size(16.dp))
                        }
                    }

                    // Visits Card
                    MetricCard(
                        modifier = Modifier.weight(1f),
                        title = "Visits",
                        value = "6,480",
                        footerText = "Day visits 4,280"
                    ) {
                        // Dummy Area Chart
                        AreaChartMini()
                    }
                }
            }
            
            item {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    // Payments Card
                    MetricCard(
                        modifier = Modifier.weight(1f),
                        title = "Payments",
                        value = "5,320",
                        footerText = "Conversion rate 50%"
                    ) {
                        // Dummy Bar Chart
                        BarChartMini()
                    }

                    // Operation Effect Card
                    MetricCard(
                        modifier = Modifier.weight(1f),
                        title = "Operation Effect",
                        value = "88%",
                        valueCenter = true,
                        footerText = ""
                    ) {
                        // Just empty, value is centered
                    }
                }
            }

            // Sales Trend Chart and Ranking
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    shape = RoundedCornerShape(8.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Store Sales Trend", fontWeight = FontWeight.Bold, color = Color(0xFF1E293B))
                        Spacer(modifier = Modifier.height(16.dp))
                        BarChartLarge()
                    }
                }
            }
            
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    shape = RoundedCornerShape(8.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Sales ranking", fontWeight = FontWeight.Bold, color = Color(0xFF1E293B))
                        Spacer(modifier = Modifier.height(16.dp))
                        
                        // Dummy ranking
                        val shops = listOf("No. 0 Shop", "No. 1 Shop", "No. 2 Shop", "No. 3 Shop", "No. 4 Shop")
                        shops.forEachIndexed { index, shop ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(20.dp)
                                        .clip(CircleShape)
                                        .background(if (index < 3) Color(0xFF3B82F6) else Color(0xFFE2E8F0)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = (index + 1).toString(),
                                        color = if (index < 3) Color.White else Color.Black,
                                        fontSize = 12.sp
                                    )
                                }
                                Spacer(modifier = Modifier.width(16.dp))
                                Text(shop, modifier = Modifier.weight(1f), fontSize = 14.sp)
                                Text("432,641", fontSize = 14.sp)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun MetricCard(
    modifier: Modifier = Modifier,
    title: String,
    value: String,
    footerText: String,
    valueCenter: Boolean = false,
    content: @Composable () -> Unit
) {
    Card(
        modifier = modifier.height(150.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(8.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(title, color = Color.Gray, fontSize = 14.sp)
                Icon(Icons.Filled.Info, contentDescription = null, tint = Color.LightGray, modifier = Modifier.size(16.dp))
            }
            
            Spacer(modifier = Modifier.weight(1f))
            
            if (valueCenter) {
                Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    Text(value, fontSize = 28.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1E293B))
                }
                Spacer(modifier = Modifier.weight(1f))
            } else {
                Text(value, fontSize = 24.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1E293B))
                Spacer(modifier = Modifier.height(8.dp))
                Box(modifier = Modifier.height(40.dp).fillMaxWidth()) {
                    content()
                }
            }
            
            if (footerText.isNotEmpty()) {
                Divider(color = Color(0xFFF1F5F9), modifier = Modifier.padding(vertical = 8.dp))
                Text(footerText, fontSize = 12.sp, color = Color.Gray)
            }
        }
    }
}

@Composable
fun AreaChartMini() {
    Canvas(modifier = Modifier.fillMaxSize()) {
        val path = Path()
        val w = size.width
        val h = size.height
        
        path.moveTo(0f, h)
        path.lineTo(0f, h * 0.8f)
        path.cubicTo(w * 0.2f, h * 0.4f, w * 0.4f, h * 0.9f, w * 0.6f, h * 0.2f)
        path.cubicTo(w * 0.8f, -h * 0.1f, w * 0.9f, h * 0.6f, w, h * 0.8f)
        path.lineTo(w, h)
        path.close()
        
        drawPath(path, color = Color(0xFF00E5FF).copy(alpha = 0.5f))
        
        val path2 = Path()
        path2.moveTo(0f, h)
        path2.lineTo(0f, h * 0.9f)
        path2.cubicTo(w * 0.3f, h * 0.5f, w * 0.5f, h * 0.9f, w * 0.7f, h * 0.5f)
        path2.cubicTo(w * 0.85f, h * 0.2f, w * 0.95f, h * 0.7f, w, h * 0.9f)
        path2.lineTo(w, h)
        path2.close()
        
        drawPath(path2, color = Color(0xFF3B82F6).copy(alpha = 0.8f))
    }
}

@Composable
fun BarChartMini() {
    Canvas(modifier = Modifier.fillMaxSize()) {
        val bars = 7
        val spacing = size.width * 0.05f
        val barWidth = (size.width - spacing * (bars - 1)) / bars
        val heights = listOf(0.4f, 0.8f, 0.6f, 0.9f, 0.5f, 0.3f, 0.7f)
        
        heights.forEachIndexed { i, heightRatio ->
            drawRect(
                color = Color(0xFF3B82F6),
                topLeft = Offset(i * (barWidth + spacing), size.height * (1 - heightRatio)),
                size = androidx.compose.ui.geometry.Size(barWidth, size.height * heightRatio)
            )
        }
    }
}

@Composable
fun BarChartLarge() {
    Canvas(modifier = Modifier.fillMaxWidth().height(200.dp)) {
        val years = 4
        val sections = years * 2
        val groupSpacing = size.width * 0.1f
        val barWidth = (size.width - groupSpacing * (years - 1)) / sections * 0.8f
        val heights1 = listOf(0.6f, 0.2f, 0.3f, 0.25f)
        val heights2 = listOf(0.4f, 0.3f, 0.9f, 0.45f)
        
        for (i in 0 until years) {
            val groupStartX = i * (barWidth * 2 + groupSpacing)
            
            // Bar 1
            drawRect(
                color = Color(0xFF93C5FD),
                topLeft = Offset(groupStartX, size.height * (1 - heights1[i])),
                size = androidx.compose.ui.geometry.Size(barWidth, size.height * heights1[i])
            )
            
            // Bar 2
            drawRect(
                color = Color(0xFF3B82F6),
                topLeft = Offset(groupStartX + barWidth, size.height * (1 - heights2[i])),
                size = androidx.compose.ui.geometry.Size(barWidth, size.height * heights2[i])
            )
        }
    }
}
