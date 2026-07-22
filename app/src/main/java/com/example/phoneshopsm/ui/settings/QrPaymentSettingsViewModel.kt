package com.example.phoneshopsm.ui.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.phoneshopsm.data.local.datastore.SettingsManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class QrPaymentSettingsViewModel @Inject constructor(
    private val settingsManager: SettingsManager
) : ViewModel() {

    val bakongId: StateFlow<String> = settingsManager.bakongIdFlow
        .stateIn(viewModelScope, SharingStarted.Lazily, "")

    val merchantName: StateFlow<String> = settingsManager.merchantNameFlow
        .stateIn(viewModelScope, SharingStarted.Lazily, "")

    val telegramBotToken: StateFlow<String> = settingsManager.telegramBotTokenFlow
        .stateIn(viewModelScope, SharingStarted.Lazily, "")

    val telegramChatId: StateFlow<String> = settingsManager.telegramChatIdFlow
        .stateIn(viewModelScope, SharingStarted.Lazily, "")

    val qrImageUri: StateFlow<String> = settingsManager.qrImageUriFlow
        .stateIn(viewModelScope, SharingStarted.Lazily, "")

    fun saveKhqrSettings(newBakongId: String, newMerchantName: String, newQrImageUri: String) {
        viewModelScope.launch {
            settingsManager.saveKhqrSettings(newBakongId, newMerchantName, newQrImageUri)
        }
    }

    fun saveTelegramSettings(newToken: String, newChatId: String) {
        viewModelScope.launch {
            settingsManager.saveTelegramSettings(newToken, newChatId)
        }
    }
}
