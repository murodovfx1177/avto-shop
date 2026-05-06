package com.example.autoshop.ui.home

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.os.bundleOf
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.example.autoshop.R
import com.example.autoshop.databinding.FragmentHomeBinding
import com.example.autoshop.ui.catalog.ProductAdapter
import com.example.autoshop.utils.Resource
import com.example.autoshop.utils.hide
import com.example.autoshop.utils.show
import com.example.autoshop.utils.toast
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

@AndroidEntryPoint
class HomeFragment : Fragment() {

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!
    private val viewModel: HomeViewModel by viewModels()
    private lateinit var categoryAdapter: CategoryAdapter
    private lateinit var productAdapter: ProductAdapter

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupAdapters()
        observeState()

        binding.swipeRefresh.setOnRefreshListener {
            viewModel.loadCategories()
            viewModel.loadProducts()
        }
    }

    private fun setupAdapters() {
        categoryAdapter = CategoryAdapter { category ->
            findNavController().navigate(
                R.id.action_homeFragment_to_catalogFragment,
                bundleOf("category" to category.name)
            )
        }
        binding.rvCategories.adapter = categoryAdapter

        productAdapter = ProductAdapter { product ->
            findNavController().navigate(
                R.id.action_homeFragment_to_productDetailFragment,
                bundleOf("productId" to product.id)
            )
        }
        binding.rvProducts.adapter = productAdapter
    }

    private fun observeState() {
        lifecycleScope.launch {
            viewModel.categoriesState.collect { state ->
                when (state) {
                    is Resource.Success -> categoryAdapter.submitList(state.data)
                    is Resource.Error -> toast(state.message ?: "Xatolik")
                    else -> Unit
                }
            }
        }
        lifecycleScope.launch {
            viewModel.productsState.collect { state ->
                when (state) {
                    is Resource.Loading -> binding.progressBar.show()
                    is Resource.Success -> {
                        binding.progressBar.hide()
                        binding.swipeRefresh.isRefreshing = false
                        productAdapter.submitList(state.data)
                    }
                    is Resource.Error -> {
                        binding.progressBar.hide()
                        binding.swipeRefresh.isRefreshing = false
                        toast(state.message ?: "Xatolik")
                    }
                    null -> Unit
                }
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
