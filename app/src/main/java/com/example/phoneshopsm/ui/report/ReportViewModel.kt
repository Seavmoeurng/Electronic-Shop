package com.example.phoneshopsm.ui.report

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.phoneshopsm.data.local.entity.SaleWithDetails
import com.example.phoneshopsm.data.repository.SaleRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

@HiltViewModel
class ReportViewModel @Inject constructor(
    saleRepository: SaleRepository
) : ViewModel() {

    val sales: StateFlow<List<SaleWithDetails>> = saleRepository.getAllSales()
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())
}
