package com.example.phoneshopsm.ui.purchase

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.example.phoneshopsm.data.local.entity.ProductWithDetails
import java.text.NumberFormat
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddPurchaseScreen(
    navController: NavController,
    viewModel: PurchaseViewModel = hiltViewModel()
) {
    val suppliers by viewModel.suppliers.collectAsState()
    val allProducts by viewModel.products.collectAsState()
    
    var selectedSupplierId by remember { mutableStateOf<Int?>(null) }
    var supplierExpanded by remember { mutableStateOf(false) }
    
    var note by remember { mutableStateOf("") }

    // Cart state
    var cartItems by remember { mutableStateOf(listOf<CartItem>()) }
    var showProductPicker by remember { mutableStateOf(false) }

    val formatter = NumberFormat.getCurrencyInstance(Locale.US)
    val totalAmount = cartItems.sumOf { it.costPrice * it.quantity }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("New Purchase") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    TextButton(
                        onClick = {
                            if (selectedSupplierId != null && cartItems.isNotEmpty()) {
                                viewModel.submitPurchase(selectedSupplierId!!, cartItems, note)
                                navController.popBackStack()
                            }
                        },
                        enabled = selectedSupplierId != null && cartItems.isNotEmpty()
                    ) {
                        Text("SAVE", color = if (selectedSupplierId != null && cartItems.isNotEmpty()) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.5f))
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary,
                    actionIconContentColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { showProductPicker = true }) {
                Icon(Icons.Filled.Add, contentDescription = "Add Item")
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            // Header: Supplier & Note
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Supplier Dropdown
                    ExposedDropdownMenuBox(
                        expanded = supplierExpanded,
                        onExpandedChange = { supplierExpanded = !supplierExpanded }
                    ) {
                        OutlinedTextField(
                            value = suppliers.find { it.id == selectedSupplierId }?.name ?: "",
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Supplier *") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = supplierExpanded) },
                            modifier = Modifier.fillMaxWidth().menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable, true)
                        )
                        ExposedDropdownMenu(
                            expanded = supplierExpanded,
                            onDismissRequest = { supplierExpanded = false }
                        ) {
                            suppliers.forEach { s ->
                                DropdownMenuItem(
                                    text = { Text(s.name) },
                                    onClick = {
                                        selectedSupplierId = s.id
                                        supplierExpanded = false
                                    }
                                )
                            }
                        }
                    }

                    OutlinedTextField(
                        value = note,
                        onValueChange = { note = it },
                        label = { Text("Note") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                }
            }

            // Cart Items
            Text(
                text = "Items (${cartItems.size})",
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
            )

            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(cartItems) { item ->
                    CartItemRow(
                        item = item,
                        onUpdate = { updatedItem ->
                            cartItems = cartItems.map { if (it.product.product.id == updatedItem.product.product.id) updatedItem else it }
                        },
                        onRemove = {
                            cartItems = cartItems.filter { it.product.product.id != item.product.product.id }
                        }
                    )
                }
            }

            // Total Bar
            Surface(
                color = MaterialTheme.colorScheme.primaryContainer,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Total Amount:", style = MaterialTheme.typography.titleMedium)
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

    if (showProductPicker) {
        ProductPickerDialog(
            products = allProducts,
            onDismiss = { showProductPicker = false },
            onProductSelected = { product ->
                // Add to cart or update quantity if already exists
                val existing = cartItems.find { it.product.product.id == product.product.id }
                if (existing != null) {
                    cartItems = cartItems.map { 
                        if (it.product.product.id == product.product.id) it.copy(quantity = it.quantity + 1) else it 
                    }
                } else {
                    cartItems = cartItems + CartItem(product, 1, product.product.costPrice)
                }
                showProductPicker = false
            }
        )
    }
}

@Composable
fun CartItemRow(
    item: CartItem,
    onUpdate: (CartItem) -> Unit,
    onRemove: () -> Unit
) {
    var quantityStr by remember { mutableStateOf(item.quantity.toString()) }
    var costStr by remember { mutableStateOf(item.costPrice.toString()) }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = item.product.product.name,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f)
                )
                IconButton(onClick = onRemove, modifier = Modifier.size(24.dp)) {
                    Icon(Icons.Filled.Delete, contentDescription = "Remove", tint = MaterialTheme.colorScheme.error)
                }
            }
            
            Spacer(modifier = Modifier.height(8.dp))
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = quantityStr,
                    onValueChange = { 
                        quantityStr = it
                        val q = it.toIntOrNull() ?: 1
                        onUpdate(item.copy(quantity = q))
                    },
                    label = { Text("Qty") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(1f)
                )
                
                Text("x", modifier = Modifier.padding(horizontal = 4.dp))
                
                OutlinedTextField(
                    value = costStr,
                    onValueChange = { 
                        costStr = it
                        val c = it.toDoubleOrNull() ?: 0.0
                        onUpdate(item.copy(costPrice = c))
                    },
                    label = { Text("Unit Cost") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProductPickerDialog(
    products: List<ProductWithDetails>,
    onDismiss: () -> Unit,
    onProductSelected: (ProductWithDetails) -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    val filteredProducts = products.filter { 
        it.product.name.contains(searchQuery, ignoreCase = true) || 
        it.product.barcode.contains(searchQuery, ignoreCase = true)
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("Search product...") },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
        },
        text = {
            LazyColumn {
                items(filteredProducts) { p ->
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onProductSelected(p) }
                            .padding(vertical = 12.dp, horizontal = 8.dp)
                    ) {
                        Text(p.product.name, fontWeight = FontWeight.Bold)
                        Text("Stock: ${p.product.stockQuantity} | Cost: $${p.product.costPrice}", style = MaterialTheme.typography.bodySmall)
                    }
                    HorizontalDivider()
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Close")
            }
        }
    )
}
