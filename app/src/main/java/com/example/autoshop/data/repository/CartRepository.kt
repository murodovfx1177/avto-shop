package com.example.autoshop.data.repository

import com.example.autoshop.data.api.ApiService
import com.example.autoshop.data.api.dto.OrderDto
import com.example.autoshop.data.api.dto.OrderItemDto
import com.example.autoshop.data.api.dto.OrderRequest
import com.example.autoshop.data.db.dao.CartDao
import com.example.autoshop.data.db.entity.CartItemEntity
import com.example.autoshop.utils.Resource
import com.example.autoshop.utils.SharedPrefManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class CartRepository @Inject constructor(
    private val cartDao: CartDao,
    private val apiService: ApiService,
    private val sharedPrefManager: SharedPrefManager
) {
    fun getCartItems(): Flow<List<CartItemEntity>> = cartDao.getAll()

    fun getCartCount(): Flow<Int> = cartDao.getCartCount()

    fun getTotalPrice(): Flow<Double?> = cartDao.getTotalPrice()

    suspend fun addToCart(item: CartItemEntity) {
        val existing = cartDao.getByProductId(item.productId)
        if (existing != null) {
            cartDao.update(existing.copy(quantity = existing.quantity + item.quantity))
        } else {
            cartDao.insert(item)
        }
    }

    suspend fun removeFromCart(item: CartItemEntity) = cartDao.delete(item)

    suspend fun updateQuantity(item: CartItemEntity, quantity: Int) {
        if (quantity <= 0) {
            cartDao.delete(item)
        } else {
            cartDao.update(item.copy(quantity = quantity))
        }
    }

    suspend fun clearCart() = cartDao.clearCart()

    fun placeOrder(address: String, phone: String, note: String?): Flow<Resource<OrderDto>> = flow {
        emit(Resource.Loading())
        try {
            val token = sharedPrefManager.getToken() ?: run {
                emit(Resource.Error("Not authenticated"))
                return@flow
            }
            val cartItems = mutableListOf<CartItemEntity>()
            cartDao.getAll().collect { items ->
                cartItems.addAll(items)
                return@collect
            }
            val orderItems = cartItems.map {
                OrderItemDto(it.productId, it.quantity, it.price)
            }
            val request = OrderRequest(orderItems, address, phone, note)
            val response = apiService.placeOrder("Bearer $token", request)
            if (response.isSuccessful && response.body()?.success == true) {
                cartDao.clearCart()
                emit(Resource.Success(response.body()!!.data!!))
            } else {
                emit(Resource.Error(response.body()?.message ?: "Order failed"))
            }
        } catch (e: Exception) {
            emit(Resource.Error(e.message ?: "Network error"))
        }
    }.flowOn(Dispatchers.IO)
}
