package com.example.phoneshopsm.ui.purchase

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.phoneshopsm.data.local.entity.ProductWithDetails
import com.example.phoneshopsm.data.local.entity.Purchase
import com.example.phoneshopsm.data.local.entity.PurchaseItem
import com.example.phoneshopsm.data.local.entity.PurchaseWithDetails
import com.example.phoneshopsm.data.local.entity.Supplier
import com.example.phoneshopsm.data.repository.ProductRepository
import com.example.phoneshopsm.data.repository.PurchaseRepository
import com.example.phoneshopsm.data.repository.SupplierRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class PurchaseViewModel @Inject constructor(
    private val purchaseRepository: PurchaseRepository,
    private val supplierRepository: SupplierRepository,
    private val productRepository: ProductRepository
) : ViewModel() {

    val purchases: StateFlow<List<PurchaseWithDetails>> = purchaseRepository.getAllPurchases()
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    val suppliers: StateFlow<List<Supplier>> = supplierRepository.getAllSuppliers()
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    val products: StateFlow<List<ProductWithDetails>> = productRepository.getAllProductsWithDetails()
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    private val _selectedPurchase = MutableStateFlow<PurchaseWithDetails?>(null)
    val selectedPurchase: StateFlow<PurchaseWithDetails?> = _selectedPurchase.asStateFlow()

    fun selectPurchase(purchaseId: Int?) {
        if (purchaseId == null) {
            _selectedPurchase.value = null
        } else {
            viewModelScope.launch {
                _selectedPurchase.value = purchaseRepository.getPurchaseById(purchaseId)
            }
        }
    }

    fun submitPurchase(supplierId: Int, items: List<CartItem>, note: String) {
        if (items.isEmpty()) return
        
        val totalAmount = items.sumOf { it.costPrice * it.quantity }
        val purchase = Purchase(
            supplierId = supplierId,
            totalAmount = totalAmount,
            note = note
        )

        val purchaseItems = items.map {
            PurchaseItem(
                purchaseId = 0, // Will be set by repository
                productId = it.product.product.id,
                quantity = it.quantity,
                costPrice = it.costPrice,
                total = it.costPrice * it.quantity
            )
        }

        viewModelScope.launch {
            purchaseRepository.createPurchase(purchase, purchaseItems)
        }
    }
}

// Temporary data class for building the cart in UI before submitting
data class CartItem(
    val product: ProductWithDetails,
    val quantity: Int,
    val costPrice: Double
)
