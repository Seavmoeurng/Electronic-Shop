package com.example.phoneshopsm.data.local.datastore

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.settingsDataStore: DataStore<Preferences> by preferencesDataStore(name = "app_settings")

@Singleton
class SettingsManager @Inject constructor(
    @param:ApplicationContext private val context: Context
) {
    private val dataStore = context.settingsDataStore

    companion object {
        val KEY_BAKONG_ID = stringPreferencesKey("bakong_id")
        val KEY_MERCHANT_NAME = stringPreferencesKey("merchant_name")
        val KEY_TELEGRAM_BOT_TOKEN = stringPreferencesKey("telegram_bot_token")
        val KEY_TELEGRAM_CHAT_ID = stringPreferencesKey("telegram_chat_id")
        val KEY_QR_IMAGE_URI = stringPreferencesKey("qr_image_uri")
    }

    val bakongIdFlow: Flow<String> = dataStore.data.map { preferences ->
        preferences[KEY_BAKONG_ID] ?: "sreyroth@acleda" // Default for testing
    }

    val merchantNameFlow: Flow<String> = dataStore.data.map { preferences ->
        preferences[KEY_MERCHANT_NAME] ?: "Phone & Laptop Shop"
    }

    val telegramBotTokenFlow: Flow<String> = dataStore.data.map { preferences ->
        preferences[KEY_TELEGRAM_BOT_TOKEN] ?: ""
    }

    val telegramChatIdFlow: Flow<String> = dataStore.data.map { preferences ->
        preferences[KEY_TELEGRAM_CHAT_ID] ?: ""
    }

    val qrImageUriFlow: Flow<String> = dataStore.data.map { preferences ->
        preferences[KEY_QR_IMAGE_URI] ?: ""
    }

    suspend fun saveKhqrSettings(bakongId: String, merchantName: String, qrImageUri: String) {
        dataStore.edit { preferences ->
            preferences[KEY_BAKONG_ID] = bakongId
            preferences[KEY_MERCHANT_NAME] = merchantName
            preferences[KEY_QR_IMAGE_URI] = qrImageUri
        }
    }

    suspend fun saveTelegramSettings(botToken: String, chatId: String) {
        dataStore.edit { preferences ->
            preferences[KEY_TELEGRAM_BOT_TOKEN] = botToken
            preferences[KEY_TELEGRAM_CHAT_ID] = chatId
        }
    }
}
