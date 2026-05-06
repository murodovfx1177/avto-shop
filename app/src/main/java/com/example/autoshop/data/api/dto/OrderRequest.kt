package com.example.autoshop.data.api.dto

import com.google.gson.annotations.SerializedName

data class OrderRequest(
    @SerializedName("items") val items: List<OrderItemDto>,
    @SerializedName("address") val address: String,
    @SerializedName("phone") val phone: String,
    @SerializedName("note") val note: String?
)

data class OrderItemDto(
    @SerializedName("product_id") val productId: Int,
    @SerializedName("quantity") val quantity: Int,
    @SerializedName("price") val price: Double
)

data class OrderDto(
    @SerializedName("id") val id: Int,
    @SerializedName("status") val status: String,
    @SerializedName("total") val total: Double,
    @SerializedName("created_at") val createdAt: String
)
