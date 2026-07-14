package com.example.phoneshopsm.ui.transaction

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Print
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.example.phoneshopsm.navigation.Screen
import com.example.phoneshopsm.utils.QrCodeGenerator
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TransactionDetailScreen(
    navController: NavController,
    saleId: Int,
    isReceipt: Boolean = false,
    viewModel: TransactionViewModel = hiltViewModel()
) {
    val selectedSale by viewModel.selectedSale.collectAsState()

    LaunchedEffect(saleId) {
        viewModel.selectSale(saleId)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (isReceipt) "Receipt" else "Transaction Detail") },
                navigationIcon = {
                    IconButton(onClick = { 
                        if (isReceipt) {
                            // If coming from POS checkout, go back to POS
                            navController.navigate(Screen.Pos.route) {
                                popUpTo(Screen.Pos.route) { inclusive = true }
                            }
                        } else {
                            navController.popBackStack()
                        }
                    }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = { /* TODO: Print */ }) {
                        Icon(Icons.Filled.Print, contentDescription = "Print")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary,
                    navigationIconContentColor = MaterialTheme.colorScheme.onPrimary,
                    actionIconContentColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        }
    ) { paddingValues ->
        selectedSale?.let { details ->
            val formatter = NumberFormat.getCurrencyInstance(Locale.US)
            val dateFormatter = SimpleDateFormat("MMM dd, yyyy HH:mm", Locale.US)
            
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
            ) {
                // Header Info
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "Phone & Laptop Shop",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "INV-${String.format("%06d", details.sale.id)}",
                            style = MaterialTheme.typography.titleMedium
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("Date: ${dateFormatter.format(Date(details.sale.date))}")
                        Text("Customer: ${details.customer?.name ?: "Walk-in Customer"}")
                        Text("Payment: ${details.sale.paymentMethod}")
                        if (details.sale.note.isNotBlank()) {
                            Text("Note: ${details.sale.note}")
                        }

                        if (details.sale.paymentMethod == "KHQR") {
                            val bakongId by viewModel.bakongId.collectAsState()
                            val merchantName by viewModel.merchantName.collectAsState()
                            
                            val payload = QrCodeGenerator.buildKhqrPayload(
                                bakongId = bakongId,
                                merchantName = merchantName,
                                amount = details.sale.netAmount
                            )
                            val qrBitmap = remember(payload) { QrCodeGenerator.generateQrCode(payload, 300) }
                            
                            if (qrBitmap != null) {
                                Spacer(modifier = Modifier.height(16.dp))
                                androidx.compose.foundation.Image(
                                    bitmap = qrBitmap.asImageBitmap(),
                                    contentDescription = "KHQR Code",
                                    modifier = Modifier.size(150.dp)
                                )
                                Text(
                                    text = "Scan to pay with KHQR",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
                
                Text(
                    text = "Items",
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                )

                LazyColumn(
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(details.items) { item ->
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = item.product?.name ?: "Unknown Product",
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "${item.saleItem.quantity} x ${formatter.format(item.saleItem.unitPrice)}",
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                            Text(
                                text = formatter.format(item.saleItem.total),
                                fontWeight = FontWeight.Bold
                            )
                        }
                        HorizontalDivider()
                    }
                    
                    item {
                        Spacer(modifier = Modifier.height(16.dp))
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Subtotal", style = MaterialTheme.typography.bodyLarge)
                            Text(formatter.format(details.sale.totalAmount), style = MaterialTheme.typography.bodyLarge)
                        }
                        
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Discount", style = MaterialTheme.typography.bodyLarge)
                            Text(formatter.format(details.sale.discount), style = MaterialTheme.typography.bodyLarge)
                        }
                        
                        HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
                        
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Net Total", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                            Text(
                                formatter.format(details.sale.netAmount), 
                                style = MaterialTheme.typography.titleLarge, 
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        Spacer(modifier = Modifier.height(32.dp))
                    }
                }
            }
        } ?: run {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        }
    }
}
