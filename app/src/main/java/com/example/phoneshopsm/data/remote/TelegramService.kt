package com.example.phoneshopsm.data.remote

import com.example.phoneshopsm.data.local.datastore.SettingsManager
import com.example.phoneshopsm.data.local.entity.SaleWithDetails
import kotlinx.coroutines.flow.firstOrNull
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TelegramService @Inject constructor(
    private val settingsManager: SettingsManager,
    private val okHttpClient: OkHttpClient
) {
    private var apiService: TelegramApiService? = null
    private var currentToken: String? = null

    private fun getApiService(token: String): TelegramApiService {
        if (apiService == null || currentToken != token) {
            currentToken = token
            val retrofit = Retrofit.Builder()
                .baseUrl("https://api.telegram.org/bot$token/")
                .client(okHttpClient)
                .addConverterFactory(GsonConverterFactory.create())
                .build()
            apiService = retrofit.create(TelegramApiService::class.java)
        }
        return apiService!!
    }

    suspend fun sendSaleNotification(saleDetails: SaleWithDetails) {
        val token = settingsManager.telegramBotTokenFlow.firstOrNull()
        val chatId = settingsManager.telegramChatIdFlow.firstOrNull()

        if (token.isNullOrBlank() || chatId.isNullOrBlank()) {
            return // Settings not configured
        }

        val formatter = NumberFormat.getCurrencyInstance(Locale.US)
        val dateFormatter = SimpleDateFormat("MMM dd, yyyy HH:mm", Locale.US)
        
        val sb = java.lang.StringBuilder()
        sb.append("*New Sale: INV-${String.format("%06d", saleDetails.sale.id)}*\n")
        sb.append("Date: ${dateFormatter.format(Date(saleDetails.sale.date))}\n")
        sb.append("Customer: ${saleDetails.customer?.name ?: "Walk-in Customer"}\n")
        sb.append("Payment: ${saleDetails.sale.paymentMethod}\n\n")
        
        sb.append("*Items:*\n")
        saleDetails.items.forEach { item ->
            sb.append("- ${item.product?.name}: ${item.saleItem.quantity} x ${formatter.format(item.saleItem.unitPrice)}\n")
        }
        
        sb.append("\n*Subtotal:* ${formatter.format(saleDetails.sale.totalAmount)}\n")
        if (saleDetails.sale.discount > 0) {
            sb.append("*Discount:* ${formatter.format(saleDetails.sale.discount)}\n")
        }
        sb.append("*Net Total:* ${formatter.format(saleDetails.sale.netAmount)}")

        try {
            getApiService(token).sendMessage(chatId = chatId, text = sb.toString())
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}
