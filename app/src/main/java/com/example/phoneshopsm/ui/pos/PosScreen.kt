package com.example.phoneshopsm.ui.pos

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.example.phoneshopsm.data.local.entity.ProductWithDetails
import com.example.phoneshopsm.data.local.datastore.SessionManager
import com.example.phoneshopsm.navigation.Screen
import com.example.phoneshopsm.ui.components.GlassBackground
import com.example.phoneshopsm.ui.components.GlassCard
import com.example.phoneshopsm.ui.components.ProductImage
import kotlinx.coroutines.launch
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import coil.compose.AsyncImage
import com.example.phoneshopsm.utils.QrCodeGenerator
import java.text.NumberFormat
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PosScreen(
    navController: NavController,
    viewModel: PosViewModel = hiltViewModel(),
    sessionManager: SessionManager? = null
) {
    val products by viewModel.filteredProducts.collectAsState()
    val categories by viewModel.categories.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()
    val selectedCategoryId by viewModel.selectedCategoryId.collectAsState()
    val cartItems by viewModel.cartItems.collectAsState()
    val themeMode by sessionManager?.themeModeFlow?.collectAsState(initial = "System") ?: remember { mutableStateOf("System") }
    val scope = rememberCoroutineScope()

    val discount by viewModel.discount.collectAsState()
    val totalAmount = cartItems.sumOf { it.product.product.sellPrice * it.quantity }
    val totalQty = cartItems.sumOf { it.quantity }
    val netAmount = totalAmount - discount

    var showCartBottomSheet by remember { mutableStateOf(false) }
    var showPaymentDialog by remember { mutableStateOf(false) }
    var detailProduct by remember { mutableStateOf<ProductWithDetails?>(null) }
    
    val qrImageUri by viewModel.qrImageUri.collectAsState()
    val bakongId by viewModel.bakongId.collectAsState()
    val merchantName by viewModel.merchantName.collectAsState()

    val formatter = NumberFormat.getCurrencyInstance(Locale.US)

    androidx.activity.compose.BackHandler(enabled = detailProduct != null) {
        detailProduct = null
    }

    if (detailProduct != null) {
        PosProductDetailView(
            product = detailProduct!!,
            quantity = cartItems.find { it.product.product.id == detailProduct!!.product.id }?.quantity ?: 0,
            onUpdateQuantity = { qty -> viewModel.updateQuantity(detailProduct!!, qty) },
            onBack = { detailProduct = null }
        )
        return
    }

    GlassBackground {
        Scaffold(
            containerColor = Color.Transparent,
            topBar = {
                Column(modifier = Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.primary)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            "POS",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                        IconButton(
                            onClick = { showCartBottomSheet = true },
                            modifier = Modifier.size(36.dp)
                        ) {
                            BadgedBox(
                                badge = {
                                    if (totalQty > 0) {
                                        Badge { Text(totalQty.toString()) }
                                    }
                                }
                            ) {
                                Icon(
                                    Icons.Filled.ShoppingCart,
                                    contentDescription = "Cart",
                                    tint = MaterialTheme.colorScheme.onPrimary
                                )
                            }
                        }
                    }
                    
                    // Search Bar
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { viewModel.updateSearchQuery(it) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 4.dp),
                        placeholder = { Text("Search products...", color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.7f)) },
                        leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search", tint = MaterialTheme.colorScheme.onPrimary) },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = MaterialTheme.colorScheme.onPrimary,
                            unfocusedBorderColor = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.5f),
                            focusedTextColor = MaterialTheme.colorScheme.onPrimary,
                            unfocusedTextColor = MaterialTheme.colorScheme.onPrimary
                        ),
                        singleLine = true,
                        shape = RoundedCornerShape(24.dp)
                    )
                    
                    // Category Filters
                    androidx.compose.foundation.lazy.LazyRow(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        item {
                            FilterChip(
                                selected = selectedCategoryId == null,
                                onClick = { viewModel.setCategoryId(null) },
                                label = { Text("All") },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.onPrimary,
                                    selectedLabelColor = MaterialTheme.colorScheme.primary,
                                    labelColor = MaterialTheme.colorScheme.onPrimary
                                )
                            )
                        }
                        items(categories) { category ->
                            FilterChip(
                                selected = selectedCategoryId == category.id,
                                onClick = { viewModel.setCategoryId(category.id) },
                                label = { Text(category.name) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.onPrimary,
                                    selectedLabelColor = MaterialTheme.colorScheme.primary,
                                    labelColor = MaterialTheme.colorScheme.onPrimary
                                )
                            )
                        }
                    }
                }
            }
        ) { paddingValues ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
            ) {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    contentPadding = PaddingValues(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    items(products) { product ->
                        val cartItem = cartItems.find { it.product.product.id == product.product.id }
                        PosProductCard(
                            product = product,
                            quantity = cartItem?.quantity ?: 0,
                            onUpdateQuantity = { qty ->
                                viewModel.updateQuantity(product, qty)
                            },
                            onClick = {
                                navController.navigate("product_detail/${product.product.id}")
                            }
                        )
                    }
                }

                // Quick bottom bar to open cart
                if (totalQty > 0) {
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { showCartBottomSheet = true },
                        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(24.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text("Total Quantity", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f))
                                Text("$totalQty items", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, fontWeight = FontWeight.Bold)
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text("Total Amount", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f))
                                Text(
                                    text = formatter.format(totalAmount),
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color(0xFF00E5FF)
                                )
                            }
                        }
                    }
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
                    showPaymentDialog = true
                }
            )
        }
    }

    if (showPaymentDialog) {
        PaymentDialog(
            netAmount = netAmount,
            bakongId = bakongId,
            merchantName = merchantName,
            qrImageUri = qrImageUri,
            onDismiss = { showPaymentDialog = false },
            onConfirm = { method ->
                showPaymentDialog = false
                viewModel.setPaymentMethod(method)
                viewModel.checkout(note = "POS Checkout") { saleId ->
                    navController.navigate(Screen.Receipt.createRoute(saleId))
                }
            }
        )
    }
}

