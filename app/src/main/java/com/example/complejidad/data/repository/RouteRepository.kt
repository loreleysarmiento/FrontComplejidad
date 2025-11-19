package com.example.complejidad.data.repository

import com.example.complejidad.data.api.RetrofitInstance
import com.example.complejidad.data.api.dto.CalculateRouteRequest
import com.example.complejidad.data.model.Route
import com.example.complejidad.data.model.RouteType
import com.example.complejidad.data.model.Airport

class RouteRepository {
    private val authRepository = AuthRepository()
    private val airportRepository = AirportRepository()

    suspend fun calculateRoute(
        origin: Airport,
        destination: Airport,
        routeType: RouteType
    ): Result<Route> {
        return try {
            val criteria = when (routeType) {
                RouteType.FASTEST -> "time"
                RouteType.CHEAPEST -> "cost"
            }
            
            val request = CalculateRouteRequest(
                originId = origin.id.toInt(),
                destinyId = destination.id.toInt(),
                criteria = criteria
            )
            
            val response = RetrofitInstance.api.calculateRoute(request)
            
            if (response.isSuccessful && response.body() != null) {
                val routeResponse = response.body()!!
                
                // Obtener aeropuertos de origen y destino desde el repository
                val originAirport = airportRepository.getAirportById(routeResponse.originId.toString()) ?: origin
                val destinyAirport = airportRepository.getAirportById(routeResponse.destinyId.toString()) ?: destination
                
                // Calcular tiempo estimado desde la distancia (distancia / velocidad promedio)
                val estimatedTime = routeResponse.totalDistance / 800.0 // 800 km/h velocidad promedio
                
                val route = Route(
                    id = routeResponse.id.toString(),
                    userId = authRepository.currentUser?.id?.toString() ?: "",
                    origin = originAirport,
                    destination = destinyAirport,
                    routeType = routeType,
                    distance = routeResponse.totalDistance,
                    estimatedTime = estimatedTime,
                    estimatedCost = routeResponse.totalCost,
                    stops = emptyList(), // El backend no devuelve stops detallados actualmente
                    calculatedAt = System.currentTimeMillis()
                )
                
                println("[ROUTES] Ruta calculada: ${origin.iataCode} -> ${destination.iataCode}, distancia: ${routeResponse.totalDistance}km, costo: $${routeResponse.totalCost}")
                Result.success(route)
            } else {
                val errorMsg = when (response.code()) {
                    401 -> "No autorizado. Inicia sesión nuevamente"
                    422 -> "Datos de ruta inválidos"
                    else -> "Error al calcular ruta: ${response.code()}"
                }
                Result.failure(Exception(errorMsg))
            }
        } catch (e: Exception) {
            println("[ROUTES] Error al calcular: ${e.message}")
            Result.failure(Exception("Error de conexión: ${e.message}"))
        }
    }

    suspend fun getUserRoutes(userId: String): Result<List<Route>> {
        return try {
            val response = RetrofitInstance.api.getRouteHistory()
            
            if (response.isSuccessful && response.body() != null) {
                val routeResponses = response.body()!!
                
                val routes = routeResponses.mapNotNull { routeResponse ->
                    val originAirport = airportRepository.getAirportById(routeResponse.originId.toString())
                    val destinyAirport = airportRepository.getAirportById(routeResponse.destinyId.toString())
                    
                    if (originAirport != null && destinyAirport != null) {
                        val routeType = when (routeResponse.criteria.lowercase()) {
                            "time" -> RouteType.FASTEST
                            "cost" -> RouteType.CHEAPEST
                            else -> RouteType.FASTEST
                        }
                        
                        val estimatedTime = routeResponse.totalDistance / 800.0
                        
                        Route(
                            id = routeResponse.id.toString(),
                            userId = userId,
                            origin = originAirport,
                            destination = destinyAirport,
                            routeType = routeType,
                            distance = routeResponse.totalDistance,
                            estimatedTime = estimatedTime,
                            estimatedCost = routeResponse.totalCost,
                            stops = emptyList(),
                            calculatedAt = System.currentTimeMillis()
                        )
                    } else {
                        println("[ROUTES] Aeropuerto no encontrado para ruta ${routeResponse.id}")
                        null
                    }
                }
                
                println("[ROUTES] Cargadas ${routes.size} rutas del historial")
                Result.success(routes)
            } else {
                Result.failure(Exception("Error al cargar historial: ${response.code()}"))
            }
        } catch (e: Exception) {
            println("[ROUTES] Error al cargar historial: ${e.message}")
            Result.failure(Exception("Error de conexión: ${e.message}"))
        }
    }
    
    suspend fun deleteRoute(routeId: String): Result<Unit> {
        return try {
            val response = RetrofitInstance.api.deleteRoute(routeId.toInt())
            
            if (response.isSuccessful) {
                println("[ROUTES] Ruta $routeId eliminada")
                Result.success(Unit)
            } else {
                Result.failure(Exception("Error al eliminar ruta: ${response.code()}"))
            }
        } catch (e: Exception) {
            println("[ROUTES] Error al eliminar: ${e.message}")
            Result.failure(Exception("Error de conexión: ${e.message}"))
        }
    }
}
