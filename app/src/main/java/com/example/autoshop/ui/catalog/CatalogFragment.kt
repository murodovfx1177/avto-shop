package com.example.autoshop.ui.catalog

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.widget.SearchView
import androidx.core.os.bundleOf
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.example.autoshop.R
import com.example.autoshop.databinding.FragmentCatalogBinding
import com.example.autoshop.utils.Resource
import com.example.autoshop.utils.hide
import com.example.autoshop.utils.show
import com.example.autoshop.utils.toast
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

@AndroidEntryPoint
class CatalogFragment : Fragment() {

    private var _binding: FragmentCatalogBinding? = null
    private val binding get() = _binding!!
    private val viewModel: CatalogViewModel by viewModels()
    private lateinit var productAdapter: ProductAdapter

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentCatalogBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val category = arguments?.getString("category")
        setupAdapter()
        setupSearchView()
        observeState()
        viewModel.loadProducts(category)
        binding.toolbar.title = category ?: getString(R.string.catalog)
    }

    private fun setupAdapter() {
        productAdapter = ProductAdapter { product ->
            findNavController().navigate(
                R.id.action_catalogFragment_to_productDetailFragment,
                bundleOf("productId" to product.id)
            )
        }
        binding.rvProducts.adapter = productAdapter
    }

    private fun setupSearchView() {
        binding.searchView.setOnQueryTextListener(object : SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(query: String?) = true
            override fun onQueryTextChange(newText: String?): Boolean {
                viewModel.search(newText ?: "")
                return true
            }
        })
    }

    private fun observeState() {
        lifecycleScope.launch {
            viewModel.productsState.collect { state ->
                when (state) {
                    is Resource.Loading -> binding.progressBar.show()
                    is Resource.Success -> {
                        binding.progressBar.hide()
                        productAdapter.submitList(state.data)
                        if (state.data.isNullOrEmpty()) binding.tvEmpty.show() else binding.tvEmpty.hide()
                    }
                    is Resource.Error -> {
                        binding.progressBar.hide()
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
