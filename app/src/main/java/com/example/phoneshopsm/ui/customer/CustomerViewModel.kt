package com.example.phoneshopsm.ui.customer

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.phoneshopsm.data.local.entity.Customer
import com.example.phoneshopsm.data.repository.CustomerRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CustomerViewModel @Inject constructor(
    private val customerRepository: CustomerRepository
) : ViewModel() {

    val customers: StateFlow<List<Customer>> = customerRepository.getAllCustomers()
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    private val _selectedCustomer = MutableStateFlow<Customer?>(null)
    val selectedCustomer: StateFlow<Customer?> = _selectedCustomer.asStateFlow()

    fun selectCustomer(customerId: Int?) {
        if (customerId == null) {
            _selectedCustomer.value = null
        } else {
            viewModelScope.launch {
                _selectedCustomer.value = customerRepository.getCustomerById(customerId)
            }
        }
    }

    fun saveCustomer(
        name: String,
        phone: String,
        email: String,
        address: String
    ) {
        viewModelScope.launch {
            val current = _selectedCustomer.value
            val customerToSave = current?.copy(
                name = name,
                phone = phone,
                email = email,
                address = address
            ) ?: Customer(
                name = name,
                phone = phone,
                email = email,
                address = address
            )

            if (current != null) {
                customerRepository.updateCustomer(customerToSave)
            } else {
                customerRepository.insertCustomer(customerToSave)
            }
        }
    }

    fun deleteCustomer(customer: Customer) {
        viewModelScope.launch {
            customerRepository.deleteCustomer(customer)
        }
    }
}
