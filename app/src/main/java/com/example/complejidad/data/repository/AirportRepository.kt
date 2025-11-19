package com.example.complejidad.data.repository

import com.example.complejidad.data.api.RetrofitInstance
import com.example.complejidad.data.model.Airport

class AirportRepository {
    private var cachedAirports: List<Airport>? = null
    
    suspend fun getAirports(forceRefresh: Boolean = false): Result<List<Airport>> {
        return try {
            // Usar caché si existe y no se fuerza refresh
            if (!forceRefresh && cachedAirports != null) {
                return Result.success(cachedAirports!!)
            }
            
            val response = RetrofitInstance.api.getAirports(skip = 0, limit = 100)
            
            if (response.isSuccessful && response.body() != null) {
                val airportDtos = response.body()!!
                
                // Mapear DTOs a modelo de dominio
                val airports = airportDtos.map { dto ->
                    Airport(
                        id = dto.id.toString(),
                        name = dto.name,
                        city = dto.city,
                        country = dto.country,
                        iataCode = extractIataCode(dto.name), // Extraer IATA del nombre si está presente
                        latitude = dto.lat,
                        longitude = dto.lon
                    )
                }
                
                // Guardar en caché
                cachedAirports = airports
                
                println("[AIRPORTS] Cargados ${airports.size} aeropuertos")
                Result.success(airports)
            } else {
                Result.failure(Exception("Error al cargar aeropuertos: ${response.code()}"))
            }
        } catch (e: Exception) {
            println("[AIRPORTS] Error: ${e.message}")
            Result.failure(Exception("Error de conexión: ${e.message}"))
        }
    }
    
    fun getAirportById(id: String): Airport? {
        return cachedAirports?.find { it.id == id }
    }
    
    fun getAirportByIata(iataCode: String): Airport? {
        return cachedAirports?.find { it.iataCode.equals(iataCode, ignoreCase = true) }
    }
    
    fun clearCache() {
        cachedAirports = null
    }
    
    // Intenta extraer código IATA del nombre del aeropuerto
    // Ej: "Jorge Chávez International Airport (LIM)" -> "LIM"
    private fun extractIataCode(name: String): String {
        val pattern = "\\(([A-Z]{3})\\)".toRegex()
        val match = pattern.find(name)
        return match?.groupValues?.get(1) ?: generateIataFromName(name)
    }
    
    // Si no hay IATA en el nombre, generar uno basado en las primeras letras
    private fun generateIataFromName(name: String): String {
        val words = name.split(" ").filter { it.isNotEmpty() }
        return if (words.isNotEmpty()) {
            words.first().take(3).uppercase()
        } else {
            "XXX"
        }
    }
}
