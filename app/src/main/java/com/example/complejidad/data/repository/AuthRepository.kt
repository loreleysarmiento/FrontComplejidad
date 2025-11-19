package com.example.complejidad.data.repository

import com.example.complejidad.data.api.RetrofitInstance
import com.example.complejidad.data.api.dto.LoginRequest
import com.example.complejidad.data.api.dto.RegisterRequest
import com.example.complejidad.data.model.User

data class AuthUser(
    val id: Int,
    val username: String,
    val registeredAt: String
)

class AuthRepository {
    private var _currentUser: AuthUser? = null

    val currentUser: AuthUser?
        get() = _currentUser

    suspend fun login(username: String, password: String): Result<AuthUser> {
        return try {
            val cleanUsername = username.trim()
            val cleanPassword = password.trim()
            
            println("[AUTH] Intentando login con usuario: '$cleanUsername'")
            
            val request = LoginRequest(cleanUsername, cleanPassword)
            val response = RetrofitInstance.api.login(request)
            
            if (response.isSuccessful && response.body() != null) {
                val loginResponse = response.body()!!
                
                // Guardar token
                RetrofitInstance.saveToken(loginResponse.accessToken)
                println("[AUTH] Token guardado: ${loginResponse.accessToken.take(20)}...")
                
                // Obtener perfil del usuario
                val profileResponse = RetrofitInstance.api.getProfile()
                if (profileResponse.isSuccessful && profileResponse.body() != null) {
                    val profile = profileResponse.body()!!
                    _currentUser = AuthUser(
                        id = profile.id,
                        username = profile.username,
                        registeredAt = profile.registeredAt
                    )
                    println("[AUTH] Login exitoso! Usuario: ${profile.username}")
                    Result.success(_currentUser!!)
                } else {
                    Result.failure(Exception("Error al obtener perfil"))
                }
            } else {
                val errorMsg = when (response.code()) {
                    401 -> "Usuario o contraseña incorrectos"
                    422 -> "Datos inválidos"
                    else -> "Error al iniciar sesión: ${response.code()}"
                }
                println("[AUTH] Error: $errorMsg")
                Result.failure(Exception(errorMsg))
            }
        } catch (e: Exception) {
            println("[AUTH] Error en login: ${e.message}")
            Result.failure(Exception("Error de conexión: ${e.message}"))
        }
    }

    suspend fun register(username: String, password: String): Result<AuthUser> {
        return try {
            println("[AUTH] Intentando registrar usuario: '$username'")
            
            val request = RegisterRequest(username.trim(), password.trim())
            val response = RetrofitInstance.api.register(request)
            
            println("[AUTH] Código de respuesta: ${response.code()}")
            
            if (response.isSuccessful && response.body() != null) {
                val registerResponse = response.body()!!
                println("[AUTH] Registro exitoso! ID: ${registerResponse.id}")
                
                // Después de registrar, hacer login automático
                login(username, password)
            } else {
                // Intentar leer el cuerpo del error
                val errorBody = response.errorBody()?.string()
                println("[AUTH] Error body: $errorBody")
                
                val errorMsg = when (response.code()) {
                    422 -> "Datos inválidos o usuario ya existe"
                    500 -> "Error del servidor. Verifica que el username no esté en uso"
                    else -> "Error al registrarse: ${response.code()}"
                }
                Result.failure(Exception(errorMsg))
            }
        } catch (e: Exception) {
            println("[AUTH] Excepción en register: ${e.message}")
            e.printStackTrace()
            Result.failure(Exception("Error de conexión: ${e.message}"))
        }
    }

    suspend fun logout(): Result<Unit> {
        return try {
            val response = RetrofitInstance.api.logout()
            RetrofitInstance.clearToken()
            _currentUser = null
            Result.success(Unit)
        } catch (e: Exception) {
            // Aunque falle el logout en el backend, limpiar localmente
            RetrofitInstance.clearToken()
            _currentUser = null
            Result.success(Unit)
        }
    }

    fun isUserLoggedIn(): Boolean = _currentUser != null && RetrofitInstance.getToken() != null
}
