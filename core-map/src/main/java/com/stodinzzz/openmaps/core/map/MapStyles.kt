package com.stodinzzz.openmaps.core.map

/**
 * Styles MapLibre embarqués dans les assets de core-map, inspirés de la
 * palette Google Maps (couleurs originales, lisibles, proches M3).
 */
enum class MapStyleKind(val assetPath: String, val label: String) {
    LIGHT("styles/google-light.json", "Clair"),
    DARK("styles/google-dark.json", "Sombre"),
    SATELLITE("styles/google-satellite.json", "Satellite")
}

object MapStyles {
    const val DARK = "https://tiles.openfreemap.org/styles/dark"
    const val LIGHT = "https://tiles.openfreemap.org/styles/liberty"
    const val NAVIGATION = "https://tiles.openfreemap.org/styles/bright"
}
