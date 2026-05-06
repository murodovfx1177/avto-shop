package com.example.autoshop.data.repository

import com.example.autoshop.data.api.ApiService
import com.example.autoshop.data.api.dto.LoginRequest
import com.example.autoshop.data.api.dto.RegisterRequest
import com.example.autoshop.data.api.dto.UserDto
import com.example.autoshop.utils.Resource
import com.example.autoshop.utils.SharedPrefManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AuthRepository @Inject constructor(
    private val apiService: ApiService,
    private val sharedPrefManager: SharedPrefManager
) {
    fun login(email: String, password: String): Flow<Resource<UserDto>> = flow {
        emit(Resource.Loading())
        try {
            val response = apiService.login(LoginRequest(email, password))
            if (response.isSuccessful && response.body()?.success == true) {
                val user = response.body()!!.data!!
                sharedPrefManager.saveToken(user.token)
                sharedPrefManager.saveUser(user)
                emit(Resource.Success(user))
            } else {
                emit(Resource.Error(response.body()?.message ?: "Login failed"))
            }
        } catch (e: Exception) {
            emit(Resource.Error(e.message ?: "Network error"))
        }
    }.flowOn(Dispatchers.IO)

    fun register(name: String, email: String, password: String, phone: String): Flow<Resource<UserDto>> = flow {
        emit(Resource.Loading())
        try {
            val response = apiService.register(RegisterRequest(name, email, password, phone))
            if (response.isSuccessful && response.body()?.success == true) {
                val user = response.body()!!.data!!
                sharedPrefManager.saveToken(user.token)
                sharedPrefManager.saveUser(user)
                emit(Resource.Success(user))
            } else {
                emit(Resource.Error(response.body()?.message ?: "Registration failed"))
            }
        } catch (e: Exception) {
            emit(Resource.Error(e.message ?: "Network error"))
        }
    }.flowOn(Dispatchers.IO)

    fun logout() {
        sharedPrefManager.clear()
    }

    fun isLoggedIn(): Boolean = sharedPrefManager.getToken() != null
}
