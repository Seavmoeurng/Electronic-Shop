package com.example.phoneshopsm.ui.pos

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.phoneshopsm.data.local.entity.Customer
import com.example.phoneshopsm.data.local.entity.ProductWithDetails
import com.example.phoneshopsm.data.local.entity.Sale
import com.example.phoneshopsm.data.local.entity.SaleItem
import com.example.phoneshopsm.data.repository.CustomerRepository
import com.example.phoneshopsm.data.repository.ProductRepository
import com.example.phoneshopsm.data.repository.SaleRepository
import com.example.phoneshopsm.data.remote.TelegramService
import com.example.phoneshopsm.data.local.datastore.SettingsManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

import com.example.phoneshopsm.data.local.entity.Category
import com.example.phoneshopsm.data.repository.CategoryRepository
import kotlinx.coroutines.flow.combine

@HiltViewModel
class PosViewModel @Inject constructor(
    private val productRepository: ProductRepository,
    private val customerRepository: CustomerRepository,
    private val saleRepository: SaleRepository,
    private val categoryRepository: CategoryRepository,
    private val telegramService: TelegramService,
    private val settingsManager: SettingsManager
) : ViewModel() {

    private val _products = productRepository.getAllProductsWithDetails()
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    val categories: StateFlow<List<Category>> = categoryRepository.getAllCategories()
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedCategoryId = MutableStateFlow<Int?>(null)
    val selectedCategoryId: StateFlow<Int?> = _selectedCategoryId.asStateFlow()

    val filteredProducts = combine(_products, _searchQuery, _selectedCategoryId) { products, query, catId ->
        products.filter {
            val matchesCategory = if (catId != null) it.product.categoryId == catId else true
            val matchesSearch = if (query.isNotBlank()) {
                it.product.name.contains(query, ignoreCase = true) || 
                it.product.barcode.contains(query, ignoreCase = true)
            } else true
            matchesCategory && matchesSearch
        }
    }.stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    val qrImageUri: StateFlow<String> = settingsManager.qrImageUriFlow
        .stateIn(viewModelScope, SharingStarted.Lazily, "")
        
    val bakongId: StateFlow<String> = settingsManager.bakongIdFlow
        .stateIn(viewModelScope, SharingStarted.Lazily, "")
        
    val merchantName: StateFlow<String> = settingsManager.merchantNameFlow
        .stateIn(viewModelScope, SharingStarted.Lazily, "")

    val customers: StateFlow<List<Customer>> = customerRepository.getAllCustomers()
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    private val _cartItems = MutableStateFlow<List<PosCartItem>>(emptyList())
    val cartItems: StateFlow<List<PosCartItem>> = _cartItems.asStateFlow()

    private val _selectedCustomer = MutableStateFlow<Customer?>(null)
    val selectedCustomer: StateFlow<Customer?> = _selectedCustomer.asStateFlow()

    private val _discount = MutableStateFlow(0.0)
    val discount: StateFlow<Double> = _discount.asStateFlow()

    private val _paymentMethod = MutableStateFlow("Cash")
    val paymentMethod: StateFlow<String> = _paymentMethod.asStateFlow()

    fun setCustomer(customer: Customer?) {
        _selectedCustomer.value = customer
    }

    fun setDiscount(amount: Double) {
        _discount.value = amount
    }

    fun setPaymentMethod(method: String) {
        _paymentMethod.value = method
    }

    fun addToCart(product: ProductWithDetails) {
        val currentItems = _cartItems.value.toMutableList()
        val existingIndex = currentItems.indexOfFirst { it.product.product.id == product.product.id }
        
        if (existingIndex != -1) {
            val currentItem = currentItems[existingIndex]
            if (currentItem.quantity < product.product.stockQuantity) {
                currentItems[existingIndex] = currentItem.copy(quantity = currentItem.quantity + 1)
            }
        } else {
            if (product.product.stockQuantity > 0) {
                currentItems.add(PosCartItem(product, 1))
            }
        }
        _cartItems.value = currentItems
    }

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun setCategoryId(categoryId: Int?) {
        _selectedCategoryId.value = categoryId
    }

    fun updateCartItemQuantity(productId: Int, newQuantity: Int) {
        val currentItems = _cartItems.value.toMutableList()
        val existingIndex = currentItems.indexOfFirst { it.product.product.id == productId }
        
        if (existingIndex != -1) {
            if (newQuantity <= 0) {
                currentItems.removeAt(existingIndex)
            } else {
                val maxStock = currentItems[existingIndex].product.product.stockQuantity
                val finalQuantity = minOf(newQuantity, maxStock)
                currentItems[existingIndex] = currentItems[existingIndex].copy(quantity = finalQuantity)
            }
        }
        _cartItems.value = currentItems
    }

    fun updateQuantity(product: ProductWithDetails, quantity: Int) {
        val currentItems = _cartItems.value.toMutableList()
        val existingIndex = currentItems.indexOfFirst { it.product.product.id == product.product.id }
        
        if (existingIndex != -1) {
            if (quantity <= 0) {
                currentItems.removeAt(existingIndex)
            } else {
                val maxStock = currentItems[existingIndex].product.product.stockQuantity
                val newQuantity = minOf(quantity, maxStock)
                currentItems[existingIndex] = currentItems[existingIndex].copy(quantity = newQuantity)
            }
        } else if (quantity > 0) {
            val maxStock = product.product.stockQuantity
            val newQuantity = minOf(quantity, maxStock)
            if (newQuantity > 0) {
                currentItems.add(PosCartItem(product, newQuantity))
            }
        }
        _cartItems.value = currentItems
    }

    fun removeFromCart(productId: Int) {
        _cartItems.value = _cartItems.value.filter { it.product.product.id != productId }
    }

    fun clearCart() {
        _cartItems.value = emptyList()
        _discount.value = 0.0
        _selectedCustomer.value = null
    }

    fun checkout(note: String, onComplete: (saleId: Int) -> Unit) {
        if (_cartItems.value.isEmpty()) return

        val items = _cartItems.value
        val totalAmount = items.sumOf { it.product.product.sellPrice * it.quantity }
        val netAmount = totalAmount - _discount.value

        val sale = Sale(
            customerId = _selectedCustomer.value?.id,
            totalAmount = totalAmount,
            discount = _discount.value,
            netAmount = netAmount,
            paymentMethod = _paymentMethod.value,
            note = note
        )

        val saleItems = items.map {
            SaleItem(
                saleId = 0,
                productId = it.product.product.id,
                quantity = it.quantity,
                unitPrice = it.product.product.sellPrice,
                total = it.product.product.sellPrice * it.quantity
            )
        }

        viewModelScope.launch {
            val saleId = saleRepository.createSale(sale, saleItems)
            
            // Fetch full sale details to send notification
            val fullSaleDetails = saleRepository.getSaleById(saleId)
            if (fullSaleDetails != null) {
                telegramService.sendSaleNotification(fullSaleDetails)
            }
            
            clearCart()
            onComplete(saleId)
        }
    }
}

data class PosCartItem(
    val product: ProductWithDetails,
    val quantity: Int
)
