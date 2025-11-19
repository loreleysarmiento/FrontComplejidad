package com.example.complejidad.viewmodel

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.complejidad.data.model.User
import com.example.complejidad.data.repository.UserRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

data class UserUiState(
    val user: User? = null,
    val isLoading: Boolean = false,
    val error: String? = null,
    val isUpdateSuccess: Boolean = false
)

class UserViewModel : ViewModel() {
    private val userRepository = UserRepository()

    private val _uiState = MutableStateFlow(UserUiState())
    val uiState: StateFlow<UserUiState> = _uiState

    fun loadCurrentUser() {
        viewModelScope.launch {
            val userId = userRepository.getCurrentUserId()
            if (userId != null) {
                _uiState.value = UserUiState(isLoading = true)
                
                val result = userRepository.getUser(userId)
                if (result.isSuccess) {
                    _uiState.value = UserUiState(user = result.getOrNull())
                } else {
                    _uiState.value = UserUiState(
                        error = result.exceptionOrNull()?.message ?: "Error al cargar usuario"
                    )
                }
            }
        }
    }

    fun updateUser(name: String, email: String) {
        viewModelScope.launch {
            val currentUser = _uiState.value.user ?: return@launch
            _uiState.value = _uiState.value.copy(isLoading = true)

            val updatedUser = currentUser.copy(name = name, email = email)
            val result = userRepository.updateUser(updatedUser)

            if (result.isSuccess) {
                _uiState.value = UserUiState(user = updatedUser, isUpdateSuccess = true)
            } else {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = result.exceptionOrNull()?.message ?: "Error al actualizar usuario"
                )
            }
        }
    }

    fun updateProfilePhoto(imageUri: Uri) {
        viewModelScope.launch {
            val currentUser = _uiState.value.user ?: return@launch
            _uiState.value = _uiState.value.copy(isLoading = true)

            val result = userRepository.uploadProfilePhoto(currentUser.id, imageUri)
            if (result.isSuccess) {
                val photoUrl = result.getOrNull()!!
                val updatedUser = currentUser.copy(photoUrl = photoUrl)
                userRepository.updateUser(updatedUser)
                _uiState.value = UserUiState(user = updatedUser, isUpdateSuccess = true)
            } else {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = result.exceptionOrNull()?.message ?: "Error al subir foto"
                )
            }
        }
    }

    fun clearError() {
        _uiState.value = _uiState.value.copy(error = null)
    }

    fun clearUpdateSuccess() {
        _uiState.value = _uiState.value.copy(isUpdateSuccess = false)
    }
}
