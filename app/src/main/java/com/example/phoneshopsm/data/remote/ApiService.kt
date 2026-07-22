package com.example.phoneshopsm.data.remote

import com.example.phoneshopsm.data.local.entity.User
import com.example.phoneshopsm.data.local.entity.Product
import retrofit2.Response
import retrofit2.http.*

/**
 * Centralized API Service for future backend integration.
 * Following the architecture from the Cafe System.
 */
interface ApiService {

    @POST("auth/login")
    suspend fun login(@Body request: Map<String, String>): Response<Map<String, String>>

    @POST("auth/register")
    suspend fun register(@Body user: User): Response<Map<String, String>>

    @GET("products")
    suspend fun getProducts(): Response<List<Product>>

    @POST("products")
    suspend fun syncProduct(@Body product: Product): Response<Map<String, String>>

    @GET("reports/daily")
    suspend fun getDailyReport(): Response<Map<String, Any>>
}
