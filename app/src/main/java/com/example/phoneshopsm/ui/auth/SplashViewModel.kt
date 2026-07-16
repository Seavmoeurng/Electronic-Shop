package com.example.phoneshopsm.ui.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.phoneshopsm.data.local.datastore.SessionManager
ាាimport com.example.phoneshopsm.data.utils.SampleDataInitializer
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SplashViewModel @Inject constructor(
    private val sessionManager: SessionManager,
    private val sampleDataInitializer: SampleDataInitializer
) : ViewModel() {

    private val _isLoggedIn = MutableStateFlow<Boolean?>(null)
    val isLoggedIn: StateFlow<Boolean?> = _isLoggedIn.asStateFlow()

    init {
        viewModelScope.launch {
            // Initialize sample data if needed
            sampleDataInitializer.initializeSampleData()

            // Check session and wait a small amount of time to avoid immediate flash
            val loggedIn = sessionManager.isLoggedInFlow.first()
            _isLoggedIn.value = loggedIn
        }
    }
}
