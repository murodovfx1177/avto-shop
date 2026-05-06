package com.example.autoshop.ui.profile

import androidx.lifecycle.ViewModel
import com.example.autoshop.data.repository.AuthRepository
import com.example.autoshop.utils.SharedPrefManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import javax.inject.Inject

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val sharedPrefManager: SharedPrefManager
) : ViewModel() {

    private val _userName = MutableStateFlow(sharedPrefManager.getUserName() ?: "")
    val userName: StateFlow<String> = _userName

    private val _userEmail = MutableStateFlow(sharedPrefManager.getUserEmail() ?: "")
    val userEmail: StateFlow<String> = _userEmail

    private val _userPhone = MutableStateFlow(sharedPrefManager.getUserPhone() ?: "")
    val userPhone: StateFlow<String> = _userPhone

    fun logout() {
        authRepository.logout()
    }
}
