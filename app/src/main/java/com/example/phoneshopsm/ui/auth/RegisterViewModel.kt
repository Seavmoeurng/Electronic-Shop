package com.example.phoneshopsm.ui.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.phoneshopsm.data.local.datastore.SessionManager
import com.example.phoneshopsm.data.local.entity.User
import com.example.phoneshopsm.data.repository.UserRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.security.MessageDigest
import javax.inject.Inject

@HiltViewModel
class RegisterViewModel @Inject constructor(
    private val userRepository: UserRepository,
    private val sessionManager: SessionManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(RegisterUiState())
    val uiState: StateFlow<RegisterUiState> = _uiState.asStateFlow()

    fun onUsernameChange(username: String) {
        _uiState.value = _uiState.value.copy(username = username, errorMessage = null)
    }

    fun onPasswordChange(password: String) {
        _uiState.value = _uiState.value.copy(password = password, errorMessage = null)
    }

    fun onFullNameChange(fullName: String) {
        _uiState.value = _uiState.value.copy(fullName = fullName, errorMessage = null)
    }

    fun onRoleChange(role: String) {
        _uiState.value = _uiState.value.copy(role = role)
    }

    fun register(onSuccess: () -> Unit) {
        val state = _uiState.value
        if (state.username.isBlank() || state.password.isBlank() || state.fullName.isBlank()) {
            _uiState.value = state.copy(errorMessage = "All fields are required")
            return
        }

        viewModelScope.launch {
            _uiState.value = state.copy(isLoading = true, errorMessage = null)
            try {
                // Check if user already exists
                val existing = userRepository.getUserByUsername(state.username)
                if (existing != null) {
                    _uiState.value = state.copy(isLoading = false, errorMessage = "Username already exists")
                    return@launch
                }

                // Hash password
                val bytes = MessageDigest.getInstance("SHA-256").digest(state.password.toByteArray())
                val passwordHash = bytes.joinToString("") { "%02x".format(it) }

                val user = User(
                    username = state.username,
                    passwordHash = passwordHash,
                    fullName = state.fullName,
                    role = state.role
                )

                val userId = userRepository.insertUser(user)
                
                // Automatically log them in after registration
                sessionManager.saveSession(userId.toInt(), user.username, user.role)
                _uiState.value = state.copy(isLoading = false)
                onSuccess()
                
            } catch (e: Exception) {
                _uiState.value = state.copy(isLoading = false, errorMessage = e.message ?: "Registration failed")
            }
        }
    }
}

data class RegisterUiState(
    val username: String = "",
    val password: String = "",
    val fullName: String = "",
    val role: String = "admin", // Default role
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)
