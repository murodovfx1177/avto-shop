package com.example.autoshop.ui.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.autoshop.data.api.dto.UserDto
import com.example.autoshop.data.repository.AuthRepository
import com.example.autoshop.utils.Resource
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _loginState = MutableStateFlow<Resource<UserDto>?>(null)
    val loginState: StateFlow<Resource<UserDto>?> = _loginState

    private val _registerState = MutableStateFlow<Resource<UserDto>?>(null)
    val registerState: StateFlow<Resource<UserDto>?> = _registerState

    fun login(email: String, password: String) {
        viewModelScope.launch {
            authRepository.login(email, password).collect { _loginState.value = it }
        }
    }

    fun register(name: String, email: String, password: String, phone: String) {
        viewModelScope.launch {
            authRepository.register(name, email, password, phone).collect { _registerState.value = it }
        }
    }

    fun resetLoginState() { _loginState.value = null }
    fun resetRegisterState() { _registerState.value = null }
}
