package com.stodinzzz.openmaps.core.routing

data class LatLng(val latitude: Double, val longitude: Double)

data class RouteStep(
    val instruction: String,
    val distanceMeters: Double,
    val durationSeconds: Double
)

data class Route(
    val distanceMeters: Double,
    val durationSeconds: Double,
    val geometry: List<LatLng>,
    val steps: List<RouteStep>
)

enum class TravelMode(val valhallaCosting: String) {
    AUTO("auto"),
    PEDESTRIAN("pedestrian"),
    BICYCLE("bicycle")
}

interface RoutingRepository {
    suspend fun route(
        from: LatLng,
        to: LatLng,
        mode: TravelMode = TravelMode.AUTO
    ): Route
}
