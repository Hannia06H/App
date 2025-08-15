package com.example.lazy.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.lazy.data.TokenManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class AuthViewModel(private val tokenManager: TokenManager) : ViewModel() {
    private val _authState = MutableStateFlow(false)
    val authState: StateFlow<Boolean> = _authState

    fun login(email: String, password: String, onError: (String) -> Unit) {
        viewModelScope.launch {
            try {
                val api = RetrofitClient.getInstance(tokenManager)
                val response = api.login(email, password)
                if (response.isSuccessful) {
                    response.body()?.let {
                        tokenManager.saveToken(it.access_token) // <-- cambio aquí
                        _authState.value = true
                    }
                } else {
                    onError("Error: ${response.code()}")
                }
            } catch (e: Exception) {
                onError(e.message ?: "Error desconocido")
            }
        }
    }

    fun register(
        name: String,
        email: String,
        password: String,
        confirmPassword: String,
        onError: (String) -> Unit
    ) {
        viewModelScope.launch {
            try {
                val api = RetrofitClient.getInstance(tokenManager)
                val response = api.register(name, email, password, confirmPassword)
                if (response.isSuccessful) {
                    response.body()?.let {
                        tokenManager.saveToken(it.access_token) // <-- cambio aquí
                        _authState.value = true
                    }
                } else {
                    onError("Error: ${response.code()}")
                }
            } catch (e: Exception) {
                onError(e.message ?: "Error desconocido")
            }
        }
    }

    fun logout() {
        viewModelScope.launch {
            tokenManager.clearToken()
            _authState.value = false
        }
    }
}


class AuthViewModelFactory(private val tokenManager: TokenManager) : androidx.lifecycle.ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(AuthViewModel::class.java)) {
            return AuthViewModel(tokenManager) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
