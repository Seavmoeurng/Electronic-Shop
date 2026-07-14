package com.example.phoneshopsm.data.remote

import retrofit2.http.GET
import retrofit2.http.Query
import retrofit2.Response

interface TelegramApiService {
    @GET("sendMessage")
    suspend fun sendMessage(
        @Query("chat_id") chatId: String,
        @Query("text") text: String,
        @Query("parse_mode") parseMode: String = "Markdown"
    ): Response<Any>
}
