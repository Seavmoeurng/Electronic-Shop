package com.example.phoneshopsm.ui.supplier

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.phoneshopsm.data.local.entity.Supplier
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
class SupplierViewModel @Inject constructor(
    private val supplierRepository: SupplierRepository
) : ViewModel() {

    val suppliers: StateFlow<List<Supplier>> = supplierRepository.getAllSuppliers()
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    private val _selectedSupplier = MutableStateFlow<Supplier?>(null)
    val selectedSupplier: StateFlow<Supplier?> = _selectedSupplier.asStateFlow()

    fun selectSupplier(supplierId: Int?) {
        if (supplierId == null) {
            _selectedSupplier.value = null
        } else {
            viewModelScope.launch {
                _selectedSupplier.value = supplierRepository.getSupplierById(supplierId)
            }
        }
    }

    fun saveSupplier(
        name: String,
        companyName: String,
        phone: String,
        email: String,
        address: String
    ) {
        viewModelScope.launch {
            val current = _selectedSupplier.value
            val supplierToSave = current?.copy(
                name = name,
                companyName = companyName,
                phone = phone,
                email = email,
                address = address
            ) ?: Supplier(
                name = name,
                companyName = companyName,
                phone = phone,
                email = email,
                address = address
            )

            if (current != null) {
                supplierRepository.updateSupplier(supplierToSave)
            } else {
                supplierRepository.insertSupplier(supplierToSave)
            }
        }
    }

    fun deleteSupplier(supplier: Supplier) {
        viewModelScope.launch {
            supplierRepository.deleteSupplier(supplier)
        }
    }
}
