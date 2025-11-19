package com.example.complejidad.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.complejidad.data.model.Airport
import com.example.complejidad.data.model.Route
import com.example.complejidad.data.model.RouteType
import com.example.complejidad.data.repository.AirportRepository
import com.example.complejidad.data.repository.RouteRepository
import com.example.complejidad.data.repository.UserRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

data class RouteUiState(
    val currentRoute: Route? = null,
    val routeHistory: List<Route> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null,
    val isCalculationSuccess: Boolean = false
)

class RouteViewModel : ViewModel() {
    private val routeRepository = RouteRepository()
    private val userRepository = UserRepository()
    private val airportRepository = AirportRepository()

    private val _uiState = MutableStateFlow(RouteUiState())
    val uiState: StateFlow<RouteUiState> = _uiState
    
    private val _airports = MutableStateFlow<List<Airport>>(emptyList())
    val airports: StateFlow<List<Airport>> = _airports

    fun loadAirports() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            
            val result = airportRepository.getAirports()
            if (result.isSuccess) {
                _airports.value = result.getOrNull() ?: emptyList()
                _uiState.value = _uiState.value.copy(isLoading = false)
            } else {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = result.exceptionOrNull()?.message ?: "Error al cargar aeropuertos"
                )
            }
        }
    }

    fun calculateRoute(origin: Airport, destination: Airport, routeType: RouteType) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)

            val result = routeRepository.calculateRoute(origin, destination, routeType)
            if (result.isSuccess) {
                val route = result.getOrNull()!!
                _uiState.value = _uiState.value.copy(
                    currentRoute = route,
                    isLoading = false,
                    isCalculationSuccess = true
                )
                loadRouteHistory() // Recargar historial
            } else {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = result.exceptionOrNull()?.message ?: "Error al calcular ruta"
                )
            }
        }
    }

    fun loadRouteHistory() {
        viewModelScope.launch {
            val userId = userRepository.getCurrentUserId() ?: return@launch
            _uiState.value = _uiState.value.copy(isLoading = true)

            val result = routeRepository.getUserRoutes(userId)
            if (result.isSuccess) {
                _uiState.value = _uiState.value.copy(
                    routeHistory = result.getOrNull() ?: emptyList(),
                    isLoading = false
                )
            } else {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = result.exceptionOrNull()?.message ?: "Error al cargar historial"
                )
            }
        }
    }
    
    fun deleteRoute(routeId: String) {
        viewModelScope.launch {
            val result = routeRepository.deleteRoute(routeId)
            if (result.isSuccess) {
                loadRouteHistory() // Recargar historial después de eliminar
            } else {
                _uiState.value = _uiState.value.copy(
                    error = result.exceptionOrNull()?.message ?: "Error al eliminar ruta"
                )
            }
        }
    }

    fun clearCurrentRoute() {
        _uiState.value = _uiState.value.copy(
            currentRoute = null,
            isCalculationSuccess = false
        )
    }

    fun clearError() {
        _uiState.value = _uiState.value.copy(error = null)
    }
}
