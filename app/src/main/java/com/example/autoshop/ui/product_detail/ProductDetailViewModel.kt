package com.example.autoshop.ui.product_detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.autoshop.data.api.dto.ProductDto
import com.example.autoshop.data.db.entity.CartItemEntity
import com.example.autoshop.data.repository.CartRepository
import com.example.autoshop.data.repository.ProductRepository
import com.example.autoshop.utils.Resource
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ProductDetailViewModel @Inject constructor(
    private val productRepository: ProductRepository,
    private val cartRepository: CartRepository
) : ViewModel() {

    private val _productState = MutableStateFlow<Resource<ProductDto>?>(null)
    val productState: StateFlow<Resource<ProductDto>?> = _productState

    private val _addToCartState = MutableStateFlow<Boolean?>(null)
    val addToCartState: StateFlow<Boolean?> = _addToCartState

    fun loadProduct(id: Int) {
        viewModelScope.launch {
            productRepository.getProductById(id).collect { _productState.value = it }
        }
    }

    fun addToCart(product: ProductDto, quantity: Int = 1) {
        viewModelScope.launch {
            val item = CartItemEntity(
                productId = product.id,
                productName = product.name,
                price = product.price,
                quantity = quantity,
                imageUrl = product.imageUrl,
                brand = product.brand
            )
            cartRepository.addToCart(item)
            _addToCartState.value = true
        }
    }

    fun resetAddToCartState() { _addToCartState.value = null }
}
