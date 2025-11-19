package com.example.complejidad.data.api.dto

// ==================== AIRPORT RESPONSE ====================

data class AirportDto(
    val id: Int,
    val name: String,
    val city: String,
    val country: String,
    val lat: Double,
    val lon: Double
)
