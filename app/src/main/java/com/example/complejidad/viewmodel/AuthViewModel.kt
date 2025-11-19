package com.example.complejidad.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.complejidad.data.model.User
import com.example.complejidad.data.repository.AuthRepository
import com.example.complejidad.data.repository.UserRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

data class AuthUiState(
    val isLoading: Boolean = false,
    val error: String? = null,
    val isSuccess: Boolean = false
)

class AuthViewModel : ViewModel() {
    private val authRepository = AuthRepository()
    private val userRepository = UserRepository()

    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState

    fun login(username: String, password: String, onSuccess: () -> Unit) {
        viewModelScope.launch {
            _uiState.value = AuthUiState(isLoading = true)
            
            val result = authRepository.login(username, password)
            if (result.isSuccess) {
                _uiState.value = AuthUiState(isSuccess = true)
                onSuccess()
            } else {
                _uiState.value = AuthUiState(
                    error = result.exceptionOrNull()?.message ?: "Error al iniciar sesión"
                )
            }
        }
    }

    fun register(username: String, password: String, onSuccess: () -> Unit) {
        viewModelScope.launch {
            _uiState.value = AuthUiState(isLoading = true)
            
            val result = authRepository.register(username, password)
            if (result.isSuccess) {
                _uiState.value = AuthUiState(isSuccess = true)
                onSuccess()
            } else {
                _uiState.value = AuthUiState(
                    error = result.exceptionOrNull()?.message ?: "Error al registrarse"
                )
            }
        }
    }

    fun logout(onSuccess: () -> Unit) {
        viewModelScope.launch {
            authRepository.logout()
            onSuccess()
        }
    }

    fun clearError() {
        _uiState.value = _uiState.value.copy(error = null)
    }

    fun isUserLoggedIn(): Boolean = authRepository.isUserLoggedIn()
}
