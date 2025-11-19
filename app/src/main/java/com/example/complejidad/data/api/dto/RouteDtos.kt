package com.example.complejidad.data.api.dto

import com.google.gson.annotations.SerializedName

// ==================== ROUTE REQUEST ====================

data class CalculateRouteRequest(
    @SerializedName("origin_id")
    val originId: Int,
    @SerializedName("destiny_id")
    val destinyId: Int,
    val criteria: String  // "distance", "cost", "time"
)

// ==================== ROUTE RESPONSE ====================

data class RouteResponse(
    val id: Int,
    @SerializedName("origin_id")
    val originId: Int,
    @SerializedName("destiny_id")
    val destinyId: Int,
    @SerializedName("total_distance")
    val totalDistance: Double,
    @SerializedName("total_cost")
    val totalCost: Double,
    val criteria: String,
    @SerializedName("total_stops")
    val totalStops: Int,
    val algorithm: String,
    @SerializedName("query_date")
    val queryDate: String
)