@Composable
fun PosProductCard(
    product: ProductWithDetails,
    quantity: Int,
    onUpdateQuantity: (Int) -> Unit,
    onClick: () -> Unit = {}
) {
    val formatter = NumberFormat.getCurrencyInstance(Locale.US)
    val isOutOfStock = product.product.stockQuantity <= 0

    GlassCard(
        modifier = Modifier.fillMaxWidth()
    ) {
        Column {
            Box(
                modifier = Modifier.clickable { onClick() }
            ) {
                ProductImage(
                    imageUri = product.product.imageUri,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(100.dp)
                        .clip(RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp))
                )
                if (isOutOfStock) {
                    Surface(
                        color = Color.Black.copy(alpha = 0.6f),
                        modifier = Modifier.matchParentSize()
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text("OUT OF STOCK", color = Color.White, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
            
            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = product.product.name,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1
                )
                Text(
                    text = formatter.format(product.product.sellPrice),
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color(0xFF00E5FF),
                    fontWeight = FontWeight.Bold
                )
                
                Spacer(modifier = Modifier.height(4.dp))

                // Quantity Controls
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = { if (quantity > 0) onUpdateQuantity(quantity - 1) },
                        modifier = Modifier.size(32.dp)
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.1f),
                            modifier = Modifier.size(28.dp)
                        ) {
                            Icon(Icons.Filled.Remove, contentDescription = "Minus", tint = MaterialTheme.colorScheme.onSurface, modifier = Modifier.size(16.dp))
                        }
                    }

                    Text(
                        text = quantity.toString(),
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.ExtraBold,
                        modifier = Modifier.padding(horizontal = 8.dp)
                    )

                    IconButton(
                        onClick = { if (quantity < product.product.stockQuantity) onUpdateQuantity(quantity + 1) },
                        modifier = Modifier.size(32.dp)
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = Color(0xFF00E5FF).copy(alpha = 0.2f),
                            modifier = Modifier.size(28.dp)
                        ) {
                            Icon(Icons.Filled.Add, contentDescription = "Plus", tint = Color(0xFF00E5FF), modifier = Modifier.size(16.dp))
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun CartContent(
    cartItems: List<com.example.phoneshopsm.ui.pos.PosCartItem>,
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
                            IconButton(onClick = { viewModel.updateQuantity(item.product, item.quantity - 1) }) {
                                Icon(Icons.Filled.Remove, contentDescription = "Decrease")
                            }
                            Text(item.quantity.toString(), modifier = Modifier.padding(horizontal = 8.dp))
                            IconButton(onClick = { viewModel.updateQuantity(item.product, item.quantity + 1) }) {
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

@OptIn(ExperimentalMaterial3Api::class, androidx.compose.foundation.ExperimentalFoundationApi::class)
@Composable
fun PosProductDetailView(
    product: ProductWithDetails,
    quantity: Int,
    onUpdateQuantity: (Int) -> Unit,
    onBack: () -> Unit
) {
    val formatter = NumberFormat.getCurrencyInstance(Locale.US)
    val isOutOfStock = product.product.stockQuantity <= 0
    val pagerState = rememberPagerState(pageCount = { 3 })

    GlassBackground {
        Scaffold(
            containerColor = Color.Transparent,
            topBar = {
                TopAppBar(
                    title = { Text(product.product.name, fontWeight = FontWeight.Bold) },
                    navigationIcon = {
                        IconButton(onClick = onBack) {
                            Icon(Icons.Filled.ArrowBack, contentDescription = "Back")
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        titleContentColor = MaterialTheme.colorScheme.onPrimary,
                        navigationIconContentColor = MaterialTheme.colorScheme.onPrimary
                    )
                )
            }
        ) { paddingValues ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
            ) {
                // Scrollable Content Area
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .verticalScroll(rememberScrollState())
                ) {
                    // Large Image Carousel
                    Box(modifier = Modifier.fillMaxWidth().height(300.dp)) {
                        HorizontalPager(
                            state = pagerState,
                            modifier = Modifier.fillMaxSize()
                        ) { page ->
                            val imageUrl = when(page) {
                                0 -> product.product.imageUri
                                1 -> "https://images.unsplash.com/photo-1511707171634-5f897ff02aa9?q=80&w=600&auto=format&fit=crop"
                                else -> "https://images.unsplash.com/photo-1496181133206-80ce9b88a853?q=80&w=600&auto=format&fit=crop"
                            }
                            ProductImage(
                                imageUri = imageUrl,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                        
                        // Pager Indicators
                        Row(
                            Modifier
                                .wrapContentHeight()
                                .fillMaxWidth()
                                .align(Alignment.BottomCenter)
                                .padding(bottom = 8.dp),
                            horizontalArrangement = Arrangement.Center
                        ) {
                            repeat(pagerState.pageCount) { iteration ->
                                val color = if (pagerState.currentPage == iteration) MaterialTheme.colorScheme.primary else Color.White.copy(alpha = 0.5f)
                                Box(
                                    modifier = Modifier
                                        .padding(4.dp)
                                        .clip(CircleShape)
                                        .background(color)
                                        .size(8.dp)
                                )
                            }
                        }
                    if (isOutOfStock) {
                        Surface(
                            color = Color.Black.copy(alpha = 0.6f),
                            modifier = Modifier.matchParentSize()
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text("OUT OF STOCK", color = Color.White, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }

                // Details
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Text(
                        text = formatter.format(product.product.sellPrice),
                        style = MaterialTheme.typography.headlineMedium,
                        color = Color(0xFF00E5FF),
                        fontWeight = FontWeight.ExtraBold
                    )
                    
                    val specs = getRealSpecs(product.product.name)

                    Text(
                        text = specs.desc,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f)
                    )

                    SpecCard(title = "BASIC INFO") {
                        DetailRow("Category", product.category?.name ?: "N/A")
                        DetailRow("Brand", product.brand?.name ?: "N/A")
                        DetailRow("Barcode", product.product.barcode ?: "N/A")
                        DetailRow("Stock Available", product.product.stockQuantity.toString())
                    }
                    
                    SpecCard(title = "DISPLAY") {
                        DetailRow("Type", specs.displayType)
                        DetailRow("Size", specs.displaySize)
                        DetailRow("Resolution", specs.displayRes)
                    }

                    SpecCard(title = "PLATFORM") {
                        DetailRow("OS", specs.os)
                        DetailRow("Chipset", specs.chipset)
                        DetailRow("GPU", specs.gpu)
                    }

                    SpecCard(title = "MEMORY") {
                        DetailRow("Internal", specs.internalMemory)
                        DetailRow("Card slot", specs.cardSlot)
                    }

                    SpecCard(title = "BATTERY") {
                        DetailRow("Type", specs.batteryType)
                        DetailRow("Charging", specs.batteryCharge)
                    }
                }
            }

                // Bottom Quantity Controls
                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = { if (quantity > 0) onUpdateQuantity(quantity - 1) },
                            modifier = Modifier.size(56.dp)
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.1f),
                                modifier = Modifier.size(48.dp)
                            ) {
                                Icon(Icons.Filled.Remove, contentDescription = "Minus", tint = MaterialTheme.colorScheme.onSurface, modifier = Modifier.size(24.dp))
                            }
                        }

                        Text(
                            text = quantity.toString(),
                            style = MaterialTheme.typography.displaySmall,
                            color = MaterialTheme.colorScheme.onSurface,
                            fontWeight = FontWeight.ExtraBold,
                            modifier = Modifier.padding(horizontal = 32.dp)
                        )

                        IconButton(
                            onClick = { if (quantity < product.product.stockQuantity) onUpdateQuantity(quantity + 1) },
                            modifier = Modifier.size(56.dp)
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = Color(0xFF00E5FF).copy(alpha = 0.2f),
                                modifier = Modifier.size(48.dp)
                            ) {
                                Icon(Icons.Filled.Add, contentDescription = "Plus", tint = Color(0xFF00E5FF), modifier = Modifier.size(24.dp))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SpecCard(title: String, content: @Composable () -> Unit) {
    Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )
        GlassCard(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                content()
            }
        }
    }
}

@Composable
private fun DetailRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(), 
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Top
    ) {
        Text(
            text = label, 
            style = MaterialTheme.typography.bodyMedium, 
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
            modifier = Modifier.weight(0.4f)
        )
        Text(
            text = value, 
            style = MaterialTheme.typography.bodyMedium, 
            fontWeight = FontWeight.Medium, 
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(0.6f),
            textAlign = androidx.compose.ui.text.style.TextAlign.End
        )
    }
}

data class ProductSpecs(
    val desc: String,
    val displayType: String,
    val displaySize: String,
    val displayRes: String,
    val os: String,
    val chipset: String,
    val gpu: String,
    val internalMemory: String,
    val cardSlot: String,
    val batteryType: String,
    val batteryCharge: String
)

fun getRealSpecs(name: String): ProductSpecs {
    val lowName = name.lowercase()
    return when {
        lowName.contains("iphone 15 pro") -> ProductSpecs(
            "Forged in titanium and featuring the groundbreaking A17 Pro chip.",
            "LTPO Super Retina XDR OLED, 120Hz", "6.1 inches", "1179 x 2556 pixels",
            "iOS 17", "Apple A17 Pro (3 nm)", "Apple GPU (6-core)",
            "128GB/256GB/512GB/1TB 8GB RAM", "No",
            "Li-Ion 3274 mAh, non-removable", "Wired, 50% in 30 min"
        )
        lowName.contains("iphone 15") -> ProductSpecs(
            "The standard model gets the Dynamic Island and a 48MP main camera.",
            "Super Retina XDR OLED", "6.1 inches", "1179 x 2556 pixels",
            "iOS 17", "Apple A16 Bionic (4 nm)", "Apple GPU (5-core)",
            "128GB/256GB/512GB 6GB RAM", "No",
            "Li-Ion 3349 mAh, non-removable", "Wired, 50% in 30 min"
        )
        lowName.contains("galaxy s24 ultra") -> ProductSpecs(
            "Samsung's titanium-clad flagship with a flat display and Galaxy AI.",
            "Dynamic LTPO AMOLED 2X, 120Hz", "6.8 inches", "1440 x 3120 pixels",
            "Android 14, One UI 6.1", "Snapdragon 8 Gen 3 (4 nm)", "Adreno 750",
            "256GB/512GB/1TB 12GB RAM", "No",
            "Li-Ion 5000 mAh, non-removable", "45W wired, 65% in 30 min"
        )
        lowName.contains("galaxy s24") -> ProductSpecs(
            "Compact flagship featuring Galaxy AI and upgraded battery.",
            "Dynamic LTPO AMOLED 2X, 120Hz", "6.2 inches", "1080 x 2340 pixels",
            "Android 14, One UI 6.1", "Exynos 2400 (4 nm)", "Xclipse 940",
            "128GB/256GB/512GB 8GB RAM", "No",
            "Li-Ion 4000 mAh, non-removable", "25W wired, 50% in 30 min"
        )
        lowName.contains("macbook pro m3") -> ProductSpecs(
            "Mind-blowing performance. Boundary-breaking battery life.",
            "Liquid Retina XDR, 120Hz", "14.2 inches", "3024 x 1964 pixels",
            "macOS Sonoma", "Apple M3 (8-core CPU)", "Apple GPU (10-core)",
            "512GB/1TB SSD, 8GB/16GB/24GB Unified", "SDXC card slot",
            "70Wh Li-Po", "96W USB-C"
        )
        lowName.contains("macbook air m2") -> ProductSpecs(
            "Don't take it lightly. Supercharged by M2.",
            "Liquid Retina IPS LCD", "13.6 inches", "2560 x 1664 pixels",
            "macOS Sonoma", "Apple M2 (8-core CPU)", "Apple GPU (8-core/10-core)",
            "256GB/512GB SSD, 8GB/16GB/24GB Unified", "No",
            "52.6Wh Li-Po", "30W/35W/67W USB-C"
        )
        lowName.contains("dell xps 13") -> ProductSpecs(
            "A beautifully designed thin and light laptop.",
            "OLED/IPS touch options", "13.4 inches", "1920x1200 or 3840x2400",
            "Windows 11", "Intel Core i7 13th Gen", "Intel Iris Xe",
            "16GB/32GB LPDDR5, 512GB/1TB SSD", "No",
            "51Wh", "45W AC adapter"
        )
        lowName.contains("dell xps 15") -> ProductSpecs(
            "Creator-focused powerhouse with a stunning display.",
            "OLED touch", "15.6 inches", "3456 x 2160 pixels",
            "Windows 11", "Intel Core i7/i9 13th Gen", "NVIDIA RTX 4050/4060",
            "16GB/32GB/64GB DDR5, 1TB/2TB SSD", "SD card slot",
            "86Wh", "130W Type-C adapter"
        )
        lowName.contains("ipad pro m2") -> ProductSpecs(
            "The ultimate iPad experience with the M2 chip.",
            "Liquid Retina XDR mini-LED LCD, 120Hz", "12.9 inches", "2048 x 2732 pixels",
            "iPadOS 17", "Apple M2 (8-core CPU)", "Apple GPU (10-core)",
            "128GB/256GB/512GB 8GB RAM, 1TB/2TB 16GB RAM", "No",
            "Li-Po 10758 mAh", "Wired, 18W"
        )
        lowName.contains("galaxy tab s9") -> ProductSpecs(
            "Premium Android tablet with an AMOLED display.",
            "Dynamic AMOLED 2X, 120Hz", "11.0 inches", "1600 x 2560 pixels",
            "Android 13, One UI 5.1", "Snapdragon 8 Gen 2", "Adreno 740",
            "128GB 8GB RAM, 256GB 12GB RAM", "microSDXC",
            "Li-Po 8400 mAh", "45W wired"
        )
        else -> ProductSpecs(
            "A premium device offering top-tier performance.",
            "Standard Display", "Standard Size", "1080p",
            "Latest OS", "Octa-core processor", "Standard GPU",
            "256GB Storage, 8GB RAM", "No",
            "Standard Battery", "Fast charging"
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PaymentDialog(
    netAmount: Double,
    bakongId: String,
    merchantName: String,
    qrImageUri: String,
    onDismiss: () -> Unit,
    onConfirm: (method: String) -> Unit
) {
    var selectedMethod by remember { mutableStateOf("Cash") }
    var amountReceivedText by remember { mutableStateOf("") }
    val amountReceived = amountReceivedText.toDoubleOrNull() ?: 0.0
    val change = amountReceived - netAmount
    val formatter = NumberFormat.getCurrencyInstance(Locale.US)
    
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Make Payment", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(16.dp), modifier = Modifier.fillMaxWidth()) {
                TabRow(selectedTabIndex = if (selectedMethod == "Cash") 0 else 1) {
                    Tab(selected = selectedMethod == "Cash", onClick = { selectedMethod = "Cash" }) {
                        Text("Cash", modifier = Modifier.padding(16.dp))
                    }
                    Tab(selected = selectedMethod == "Bakong QR", onClick = { selectedMethod = "Bakong QR" }) {
                        Text("Bakong QR", modifier = Modifier.padding(16.dp))
                    }
                }
                
                Text(
                    text = "Total: ${formatter.format(netAmount)}",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                
                if (selectedMethod == "Cash") {
                    OutlinedTextField(
                        value = amountReceivedText,
                        onValueChange = { amountReceivedText = it },
                        label = { Text("Amount Received") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth()
                    )
                    
                    if (amountReceived > 0) {
                        Text(
                            text = "Change: ${formatter.format(change)}",
                            style = MaterialTheme.typography.titleMedium,
                            color = if (change >= 0) Color(0xFF00C853) else Color.Red
                        )
                    }
                } else {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                        if (qrImageUri.isNotBlank()) {
                            AsyncImage(
                                model = qrImageUri,
                                contentDescription = "KHQR Code",
                                modifier = Modifier.size(200.dp),
                                contentScale = ContentScale.Fit
                            )
                        } else {
                            val payload = QrCodeGenerator.buildKhqrPayload(
                                bakongId = bakongId.ifEmpty { "you@bakong" },
                                merchantName = merchantName.ifEmpty { "My Shop" },
                                amount = netAmount
                            )
                            val qrBitmap = remember(payload) { QrCodeGenerator.generateQrCode(payload, 300) }
                            
                            if (qrBitmap != null) {
                                androidx.compose.foundation.Image(
                                    bitmap = qrBitmap.asImageBitmap(),
                                    contentDescription = "KHQR Code",
                                    modifier = Modifier.size(200.dp)
                                )
                            } else {
                                Icon(Icons.Filled.QrCodeScanner, contentDescription = "QR", modifier = Modifier.size(150.dp))
                            }
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("Scan to pay with KHQR", textAlign = TextAlign.Center, style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        },
        confirmButton = {
            val isEnabled = if (selectedMethod == "Cash") change >= 0 else true
            Button(
                onClick = { onConfirm(selectedMethod) },
                enabled = isEnabled
            ) {
                Text("Confirm & Checkout")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}
