package com.example.complejidad.data.api

import com.example.complejidad.data.api.dto.*
import retrofit2.Response
import retrofit2.http.*

interface ApiService {
    
    // ==================== AUTH ENDPOINTS ====================
    
    @POST("auth/register")
    suspend fun register(
        @Body request: RegisterRequest
    ): Response<RegisterResponse>
    
    @POST("auth/login")
    suspend fun login(
        @Body request: LoginRequest
    ): Response<LoginResponse>
    
    @POST("auth/logout")
    suspend fun logout(): Response<LogoutResponse>
    
    @GET("auth/profile")
    suspend fun getProfile(): Response<ProfileResponse>
    
    @PUT("auth/profile")
    suspend fun updateProfile(
        @Body request: UpdateProfileRequest
    ): Response<ProfileResponse>
    
    // ==================== ROUTES ENDPOINTS ====================
    
    @POST("routes/calculate")
    suspend fun calculateRoute(
        @Body request: CalculateRouteRequest
    ): Response<RouteResponse>
    
    @GET("routes/history")
    suspend fun getRouteHistory(): Response<List<RouteResponse>>
    
    @DELETE("routes/history/{route_id}")
    suspend fun deleteRoute(
        @Path("route_id") routeId: Int
    ): Response<Unit>
    
    // ==================== AIRPORTS ENDPOINTS ====================
    
    @GET("airports")
    suspend fun getAirports(
        @Query("skip") skip: Int = 0,
        @Query("limit") limit: Int = 100
    ): Response<List<AirportDto>>
}
