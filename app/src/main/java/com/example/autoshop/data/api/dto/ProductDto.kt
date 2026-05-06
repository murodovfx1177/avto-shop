package com.example.autoshop.data.api.dto

import com.google.gson.annotations.SerializedName

data class ProductDto(
    @SerializedName("id") val id: Int,
    @SerializedName("name") val name: String,
    @SerializedName("description") val description: String,
    @SerializedName("price") val price: Double,
    @SerializedName("image_url") val imageUrl: String?,
    @SerializedName("category") val category: String,
    @SerializedName("stock") val stock: Int,
    @SerializedName("brand") val brand: String?
)
