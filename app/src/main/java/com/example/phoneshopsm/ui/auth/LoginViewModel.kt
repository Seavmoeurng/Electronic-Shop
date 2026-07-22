package com.example.phoneshopsm.ui.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.phoneshopsm.data.repository.UserRepository
import com.example.phoneshopsm.data.utils.SampleDataInitializer
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

import com.example.phoneshopsm.data.local.datastore.SessionManager

@HiltViewModel
class LoginViewModel @Inject constructor(
    private val userRepository: UserRepository,
    private val sampleDataInitializer: SampleDataInitializer,
    private val sessionManager: SessionManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(LoginUiState())
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

    init {
        // Initialize default admin and sample data when the app starts and reaches login screen
        viewModelScope.launch {
            sampleDataInitializer.initializeSampleData()
        }
    }

    fun onUsernameChange(username: String) {
        _uiState.update { it.copy(username = username, errorMessage = null) }
    }

    fun onPasswordChange(password: String) {
        _uiState.update { it.copy(password = password, errorMessage = null) }
    }

    fun onLoginClick(onSuccess: (Boolean) -> Unit) {
        val username = _uiState.value.username.trim()
        val password = _uiState.value.password

        if (username.isBlank() || password.isBlank()) {
            _uiState.update { it.copy(errorMessage = "Please enter username and password") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val success = userRepository.login(username, password)
            if (success) {
                _uiState.update { it.copy(isLoading = false) }
                onSuccess(false)
            } else {
                _uiState.update { 
                    it.copy(
                        isLoading = false,
                        errorMessage = "Invalid username or password"
                    )
                }
            }
        }
    }

    fun loginAsGuest(onSuccess: (Boolean) -> Unit) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            // Use 0 or -1 as guest ID, "Guest" as username, and "guest" as role
            sessionManager.saveSession(-1, "Guest", "guest")
            _uiState.update { it.copy(isLoading = false) }
            onSuccess(true)
        }
    }
}
