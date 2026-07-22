package com.example.phoneshopsm.ui.transaction

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.phoneshopsm.data.local.datastore.SettingsManager
import com.example.phoneshopsm.data.local.entity.SaleWithDetails
import com.example.phoneshopsm.data.repository.SaleRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class TransactionViewModel @Inject constructor(
    private val saleRepository: SaleRepository,
    settingsManager: SettingsManager
) : ViewModel() {

    val bakongId: StateFlow<String> = settingsManager.bakongIdFlow
        .stateIn(viewModelScope, SharingStarted.Lazily, "")

    val merchantName: StateFlow<String> = settingsManager.merchantNameFlow
        .stateIn(viewModelScope, SharingStarted.Lazily, "")

    val qrImageUri: StateFlow<String> = settingsManager.qrImageUriFlow
        .stateIn(viewModelScope, SharingStarted.Lazily, "")

    val sales: StateFlow<List<SaleWithDetails>> = saleRepository.getAllSales()
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    private val _selectedSale = MutableStateFlow<SaleWithDetails?>(null)
    val selectedSale: StateFlow<SaleWithDetails?> = _selectedSale.asStateFlow()

    fun selectSale(saleId: Int?) {
        if (saleId == null) {
            _selectedSale.value = null
        } else {
            viewModelScope.launch {
                _selectedSale.value = saleRepository.getSaleById(saleId)
            }
        }
    }
}
