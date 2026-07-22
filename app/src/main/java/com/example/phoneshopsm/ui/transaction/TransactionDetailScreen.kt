package com.example.phoneshopsm.ui.transaction

import android.graphics.Bitmap
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Image
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.example.phoneshopsm.data.local.entity.SaleWithDetails
import com.example.phoneshopsm.utils.QrCodeGenerator
import com.example.phoneshopsm.utils.ReceiptExporter
import com.example.phoneshopsm.ui.components.ProductImage
import androidx.compose.ui.draw.clip
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.Canvas
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.PathEffect

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TransactionDetailScreen(
    navController: NavController,
    saleId: Int,
    isReceipt: Boolean = false,
    viewModel: TransactionViewModel = hiltViewModel()
) {
    val saleDetails by viewModel.selectedSale.collectAsState()
    val context = LocalContext.current

    LaunchedEffect(saleId) {
        viewModel.selectSale(saleId)
    }

    val formatter = NumberFormat.getCurrencyInstance(Locale.US)
    val dateFormatter = SimpleDateFormat("dd/MM/yyyy HH:mm:ss", Locale.US)
    val bakongId by viewModel.bakongId.collectAsState()
    val merchantName by viewModel.merchantName.collectAsState()

    // Receipt Colors matching the reference
    val bgCream = Color(0xFFFFF9F0)
    val darkBrown = Color(0xFF2E1A11)
    val goldText = Color(0xFFE5C07B)
    val lightBrownText = Color(0xFFB58E64)
    val brownText = Color(0xFF5A3E2B)
    val changeGreen = Color(0xFF43A047)

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (isReceipt) "Receipt" else "Transaction Detail") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    saleDetails?.let { details ->
                        IconButton(onClick = { ReceiptExporter.printToPdf(context, details, merchantName) }) {
                            Icon(Icons.Filled.PictureAsPdf, contentDescription = "Export PDF")
                        }
                        IconButton(onClick = { ReceiptExporter.saveAsImage(context, details, merchantName) }) {
                            Icon(Icons.Filled.Image, contentDescription = "Save Image")
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary,
                    navigationIconContentColor = MaterialTheme.colorScheme.onPrimary,
                    actionIconContentColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        },
        containerColor = Color.LightGray
    ) { paddingValues ->
        saleDetails?.let { details ->
            Box(modifier = Modifier.fillMaxSize().padding(paddingValues), contentAlignment = Alignment.TopCenter) {
                // The Receipt Paper
                Column(
                    modifier = Modifier
                        .fillMaxWidth(0.95f)
                        .padding(top = 16.dp, bottom = 16.dp)
                        .background(bgCream)
                ) {
                    // HEADER
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(darkBrown)
                            .padding(vertical = 16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = merchantName.ifBlank { "Phone & Laptop Shop" },
                            color = goldText,
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "ហាងលក់ទូរស័ព្ទ • Phnom Penh",
                            color = lightBrownText,
                            fontSize = 14.sp
                        )
                        Text(
                            text = "Tel: 012-333-444 | @PhoneShopKH",
                            color = lightBrownText,
                            fontSize = 12.sp
                        )
                    }

                    // META INFO
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Invoice #:", color = brownText, fontWeight = FontWeight.Bold)
                            Text("INV-${"%06d".format(details.sale.id)}", color = brownText)
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Date:", color = brownText, fontWeight = FontWeight.Bold)
                            Text(dateFormatter.format(Date(details.sale.date)), color = brownText)
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Payment:", color = brownText, fontWeight = FontWeight.Bold)
                            Text(details.sale.paymentMethod, color = brownText)
                        }
                    }

                    // ITEMS TABLE
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp)
                            .background(darkBrown)
                            .padding(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("ផលិតផល / Item", color = goldText, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                            Text("Qty", color = goldText, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center, modifier = Modifier.width(40.dp))
                            Text("Amount", color = goldText, fontWeight = FontWeight.Bold, textAlign = TextAlign.End, modifier = Modifier.width(70.dp))
                        }
                        
                        // Dotted line
                        Canvas(modifier = Modifier.fillMaxWidth().height(16.dp)) {
                            drawLine(
                                color = lightBrownText,
                                start = Offset(0f, size.height / 2),
                                end = Offset(size.width, size.height / 2),
                                strokeWidth = 2f,
                                pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 10f), 0f)
                            )
                        }

                        details.items.forEach { item ->
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = item.product?.name ?: "Unknown",
                                        color = bgCream,
                                        fontSize = 14.sp
                                    )
                                    Text(
                                        text = "@${formatter.format(item.saleItem.unitPrice)} each",
                                        color = lightBrownText,
                                        fontSize = 10.sp
                                    )
                                }
                                Text(
                                    text = "x${item.saleItem.quantity}",
                                    color = bgCream,
                                    fontSize = 14.sp,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.width(40.dp).align(Alignment.CenterVertically)
                                )
                                Text(
                                    text = formatter.format(item.saleItem.total),
                                    color = bgCream,
                                    fontSize = 14.sp,
                                    textAlign = TextAlign.End,
                                    modifier = Modifier.width(70.dp).align(Alignment.CenterVertically)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // TOTALS
                    Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Subtotal:", color = lightBrownText)
                            Text(formatter.format(details.sale.totalAmount), color = lightBrownText)
                        }
                        if (details.sale.discount > 0) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("Discount:", color = lightBrownText)
                                Text("-${formatter.format(details.sale.discount)}", color = lightBrownText)
                            }
                        }
                        
                        Spacer(modifier = Modifier.height(8.dp))
                        
                        // BIG TOTAL
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(darkBrown, shape = MaterialTheme.shapes.small)
                                .padding(8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("TOTAL:", color = goldText, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                            Text(formatter.format(details.sale.netAmount), color = goldText, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                        }
                        
                        Spacer(modifier = Modifier.height(8.dp))
                        
                        // PAID & CHANGE
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Paid (${details.sale.paymentMethod}):", color = lightBrownText)
                            Text(formatter.format(details.sale.netAmount), color = lightBrownText) // Assuming exact paid for now
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Change / ប្រាក់អាប់:", color = changeGreen)
                            Text("$0.00", color = changeGreen) // Assuming exact change for now
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                    
                    Canvas(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp).height(1.dp)) {
                        drawLine(
                            color = brownText,
                            start = Offset(0f, 0f),
                            end = Offset(size.width, 0f),
                            strokeWidth = 2f
                        )
                    }

                    // FOOTER
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "✦ អរគុណ! សូមអញ្ជើញមកម្តងទៀត ✦",
                            color = brownText,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Thank you for choosing ${merchantName.ifBlank { "Phone & Laptop Shop" }}",
                            color = brownText,
                            fontSize = 12.sp
                        )
                        Text(
                            text = "POS v1.0 • Powered by Jetpack Compose",
                            color = brownText,
                            fontSize = 10.sp
                        )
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
