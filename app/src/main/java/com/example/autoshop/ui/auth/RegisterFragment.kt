package com.example.autoshop.ui.auth

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.example.autoshop.databinding.FragmentRegisterBinding
import com.example.autoshop.ui.main.MainActivity
import com.example.autoshop.utils.Resource
import com.example.autoshop.utils.hide
import com.example.autoshop.utils.show
import com.example.autoshop.utils.toast
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

@AndroidEntryPoint
class RegisterFragment : Fragment() {

    private var _binding: FragmentRegisterBinding? = null
    private val binding get() = _binding!!
    private val viewModel: AuthViewModel by viewModels()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentRegisterBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupListeners()
        observeState()
    }

    private fun setupListeners() {
        binding.btnRegister.setOnClickListener {
            val name = binding.etName.text.toString().trim()
            val email = binding.etEmail.text.toString().trim()
            val phone = binding.etPhone.text.toString().trim()
            val password = binding.etPassword.text.toString().trim()
            val confirmPassword = binding.etConfirmPassword.text.toString().trim()
            if (validate(name, email, phone, password, confirmPassword)) {
                viewModel.register(name, email, password, phone)
            }
        }
        binding.tvLogin.setOnClickListener { findNavController().navigateUp() }
    }

    private fun validate(name: String, email: String, phone: String, password: String, confirm: String): Boolean {
        if (name.isEmpty()) { binding.tilName.error = "Ism kiriting"; return false }
        if (email.isEmpty()) { binding.tilEmail.error = "Email kiriting"; return false }
        if (phone.isEmpty()) { binding.tilPhone.error = "Telefon kiriting"; return false }
        if (password.length < 6) { binding.tilPassword.error = "Parol kamida 6 ta belgi"; return false }
        if (password != confirm) { binding.tilConfirmPassword.error = "Parollar mos kelmadi"; return false }
        listOf(binding.tilName, binding.tilEmail, binding.tilPhone, binding.tilPassword, binding.tilConfirmPassword)
            .forEach { it.error = null }
        return true
    }

    private fun observeState() {
        lifecycleScope.launch {
            viewModel.registerState.collect { state ->
                when (state) {
                    is Resource.Loading -> { binding.progressBar.show(); binding.btnRegister.isEnabled = false }
                    is Resource.Success -> {
                        binding.progressBar.hide()
                        binding.btnRegister.isEnabled = true
                        startActivity(Intent(requireContext(), MainActivity::class.java))
                        requireActivity().finish()
                    }
                    is Resource.Error -> {
                        binding.progressBar.hide()
                        binding.btnRegister.isEnabled = true
                        toast(state.message ?: "Xatolik yuz berdi")
                        viewModel.resetRegisterState()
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
