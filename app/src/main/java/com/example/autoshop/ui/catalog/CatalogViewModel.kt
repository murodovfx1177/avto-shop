package com.example.autoshop.ui.catalog

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.autoshop.data.api.dto.ProductDto
import com.example.autoshop.data.repository.ProductRepository
import com.example.autoshop.utils.Resource
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CatalogViewModel @Inject constructor(
    private val productRepository: ProductRepository
) : ViewModel() {

    private val _productsState = MutableStateFlow<Resource<List<ProductDto>>?>(null)
    val productsState: StateFlow<Resource<List<ProductDto>>?> = _productsState

    private val _allProducts = mutableListOf<ProductDto>()

    fun loadProducts(category: String? = null) {
        viewModelScope.launch {
            if (category != null) {
                productRepository.getProductsByCategory(category).collect { _productsState.value = it }
            } else {
                productRepository.getProducts().collect { state ->
                    _productsState.value = state
                    if (state is Resource.Success) {
                        _allProducts.clear()
                        _allProducts.addAll(state.data ?: emptyList())
                    }
                }
            }
        }
    }

    fun search(query: String) {
        val filtered = if (query.isEmpty()) {
            _allProducts
        } else {
            _allProducts.filter { it.name.contains(query, ignoreCase = true) || it.brand?.contains(query, ignoreCase = true) == true }
        }
        _productsState.value = Resource.Success(filtered)
    }
}
