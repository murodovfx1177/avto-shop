package com.example.autoshop.ui.cart

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.autoshop.data.db.entity.CartItemEntity
import com.example.autoshop.data.repository.CartRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CartViewModel @Inject constructor(
    private val cartRepository: CartRepository
) : ViewModel() {

    val cartItems: StateFlow<List<CartItemEntity>> = cartRepository.getCartItems()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val totalPrice: StateFlow<Double?> = cartRepository.getTotalPrice()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    fun removeItem(item: CartItemEntity) {
        viewModelScope.launch { cartRepository.removeFromCart(item) }
    }

    fun increaseQuantity(item: CartItemEntity) {
        viewModelScope.launch { cartRepository.updateQuantity(item, item.quantity + 1) }
    }

    fun decreaseQuantity(item: CartItemEntity) {
        viewModelScope.launch { cartRepository.updateQuantity(item, item.quantity - 1) }
    }

    fun clearCart() {
        viewModelScope.launch { cartRepository.clearCart() }
    }
}
