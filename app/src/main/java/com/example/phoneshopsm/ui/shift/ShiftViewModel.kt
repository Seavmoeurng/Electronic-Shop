package com.example.phoneshopsm.ui.shift

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.phoneshopsm.data.local.dao.ShiftDao
import com.example.phoneshopsm.data.local.entity.Shift
import com.example.phoneshopsm.data.local.datastore.SessionManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ShiftViewModel @Inject constructor(
    private val shiftDao: ShiftDao,
    private val sessionManager: SessionManager
) : ViewModel() {

    private val _currentShift = MutableStateFlow<Shift?>(null)
    val currentShift: StateFlow<Shift?> = _currentShift.asStateFlow()

    init {
        viewModelScope.launch {
            val userId = sessionManager.currentUsernameFlow.first() // Using username as placeholder for simplicity
            // In a real app, we'd use userId from SessionManager
            shiftDao.getAllShifts().first().find { it.status == "OPEN" }?.let {
                _currentShift.value = it
            }
        }
    }

    fun startShift(startCash: Double) {
        viewModelScope.launch {
            val newShift = Shift(userId = 1, startCash = startCash) // Placeholder userId
            val id = shiftDao.insertShift(newShift)
            _currentShift.value = shiftDao.getShiftById(id.toInt())
        }
    }

    fun endShift(endCash: Double) {
        viewModelScope.launch {
            _currentShift.value?.let {
                it.endTime = System.currentTimeMillis()
                it.endCash = endCash
                it.status = "CLOSED"
                shiftDao.updateShift(it)
                _currentShift.value = null
            }
        }
    }
}
