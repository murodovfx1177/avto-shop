package com.example.autoshop.data.repository

import com.example.autoshop.data.api.ApiService
import com.example.autoshop.data.api.dto.ProductDto
import com.example.autoshop.data.api.dto.CategoryDto
import com.example.autoshop.data.db.dao.ProductDao
import com.example.autoshop.data.db.entity.CachedProductEntity
import com.example.autoshop.utils.Resource
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ProductRepository @Inject constructor(
    private val apiService: ApiService,
    private val productDao: ProductDao
) {
    fun getProducts(): Flow<Resource<List<ProductDto>>> = flow {
        emit(Resource.Loading())
        try {
            val response = apiService.getProducts()
            if (response.isSuccessful && response.body()?.success == true) {
                val products = response.body()!!.data!!
                productDao.insertAll(products.map { it.toEntity() })
                emit(Resource.Success(products))
            } else {
                emit(Resource.Error(response.body()?.message ?: "Failed to load products"))
            }
        } catch (e: Exception) {
            emit(Resource.Error(e.message ?: "Network error"))
        }
    }.flowOn(Dispatchers.IO)

    fun getProductsByCategory(category: String): Flow<Resource<List<ProductDto>>> = flow {
        emit(Resource.Loading())
        try {
            val response = apiService.getProductsByCategory(category)
            if (response.isSuccessful && response.body()?.success == true) {
                emit(Resource.Success(response.body()!!.data!!))
            } else {
                emit(Resource.Error(response.body()?.message ?: "Failed"))
            }
        } catch (e: Exception) {
            emit(Resource.Error(e.message ?: "Network error"))
        }
    }.flowOn(Dispatchers.IO)

    fun getProductById(id: Int): Flow<Resource<ProductDto>> = flow {
        emit(Resource.Loading())
        try {
            val response = apiService.getProductById(id)
            if (response.isSuccessful && response.body()?.success == true) {
                emit(Resource.Success(response.body()!!.data!!))
            } else {
                emit(Resource.Error(response.body()?.message ?: "Product not found"))
            }
        } catch (e: Exception) {
            emit(Resource.Error(e.message ?: "Network error"))
        }
    }.flowOn(Dispatchers.IO)

    fun getCategories(): Flow<Resource<List<CategoryDto>>> = flow {
        emit(Resource.Loading())
        try {
            val response = apiService.getCategories()
            if (response.isSuccessful && response.body()?.success == true) {
                emit(Resource.Success(response.body()!!.data!!))
            } else {
                emit(Resource.Error(response.body()?.message ?: "Failed to load categories"))
            }
        } catch (e: Exception) {
            emit(Resource.Error(e.message ?: "Network error"))
        }
    }.flowOn(Dispatchers.IO)

    fun getCachedProducts() = productDao.getAll()

    private fun ProductDto.toEntity() = CachedProductEntity(
        id = id,
        name = name,
        description = description,
        price = price,
        imageUrl = imageUrl,
        category = category,
        stock = stock,
        brand = brand
    )
}
