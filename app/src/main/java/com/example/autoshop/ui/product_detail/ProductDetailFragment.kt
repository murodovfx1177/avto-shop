package com.example.autoshop.ui.product_detail

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import coil.load
import com.example.autoshop.R
import com.example.autoshop.databinding.FragmentProductDetailBinding
import com.example.autoshop.utils.Resource
import com.example.autoshop.utils.hide
import com.example.autoshop.utils.show
import com.example.autoshop.utils.toast
import com.example.autoshop.utils.toPriceString
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

@AndroidEntryPoint
class ProductDetailFragment : Fragment() {

    private var _binding: FragmentProductDetailBinding? = null
    private val binding get() = _binding!!
    private val viewModel: ProductDetailViewModel by viewModels()
    private var quantity = 1

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentProductDetailBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val productId = arguments?.getInt("productId") ?: return
        viewModel.loadProduct(productId)

        binding.toolbar.setNavigationOnClickListener { findNavController().navigateUp() }
        setupQuantityControls()
        observeState()
    }

    private fun setupQuantityControls() {
        binding.btnDecrease.setOnClickListener {
            if (quantity > 1) {
                quantity--
                binding.tvQuantity.text = quantity.toString()
            }
        }
        binding.btnIncrease.setOnClickListener {
            quantity++
            binding.tvQuantity.text = quantity.toString()
        }
    }

    private fun observeState() {
        lifecycleScope.launch {
            viewModel.productState.collect { state ->
                when (state) {
                    is Resource.Loading -> binding.progressBar.show()
                    is Resource.Success -> {
                        binding.progressBar.hide()
                        binding.scrollView.show()
                        val product = state.data!!
                        binding.tvProductName.text = product.name
                        binding.tvProductBrand.text = product.brand ?: ""
                        binding.tvProductPrice.text = product.price.toPriceString()
                        binding.tvProductDescription.text = product.description
                        binding.tvStock.text = getString(R.string.in_stock_format, product.stock)
                        binding.ivProductImage.load(product.imageUrl) {
                            placeholder(R.drawable.ic_product_placeholder)
                        }
                        binding.btnAddToCart.setOnClickListener {
                            viewModel.addToCart(product, quantity)
                        }
                    }
                    is Resource.Error -> {
                        binding.progressBar.hide()
                        toast(state.message ?: "Xatolik")
                    }
                    null -> Unit
                }
            }
        }
        lifecycleScope.launch {
            viewModel.addToCartState.collect { added ->
                if (added == true) {
                    toast(getString(R.string.added_to_cart))
                    viewModel.resetAddToCartState()
                }
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
