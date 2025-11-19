package com.example.complejidad.data.model

data class Airport(
    val id: String,
    val name: String,
    val city: String,
    val country: String,
    val iataCode: String,
    val latitude: Double,
    val longitude: Double
) {
    fun getDisplayName(): String = "$name ($iataCode) - $city, $country"
}

// Aeropuertos de ejemplo para autocompletar
object SampleAirports {
    val list = listOf(
        Airport(
            id = "2564",
            name = "Aeropuerto Internacional Jorge Chávez",
            city = "Lima",
            country = "Perú",
            iataCode = "LIM",
            latitude = -12.0219,
            longitude = -77.1143
        ),
        Airport(
            id = "2559",
            name = "Aeropuerto Internacional El Dorado",
            city = "Bogotá",
            country = "Colombia",
            iataCode = "BOG",
            latitude = 4.7016,
            longitude = -74.1469
        ),
        Airport(
            id = "2610",
            name = "Aeropuerto Internacional Ministro Pistarini",
            city = "Buenos Aires",
            country = "Argentina",
            iataCode = "EZE",
            latitude = -34.8222,
            longitude = -58.5358
        ),
        Airport(
            id = "2700",
            name = "Aeropuerto Internacional Guarulhos",
            city = "São Paulo",
            country = "Brasil",
            iataCode = "GRU",
            latitude = -23.4356,
            longitude = -46.4731
        ),
        Airport(
            id = "2851",
            name = "Aeropuerto Internacional Arturo Merino Benítez",
            city = "Santiago",
            country = "Chile",
            iataCode = "SCL",
            latitude = -33.3930,
            longitude = -70.7858
        ),
        Airport(
            id = "2720",
            name = "Aeropuerto Internacional Mariscal Sucre",
            city = "Quito",
            country = "Ecuador",
            iataCode = "UIO",
            latitude = -0.1292,
            longitude = -78.3575
        )
    )
}
