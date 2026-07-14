package com.example.phoneshopsm.ui.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.phoneshopsm.data.local.entity.SaleWithDetails
import com.example.phoneshopsm.data.repository.CustomerRepository
import com.example.phoneshopsm.data.repository.ProductRepository
import com.example.phoneshopsm.data.repository.PurchaseRepository
import com.example.phoneshopsm.data.repository.SaleRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

@HiltViewModel
class DashboardViewModel @Inject constructor(
    saleRepository: SaleRepository,
    purchaseRepository: PurchaseRepository,
    customerRepository: CustomerRepository,
    productRepository: ProductRepository
) : ViewModel() {

    val totalSalesAmount: StateFlow<Double> = saleRepository.getTotalSalesAmount()
        .map { it ?: 0.0 }
        .stateIn(viewModelScope, SharingStarted.Lazily, 0.0)

    val totalPurchasesAmount: StateFlow<Double> = purchaseRepository.getTotalPurchasesAmount()
        .map { it ?: 0.0 }
        .stateIn(viewModelScope, SharingStarted.Lazily, 0.0)

    val totalCustomersCount: StateFlow<Int> = customerRepository.getCustomerCount()
        .stateIn(viewModelScope, SharingStarted.Lazily, 0)

    val lowStockCount: StateFlow<Int> = productRepository.countLowStockProducts()
        .stateIn(viewModelScope, SharingStarted.Lazily, 0)

    val recentSales: StateFlow<List<SaleWithDetails>> = saleRepository.getAllSales()
        .map { it.take(5) }
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())
}
