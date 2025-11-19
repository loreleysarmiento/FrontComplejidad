package com.example.complejidad.data.repository

import android.net.Uri
import com.example.complejidad.data.api.RetrofitInstance
import com.example.complejidad.data.api.dto.UpdateProfileRequest
import com.example.complejidad.data.model.User

class UserRepository {
    private val authRepository = AuthRepository()

    suspend fun createUser(user: User): Result<Unit> {
        // No es necesario crear usuario separadamente,
        // el backend lo crea automáticamente con register
        return Result.success(Unit)
    }

    suspend fun getUser(userId: String): Result<User> {
        return try {
            val response = RetrofitInstance.api.getProfile()
            
            if (response.isSuccessful && response.body() != null) {
                val profile = response.body()!!
                
                val user = User(
                    id = profile.id.toString(),
                    name = profile.username,
                    email = profile.username, // El backend usa username, no email separado
                    photoUrl = "https://ui-avatars.com/api/?name=${profile.username.replace(" ", "+")}&background=68C4DE&color=fff&size=200",
                    createdAt = System.currentTimeMillis()
                )
                
                println("[USER] Perfil cargado: ${profile.username}")
                Result.success(user)
            } else {
                Result.failure(Exception("Error al cargar perfil: ${response.code()}"))
            }
        } catch (e: Exception) {
            println("[USER] Error al cargar perfil: ${e.message}")
            Result.failure(Exception("Error de conexión: ${e.message}"))
        }
    }

    suspend fun updateUser(user: User): Result<Unit> {
        return try {
            // El backend requiere username y password para actualizar
            // Como no tenemos la contraseña actual, solo actualizamos el username
            val request = UpdateProfileRequest(
                username = user.name,
                password = "" // Necesitaríamos pedir la contraseña al usuario
            )
            
            val response = RetrofitInstance.api.updateProfile(request)
            
            if (response.isSuccessful) {
                println("[USER] Perfil actualizado")
                Result.success(Unit)
            } else {
                Result.failure(Exception("Error al actualizar perfil: ${response.code()}"))
            }
        } catch (e: Exception) {
            println("[USER] Error al actualizar: ${e.message}")
            Result.failure(Exception("Error de conexión: ${e.message}"))
        }
    }

    suspend fun uploadProfilePhoto(userId: String, imageUri: Uri): Result<String> {
        return try {
            // El backend actual no tiene endpoint para subir fotos
            // Usar UI Avatars como fallback
            val photoUrl = imageUri.toString()
            println("[USER] Foto de perfil actualizada localmente: $photoUrl")
            Result.success(photoUrl)
        } catch (e: Exception) {
            Result.failure(Exception("Error al subir foto: ${e.message}"))
        }
    }

    fun getCurrentUserId(): String? = authRepository.currentUser?.id?.toString()
}
