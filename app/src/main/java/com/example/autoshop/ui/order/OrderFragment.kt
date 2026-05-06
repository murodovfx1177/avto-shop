package com.example.autoshop.ui.order

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.example.autoshop.databinding.FragmentOrderBinding
import com.example.autoshop.utils.NotificationHelper
import com.example.autoshop.utils.Resource
import com.example.autoshop.utils.hide
import com.example.autoshop.utils.show
import com.example.autoshop.utils.toast
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class OrderFragment : Fragment() {

    private var _binding: FragmentOrderBinding? = null
    private val binding get() = _binding!!
    private val viewModel: OrderViewModel by viewModels()

    @Inject
    lateinit var notificationHelper: NotificationHelper

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentOrderBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.toolbar.setNavigationOnClickListener { findNavController().navigateUp() }

        binding.btnPlaceOrder.setOnClickListener {
            val address = binding.etAddress.text.toString().trim()
            val phone = binding.etPhone.text.toString().trim()
            val note = binding.etNote.text.toString().trim().ifEmpty { null }
            if (address.isEmpty()) {
                binding.tilAddress.error = "Manzil kiriting"
                return@setOnClickListener
            }
            if (phone.isEmpty()) {
                binding.tilPhone.error = "Telefon kiriting"
                return@setOnClickListener
            }
            binding.tilAddress.error = null
            binding.tilPhone.error = null
            viewModel.placeOrder(address, phone, note)
        }

        observeState()
    }

    private fun observeState() {
        lifecycleScope.launch {
            viewModel.orderState.collect { state ->
                when (state) {
                    is Resource.Loading -> {
                        binding.progressBar.show()
                        binding.btnPlaceOrder.isEnabled = false
                    }
                    is Resource.Success -> {
                        binding.progressBar.hide()
                        binding.btnPlaceOrder.isEnabled = true
                        notificationHelper.showOrderSuccessNotification(state.data!!.id)
                        toast("Buyurtma #${state.data.id} muvaffaqiyatli qabul qilindi!")
                        findNavController().navigate(com.example.autoshop.R.id.action_orderFragment_to_homeFragment)
                        viewModel.resetState()
                    }
                    is Resource.Error -> {
                        binding.progressBar.hide()
                        binding.btnPlaceOrder.isEnabled = true
                        toast(state.message ?: "Xatolik yuz berdi")
                        viewModel.resetState()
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
