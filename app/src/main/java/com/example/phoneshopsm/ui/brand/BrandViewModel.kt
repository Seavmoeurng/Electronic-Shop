package com.example.phoneshopsm.ui.brand

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.phoneshopsm.data.local.entity.Brand
import com.example.phoneshopsm.data.repository.BrandRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class BrandViewModel @Inject constructor(
    private val brandRepository: BrandRepository
) : ViewModel() {

    val brands: StateFlow<List<Brand>> = brandRepository.getAllBrands()
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    private val _selectedBrand = MutableStateFlow<Brand?>(null)
    val selectedBrand: StateFlow<Brand?> = _selectedBrand.asStateFlow()

    fun selectBrand(brand: Brand?) {
        _selectedBrand.value = brand
    }

    fun saveBrand(name: String, description: String) {
        viewModelScope.launch {
            val current = _selectedBrand.value
            if (current != null) {
                // Update
                brandRepository.updateBrand(current.copy(name = name, description = description))
            } else {
                // Insert
                brandRepository.insertBrand(Brand(name = name, description = description))
            }
            _selectedBrand.value = null
        }
    }

    fun deleteBrand(brand: Brand) {
        viewModelScope.launch {
            brandRepository.deleteBrand(brand)
        }
    }
}
