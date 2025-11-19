package com.example.complejidad.data.model

data class Route(
    val id: String = "",
    val userId: String = "",
    val origin: Airport,
    val destination: Airport,
    val routeType: RouteType,
    val distance: Double, // en km
    val estimatedTime: Double, // en horas
    val estimatedCost: Double, // en USD
    val stops: List<Airport> = emptyList(),
    val calculatedAt: Long = System.currentTimeMillis()
)

enum class RouteType(val displayName: String) {
    FASTEST("Más Rápida"),
    CHEAPEST("Más Económica")
}
