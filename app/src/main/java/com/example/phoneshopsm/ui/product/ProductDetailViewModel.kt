package com.example.phoneshopsm.ui.product

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.phoneshopsm.data.local.entity.ProductWithDetails
import com.example.phoneshopsm.data.repository.ProductRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ProductDetailViewModel @Inject constructor(
    private val productRepository: ProductRepository
) : ViewModel() {

    private val _product = MutableStateFlow<ProductWithDetails?>(null)
    val product: StateFlow<ProductWithDetails?> = _product.asStateFlow()

    fun loadProduct(productId: Int) {
        viewModelScope.launch {
            _product.value = productRepository.getProductWithDetailsById(productId)
        }
    }
}
