package com.example.autoshop.ui.order

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.autoshop.data.api.dto.OrderDto
import com.example.autoshop.data.repository.CartRepository
import com.example.autoshop.utils.Resource
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class OrderViewModel @Inject constructor(
    private val cartRepository: CartRepository
) : ViewModel() {

    private val _orderState = MutableStateFlow<Resource<OrderDto>?>(null)
    val orderState: StateFlow<Resource<OrderDto>?> = _orderState

    fun placeOrder(address: String, phone: String, note: String?) {
        viewModelScope.launch {
            cartRepository.placeOrder(address, phone, note).collect { _orderState.value = it }
        }
    }

    fun resetState() { _orderState.value = null }
}
