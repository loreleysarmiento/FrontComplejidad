package com.example.complejidad.data.api.dto

import com.google.gson.annotations.SerializedName

// ==================== AUTH REQUESTS ====================

data class LoginRequest(
    val username: String,
    val password: String
)

data class RegisterRequest(
    val username: String,
    val password: String
)

data class UpdateProfileRequest(
    val username: String,
    val password: String
)

// ==================== AUTH RESPONSES ====================

data class RegisterResponse(
    val username: String,
    val id: Int,
    @SerializedName("registered_at")
    val registeredAt: String
)

data class LoginResponse(
    @SerializedName("access_token")
    val accessToken: String,
    @SerializedName("token_type")
    val tokenType: String
)

data class ProfileResponse(
    val username: String,
    val id: Int,
    @SerializedName("registered_at")
    val registeredAt: String
)

data class LogoutResponse(
    val message: String?
)

// ==================== ERROR RESPONSE ====================

data class ErrorDetail(
    val loc: List<String>?,
    val msg: String,
    val type: String?
)

data class ErrorResponse(
    val detail: List<ErrorDetail>
)
