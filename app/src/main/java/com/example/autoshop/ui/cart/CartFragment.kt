package com.example.autoshop.ui.cart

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
import com.example.autoshop.databinding.FragmentCartBinding
import com.example.autoshop.utils.hide
import com.example.autoshop.utils.show
import com.example.autoshop.utils.toPriceString
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

@AndroidEntryPoint
class CartFragment : Fragment() {

    private var _binding: FragmentCartBinding? = null
    private val binding get() = _binding!!
    private val viewModel: CartViewModel by viewModels()
    private lateinit var cartAdapter: CartAdapter

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentCartBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupAdapter()
        observeCart()

        binding.btnCheckout.setOnClickListener {
            findNavController().navigate(R.id.action_cartFragment_to_orderFragment)
        }
    }

    private fun setupAdapter() {
        cartAdapter = CartAdapter(
            onIncrease = { viewModel.increaseQuantity(it) },
            onDecrease = { viewModel.decreaseQuantity(it) },
            onRemove = { viewModel.removeItem(it) }
        )
        binding.rvCartItems.adapter = cartAdapter
    }

    private fun observeCart() {
        lifecycleScope.launch {
            viewModel.cartItems.collect { items ->
                cartAdapter.submitList(items)
                if (items.isEmpty()) {
                    binding.emptyView.show()
                    binding.btnCheckout.isEnabled = false
                    binding.tvTotal.text = 0.0.toPriceString()
                } else {
                    binding.emptyView.hide()
                    binding.btnCheckout.isEnabled = true
                }
            }
        }
        lifecycleScope.launch {
            viewModel.totalPrice.collect { total ->
                binding.tvTotal.text = (total ?: 0.0).toPriceString()
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
