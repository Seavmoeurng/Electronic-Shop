package com.example.phoneshopsm.ui.pos

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.example.phoneshopsm.data.local.entity.ProductWithDetails
import com.example.phoneshopsm.navigation.Screen
import java.text.NumberFormat
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PosScreen(
    navController: NavController,
    viewModel: PosViewModel = hiltViewModel()
) {
    val products by viewModel.products.collectAsState()
    val cartItems by viewModel.cartItems.collectAsState()

    var showCartBottomSheet by remember { mutableStateOf(false) }

    val formatter = NumberFormat.getCurrencyInstance(Locale.US)
    val totalAmount = cartItems.sumOf { it.product.product.sellPrice * it.quantity }
    val totalQty = cartItems.sumOf { it.quantity }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("POS") },
                actions = {
                    IconButton(onClick = { showCartBottomSheet = true }) {
                        BadgedBox(
                            badge = {
                                if (totalQty > 0) {
                                    Badge { Text(totalQty.toString()) }
                                }
                            }
                        ) {
                            Icon(Icons.Filled.ShoppingCart, contentDescription = "Cart")
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary,
                    actionIconContentColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                contentPadding = PaddingValues(8.dp),
                modifier = Modifier.weight(1f)
            ) {
                items(products) { product ->
                    PosProductCard(
                        product = product,
                        onClick = { viewModel.addToCart(product) }
                    )
                }
            }

            // Quick bottom bar to open cart
            Surface(
                color = MaterialTheme.colorScheme.primaryContainer,
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { showCartBottomSheet = true }
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Cart ($totalQty items)", style = MaterialTheme.typography.titleMedium)
                    Text(
                        text = formatter.format(totalAmount),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }
    }

    if (showCartBottomSheet) {
        ModalBottomSheet(
            onDismissRequest = { showCartBottomSheet = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ) {
            CartContent(
                cartItems = cartItems,
                viewModel = viewModel,
                onCheckout = {
                    showCartBottomSheet = false
                    viewModel.checkout(note = "POS Checkout") { saleId ->
                        navController.navigate(Screen.Receipt.createRoute(saleId))
                    }
                }
            )
        }
    }
}

@Composable
fun PosProductCard(product: ProductWithDetails, onClick: () -> Unit) {
    val formatter = NumberFormat.getCurrencyInstance(Locale.US)
    val isOutOfStock = product.product.stockQuantity <= 0

    Card(
        modifier = Modifier
            .padding(8.dp)
            .fillMaxWidth()
            .clickable(enabled = !isOutOfStock, onClick = onClick),
        colors = CardDefaults.cardColors(
            containerColor = if (isOutOfStock) MaterialTheme.colorScheme.surfaceVariant else MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(12.dp)
        ) {
            Text(
                text = product.product.name,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                maxLines = 2
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = formatter.format(product.product.sellPrice),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = if (isOutOfStock) "Out of Stock" else "Stock: ${product.product.stockQuantity}",
                style = MaterialTheme.typography.bodySmall,
                color = if (isOutOfStock) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
fun CartContent(
    cartItems: List<PosCartItem>,
    viewModel: PosViewModel,
    onCheckout: () -> Unit
) {
    val formatter = NumberFormat.getCurrencyInstance(Locale.US)
    val totalAmount = cartItems.sumOf { it.product.product.sellPrice * it.quantity }
    val discount by viewModel.discount.collectAsState()
    val netAmount = totalAmount - discount

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .fillMaxHeight(0.9f)
            .padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        Text("Current Sale", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(8.dp))
        
        if (cartItems.isEmpty()) {
            Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.Center) {
                Text("Cart is empty", color = MaterialTheme.colorScheme.outline)
            }
        } else {
            LazyColumn(modifier = Modifier.weight(1f)) {
                items(cartItems) { item ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(item.product.product.name, fontWeight = FontWeight.Bold)
                            Text(formatter.format(item.product.product.sellPrice))
                        }
                        
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(onClick = { viewModel.updateQuantity(item.product.product.id, item.quantity - 1) }) {
                                Icon(Icons.Filled.Remove, contentDescription = "Decrease")
                            }
                            Text(item.quantity.toString(), modifier = Modifier.padding(horizontal = 8.dp))
                            IconButton(onClick = { viewModel.updateQuantity(item.product.product.id, item.quantity + 1) }) {
                                Icon(Icons.Filled.Add, contentDescription = "Increase")
                            }
                        }
                        
                        Text(
                            text = formatter.format(item.product.product.sellPrice * item.quantity),
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.width(80.dp),
                            textAlign = androidx.compose.ui.text.style.TextAlign.End
                        )
                    }
                    HorizontalDivider()
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
        
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("Subtotal", style = MaterialTheme.typography.bodyLarge)
            Text(formatter.format(totalAmount), style = MaterialTheme.typography.bodyLarge)
        }
        
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("Discount", style = MaterialTheme.typography.bodyLarge)
            Text(formatter.format(discount), style = MaterialTheme.typography.bodyLarge)
        }
        
        HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
        
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("Net Total", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            Text(
                formatter.format(netAmount), 
                style = MaterialTheme.typography.titleLarge, 
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
        }
        
        Spacer(modifier = Modifier.height(16.dp))
        
        Button(
            onClick = onCheckout,
            modifier = Modifier.fillMaxWidth().height(56.dp),
            enabled = cartItems.isNotEmpty()
        ) {
            Text("CHECKOUT", style = MaterialTheme.typography.titleMedium)
        }
        Spacer(modifier = Modifier.height(32.dp)) // padding for bottom navigation if any
    }
}
