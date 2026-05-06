package com.example.autoshop.data.api

import com.example.autoshop.data.api.dto.*
import retrofit2.Response
import retrofit2.http.*

interface ApiService {

    @POST("login")
    suspend fun login(@Body request: LoginRequest): Response<ApiResponse<UserDto>>

    @POST("register")
    suspend fun register(@Body request: RegisterRequest): Response<ApiResponse<UserDto>>

    @GET("products")
    suspend fun getProducts(): Response<ApiResponse<List<ProductDto>>>

    @GET("products")
    suspend fun getProductsByCategory(
        @Query("category") category: String
    ): Response<ApiResponse<List<ProductDto>>>

    @GET("products/{id}")
    suspend fun getProductById(
        @Path("id") id: Int
    ): Response<ApiResponse<ProductDto>>

    @GET("categories")
    suspend fun getCategories(): Response<ApiResponse<List<CategoryDto>>>

    @POST("order")
    suspend fun placeOrder(
        @Header("Authorization") token: String,
        @Body request: OrderRequest
    ): Response<ApiResponse<OrderDto>>
}
