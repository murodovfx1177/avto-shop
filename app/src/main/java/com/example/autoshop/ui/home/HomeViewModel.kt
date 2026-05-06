package com.example.autoshop.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.autoshop.data.api.dto.CategoryDto
import com.example.autoshop.data.api.dto.ProductDto
import com.example.autoshop.data.repository.ProductRepository
import com.example.autoshop.utils.Resource
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val productRepository: ProductRepository
) : ViewModel() {

    private val _categoriesState = MutableStateFlow<Resource<List<CategoryDto>>?>(null)
    val categoriesState: StateFlow<Resource<List<CategoryDto>>?> = _categoriesState

    private val _productsState = MutableStateFlow<Resource<List<ProductDto>>?>(null)
    val productsState: StateFlow<Resource<List<ProductDto>>?> = _productsState

    init {
        loadCategories()
        loadProducts()
    }

    fun loadCategories() {
        viewModelScope.launch {
            productRepository.getCategories().collect { _categoriesState.value = it }
        }
    }

    fun loadProducts() {
        viewModelScope.launch {
            productRepository.getProducts().collect { _productsState.value = it }
        }
    }
}
