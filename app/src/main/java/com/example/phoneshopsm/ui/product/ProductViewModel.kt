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

import kotlinx.coroutines.flow.combine

@HiltViewModel
class ProductViewModel @Inject constructor(
    private val productRepository: ProductRepository,
    private val categoryRepository: CategoryRepository,
    private val brandRepository: BrandRepository
) : ViewModel() {

    private val _productsWithDetails = productRepository.getAllProductsWithDetails()
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedCategoryId = MutableStateFlow<Int?>(null)
    val selectedCategoryId: StateFlow<Int?> = _selectedCategoryId.asStateFlow()

    val productsWithDetails = combine(_productsWithDetails, _searchQuery, _selectedCategoryId) { products, query, catId ->
        products.filter {
            val matchesCategory = if (catId != null) it.product.categoryId == catId else true
            val matchesSearch = if (query.isNotBlank()) {
                it.product.name.contains(query, ignoreCase = true) || 
                it.product.barcode.contains(query, ignoreCase = true)
            } else true
            matchesCategory && matchesSearch
        }
    }.stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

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

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun setCategoryId(categoryId: Int?) {
        _selectedCategoryId.value = categoryId
    }

    fun saveProduct(
        name: String,
        barcode: String,
        categoryId: Int,
        brandId: Int,
        description: String,
        costPrice: Double,
        sellPrice: Double,
        imageUri: String?,
        cpu: String?,
        ram: String?,
        gpu: String?,
        battery: String?,
        os: String?,
        screenSize: String?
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
                imageUri = imageUri,
                cpu = cpu,
                ram = ram,
                gpu = gpu,
                battery = battery,
                os = os,
                screenSize = screenSize
            ) ?: Product(
                name = name,
                barcode = barcode,
                categoryId = categoryId,
                brandId = brandId,
                description = description,
                costPrice = costPrice,
                sellPrice = sellPrice,
                imageUri = imageUri,
                cpu = cpu,
                ram = ram,
                gpu = gpu,
                battery = battery,
                os = os,
                screenSize = screenSize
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
