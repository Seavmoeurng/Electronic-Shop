package com.example.phoneshopsm.ui.product

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.phoneshopsm.data.local.entity.Brand
import com.example.phoneshopsm.data.local.entity.Category
import com.example.phoneshopsm.data.local.entity.Product
import com.example.phoneshopsm.data.local.entity.ProductWithDetails
import com.example.phoneshopsm.data.repository.BrandRepository
import com.example.phoneshopsm.data.repository.CategoryRepository
import com.example.phoneshopsm.data.repository.ProductRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ProductViewModel @Inject constructor(
    private val productRepository: ProductRepository,
    private val categoryRepository: CategoryRepository,
    private val brandRepository: BrandRepository
) : ViewModel() {

    val productsWithDetails: StateFlow<List<ProductWithDetails>> = productRepository.getAllProductsWithDetails()
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    val categories: StateFlow<List<Category>> = categoryRepository.getAllCategories()
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    val brands: StateFlow<List<Brand>> = brandRepository.getAllBrands()
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    private val _selectedProduct = MutableStateFlow<Product?>(null)
    val selectedProduct: StateFlow<Product?> = _selectedProduct.asStateFlow()

    fun selectProduct(productId: Int?) {
        if (productId == null) {
            _selectedProduct.value = null
        } else {
            viewModelScope.launch {
                _selectedProduct.value = productRepository.getProductById(productId)
            }
        }
    }

    fun saveProduct(
        name: String,
        barcode: String,
        categoryId: Int,
        brandId: Int,
        description: String,
        costPrice: Double,
        sellPrice: Double,
        imageUri: String?
    ) {
        viewModelScope.launch {
            val current = _selectedProduct.value
            val productToSave = current?.copy(
                name = name,
                barcode = barcode,
                categoryId = categoryId,
                brandId = brandId,
                description = description,
                costPrice = costPrice,
                sellPrice = sellPrice,
                imageUri = imageUri
            ) ?: Product(
                name = name,
                barcode = barcode,
                categoryId = categoryId,
                brandId = brandId,
                description = description,
                costPrice = costPrice,
                sellPrice = sellPrice,
                imageUri = imageUri
            )

            if (current != null) {
                productRepository.updateProduct(productToSave)
            } else {
                productRepository.insertProduct(productToSave)
            }
        }
    }

    fun deleteProduct(product: Product) {
        viewModelScope.launch {
            productRepository.deleteProduct(product)
        }
    }
}
